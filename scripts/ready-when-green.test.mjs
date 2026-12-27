import assert from "node:assert/strict"
import { readFileSync } from "node:fs"
import { test } from "node:test"
import {
  ACTIONS,
  MAX_CHANGED_LINES,
  OPT_IN_LABEL,
  REQUIRED_CHECKS,
  SONAR_CHECK,
  decide,
  isGreen,
  pullRequestNumbers,
  run,
  sonarNewIssues,
  toPullRequest,
} from "./ready-when-green.mjs"

const greenRun = (name) => ({
  __typename: "CheckRun",
  name,
  status: "COMPLETED",
  conclusion: "SUCCESS",
  summary: name === SONAR_CHECK ? "[0 New issues](https://sonarcloud.io)" : null,
})

const greenPr = (overrides = {}) => ({
  id: "PR_1",
  isDraft: true,
  base: "main",
  labels: [OPT_IN_LABEL],
  changedLines: MAX_CHANGED_LINES - 1,
  closesIssue: true,
  checkRuns: REQUIRED_CHECKS.map(greenRun),
  ...overrides,
})

const without = (name) => REQUIRED_CHECKS.filter((n) => n !== name).map(greenRun)

test("a green labelled draft is marked ready", () => {
  assert.equal(decide(greenPr()), ACTIONS.READY)
})

test("a green labelled PR that is already ready is left alone", () => {
  assert.equal(decide(greenPr({ isDraft: false })), ACTIONS.NONE)
})

test("a PR without the label is never touched, green or not", () => {
  assert.equal(decide(greenPr({ labels: ["bug"] })), ACTIONS.NONE)
  assert.equal(decide(greenPr({ labels: [], isDraft: false, checkRuns: [] })), ACTIONS.NONE)
})

test("a PR whose base is not main is never touched", () => {
  assert.equal(decide(greenPr({ base: "feature" })), ACTIONS.NONE)
  assert.equal(decide(greenPr({ base: "feature", isDraft: false, checkRuns: [] })), ACTIONS.NONE)
})

test("each missing requirement keeps a draft draft and drafts a ready PR", () => {
  const failing = [
    { closesIssue: false },
    { changedLines: MAX_CHANGED_LINES },
    ...REQUIRED_CHECKS.map((name) => ({ checkRuns: without(name) })),
  ]
  for (const overrides of failing) {
    assert.equal(decide(greenPr(overrides)), ACTIONS.NONE, JSON.stringify(overrides))
    assert.equal(decide(greenPr({ ...overrides, isDraft: false })), ACTIONS.DRAFT, JSON.stringify(overrides))
  }
})

test("a check that is pending or failed is not green", () => {
  assert.equal(isGreen("Tests", [{ name: "Tests", status: "IN_PROGRESS", conclusion: null }]), false)
  assert.equal(isGreen("Tests", [{ name: "Tests", status: "COMPLETED", conclusion: "FAILURE" }]), false)
  assert.equal(isGreen("Tests", [greenRun("Tests"), { name: "Tests", status: "COMPLETED", conclusion: "FAILURE" }]), false)
  assert.equal(isGreen("Tests", []), false)
})

test("Sonar must report 0 new issues", () => {
  const sonar = (summary) => [{ ...greenRun(SONAR_CHECK), summary }]
  assert.equal(isGreen(SONAR_CHECK, sonar("[0 New issues](x)")), true)
  assert.equal(isGreen(SONAR_CHECK, sonar("[3 New issues](x)")), false)
  assert.equal(isGreen(SONAR_CHECK, sonar(null)), false)
  assert.equal(sonarNewIssues("[1 New issue](x)"), 1)
})

test("pull request numbers come from the event", () => {
  assert.deepEqual(pullRequestNumbers("pull_request", { pull_request: { number: 7 } }), [7])
  assert.deepEqual(pullRequestNumbers("check_run", { check_run: { pull_requests: [{ number: 3 }, { number: 4 }] } }), [3, 4])
  assert.deepEqual(pullRequestNumbers("workflow_run", { workflow_run: { pull_requests: [{ number: 5 }] } }), [5])
  assert.deepEqual(pullRequestNumbers("push", {}), [])
})

