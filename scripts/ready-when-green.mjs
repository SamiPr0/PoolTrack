#!/usr/bin/env node
// Marks a pull request ready for review when it is green, and back to draft when it is not.
//
// Usage (in CI): node scripts/ready-when-green.mjs
// Environment: GITHUB_REPOSITORY, GITHUB_EVENT_NAME, GITHUB_EVENT_PATH and GH_TOKEN, as GitHub
// Actions provides them. `gh` must be on the PATH.
//
// Opt-in: a pull request is only ever touched when it carries the `auto-ready` label and its base
// is `main`. Every other pull request, stacked ones included, is left exactly as it is. This script
// never merges anything.

import { execFileSync } from "node:child_process"
import { readFileSync } from "node:fs"
import { fileURLToPath } from "node:url"

export const OPT_IN_LABEL = "auto-ready"
export const BASE_BRANCH = "main"
export const SONAR_CHECK = "SonarCloud Code Analysis"
export const REQUIRED_CHECKS = ["Always-on checks", "Tests", "Firestore rules tests", SONAR_CHECK]
/** A pull request is ready only when it changes fewer lines than this. */
export const MAX_CHANGED_LINES = 1000
export const ACTIONS = { READY: "ready", DRAFT: "draft", NONE: "none" }

/** The most items GitHub returns in one page. */
const PAGE_SIZE = 100

const PULL_REQUEST_QUERY = `
query($owner: String!, $name: String!, $number: Int!) {
  repository(owner: $owner, name: $name) {
    pullRequest(number: $number) {
      id isDraft baseRefName additions deletions
      labels(first: ${PAGE_SIZE}) { nodes { name } }
      closingIssuesReferences(first: 1) { totalCount }
      commits(last: 1) { nodes { commit { statusCheckRollup { contexts(first: ${PAGE_SIZE}) { nodes {
        __typename
        ... on CheckRun { name status conclusion summary }
      } } } } } }
    }
  }
}`
const READY_MUTATION = `mutation($id: ID!) { markPullRequestReadyForReview(input: {pullRequestId: $id}) { clientMutationId } }`
const DRAFT_MUTATION = `mutation($id: ID!) { convertPullRequestToDraft(input: {pullRequestId: $id}) { clientMutationId } }`

/** The pull requests an event is about: a pull_request event names one, a finished run any. */
export function pullRequestNumbers(eventName, payload) {
  if (eventName === "pull_request") return [payload.pull_request.number]
  if (eventName === "check_run" || eventName === "workflow_run") {
    return payload[eventName].pull_requests.map((pr) => pr.number)
  }
  return []
}

/** The pull request in the shape `decide` reads, from the GraphQL answer. */
export function toPullRequest(node) {
  const rollup = node.commits.nodes[0]?.commit.statusCheckRollup
  return {
    id: node.id,
    isDraft: node.isDraft,
    base: node.baseRefName,
    labels: node.labels.nodes.map((label) => label.name),
    changedLines: node.additions + node.deletions,
    closesIssue: node.closingIssuesReferences.totalCount > 0,
    checkRuns: (rollup?.contexts.nodes ?? []).filter((context) => context.__typename === "CheckRun"),
  }
}

/** The number of new issues SonarCloud reports in the summary of its check run, else null. */
export function sonarNewIssues(summary) {
  const found = /\[(\d+) New issues?\]/.exec(summary ?? "")
  return found ? Number(found[1]) : null
}

/** A required check is green when it ran, every run of it succeeded, and Sonar found nothing new. */
export function isGreen(name, checkRuns) {
  const runs = checkRuns.filter((run) => run.name === name)
  const succeeded = runs.length > 0 && runs.every((run) => run.status === "COMPLETED" && run.conclusion === "SUCCESS")
  return succeeded && (name !== SONAR_CHECK || runs.every((run) => sonarNewIssues(run.summary) === 0))
}

/** What to do with a pull request: ready it, draft it, or leave it alone. */
export function decide(pr) {
  if (!pr.labels.includes(OPT_IN_LABEL) || pr.base !== BASE_BRANCH) return ACTIONS.NONE
  const ready =
    REQUIRED_CHECKS.every((name) => isGreen(name, pr.checkRuns)) &&
    pr.closesIssue &&
    pr.changedLines < MAX_CHANGED_LINES
  if (ready) return pr.isDraft ? ACTIONS.READY : ACTIONS.NONE
  return pr.isDraft ? ACTIONS.NONE : ACTIONS.DRAFT
}

const MUTATIONS = { [ACTIONS.READY]: READY_MUTATION, [ACTIONS.DRAFT]: DRAFT_MUTATION }

/** Applies `decide` to each pull request of the event; `graphql` is replaceable for tests. */
export function run(env, readEvent, graphql, log = console.log) {
  const [owner, name] = env.GITHUB_REPOSITORY.split("/")
  const numbers = pullRequestNumbers(env.GITHUB_EVENT_NAME, readEvent(env.GITHUB_EVENT_PATH))
  for (const number of numbers) {
    const node = graphql(PULL_REQUEST_QUERY, { owner, name, number }).repository.pullRequest
    const pr = toPullRequest(node)
    const action = decide(pr)
    log(`#${number}: ${action}`)
    if (action !== ACTIONS.NONE) graphql(MUTATIONS[action], { id: pr.id })
  }
}

/** Calls the GraphQL API through `gh`; the values go as arguments, never through a shell. */
export function ghGraphql(query, variables) {
  const args = ["api", "graphql", "-f", `query=${query}`]
  for (const [key, value] of Object.entries(variables)) {
    args.push(typeof value === "number" ? "-F" : "-f", `${key}=${value}`)
  }
  return JSON.parse(execFileSync("gh", args, { encoding: "utf8" })).data
}

if (process.argv[1] === fileURLToPath(import.meta.url)) {
  try {
    run(process.env, (path) => JSON.parse(readFileSync(path, "utf8")), ghGraphql)
  } catch (e) {
    console.error(e.message)
    process.exitCode = 1
  }
}