// GitHub sends no check_run event for the checks of its own workflows, so each must be a job of a
// workflow that workflow_run names.
test("the workflow runs again when every required check completes", () => {
  const read = (file) => readFileSync(new URL(`../.github/workflows/${file}`, import.meta.url), "utf8").replaceAll("\r", "")
  const ci = read("CI.yml")
  const workflow = read("ready-when-green.yml")
  assert.match(workflow, /\n {2}check_run:\n/)
  assert.match(workflow, new RegExp(`\\n {2}workflow_run:\\n {4}workflows:\\n {6}- ${/^name: (.+)$/m.exec(ci)[1]}\\n`))
  for (const name of REQUIRED_CHECKS.filter((check) => check !== SONAR_CHECK)) {
    assert.ok(ci.includes(`\n    name: ${name}\n`), name)
  }
})

test("run evaluates the pull request of a finished CI run", () => {
  const calls = []
  const graphql = (query) => {
    calls.push(query)
    return { repository: { pullRequest: node() } }
  }
  run({ ...env, GITHUB_EVENT_NAME: "workflow_run" }, () => ({ workflow_run: { pull_requests: [{ number: 9 }] } }), graphql, () => {})
  assert.match(calls[1], /markPullRequestReadyForReview/)
})

const node = (overrides = {}) => ({
  id: "PR_1",
  isDraft: true,
  baseRefName: "main",
  additions: 10,
  deletions: 5,
  labels: { nodes: [{ name: OPT_IN_LABEL }] },
  closingIssuesReferences: { totalCount: 1 },
  commits: {
    nodes: [
      {
        commit: {
          statusCheckRollup: {
            contexts: { nodes: [...REQUIRED_CHECKS.map(greenRun), { __typename: "StatusContext" }] },
          },
        },
      },
    ],
  },
  ...overrides,
})

test("toPullRequest reads the GraphQL answer", () => {
  const pr = toPullRequest(node())
  assert.equal(pr.changedLines, 15)
  assert.equal(pr.closesIssue, true)
  assert.deepEqual(pr.labels, [OPT_IN_LABEL])
  assert.equal(pr.checkRuns.length, REQUIRED_CHECKS.length)
  assert.deepEqual(toPullRequest(node({ commits: { nodes: [] } })).checkRuns, [])
})

const env = { GITHUB_REPOSITORY: "o/r", GITHUB_EVENT_NAME: "pull_request", GITHUB_EVENT_PATH: "e.json" }
const event = () => ({ pull_request: { number: 9 } })

test("run marks a green draft ready", () => {
  const calls = []
  const graphql = (query, variables) => {
    calls.push({ query, variables })
    return { repository: { pullRequest: node() } }
  }
  run(env, event, graphql, () => {})
  assert.equal(calls.length, 2)
  assert.deepEqual(calls[0].variables, { owner: "o", name: "r", number: 9 })
  assert.match(calls[1].query, /markPullRequestReadyForReview/)
  assert.deepEqual(calls[1].variables, { id: "PR_1" })
})

test("run converts a ready PR that is no longer green to draft", () => {
  const calls = []
  const graphql = (query) => {
    calls.push(query)
    return { repository: { pullRequest: node({ isDraft: false, commits: { nodes: [] } }) } }
  }
  run(env, event, graphql, () => {})
  assert.match(calls[1], /convertPullRequestToDraft/)
})

test("run changes nothing for an unlabelled PR", () => {
  let calls = 0
  const graphql = () => {
    calls++
    return { repository: { pullRequest: node({ labels: { nodes: [] } }) } }
  }
  run(env, event, graphql, () => {})
  assert.equal(calls, 1)
})
