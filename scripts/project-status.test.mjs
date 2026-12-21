import assert from "node:assert/strict"
import { test } from "node:test"
import {
  HANDLED_ACTIONS,
  STATUS,
  issuesFromBody,
  linkedIssues,
  optionId,
  run,
  targetStatus,
} from "./project-status.mjs"

const pr = (overrides = {}) => ({ number: 7, state: "open", draft: false, merged: false, body: "", ...overrides })

test("an open pull request ready for review is In review", () => {
  for (const action of ["opened", "reopened", "ready_for_review"]) {
    assert.equal(targetStatus(action, pr()), STATUS.REVIEW)
  }
})

test("an open draft, or one converted to draft, is In development", () => {
  assert.equal(targetStatus("opened", pr({ draft: true })), STATUS.DEVELOPMENT)
  assert.equal(targetStatus("converted_to_draft", pr({ draft: true })), STATUS.DEVELOPMENT)
})

test("a pull request closed without merge is In development", () => {
  assert.equal(targetStatus("closed", pr({ state: "closed" })), STATUS.DEVELOPMENT)
})

test("a merged pull request is Done", () => {
  assert.equal(targetStatus("closed", pr({ state: "closed", merged: true })), STATUS.DONE)
})

test("other actions are ignored", () => {
  assert.equal(targetStatus("synchronize", pr()), null)
  assert.equal(HANDLED_ACTIONS.includes("labeled"), false)
})

test("closing keywords in the body are read, whatever the case", () => {
  assert.deepEqual(issuesFromBody("Closes #3\nfixes #4 and RESOLVES #5, see #6"), [3, 4, 5])
  assert.deepEqual(issuesFromBody(null), [])
})

test("linked issues merge both sources without duplicates", () => {
  assert.deepEqual(linkedIssues([9, 3], "Closes #3 and Fixes #1"), [1, 3, 9])
})

test("an option is found by name, and a missing one throws", () => {
  const project = { field: { options: [{ id: "a", name: STATUS.DONE }] } }
  assert.equal(optionId(project, STATUS.DONE), "a")
  assert.throws(() => optionId(project, STATUS.REVIEW), /In review/)
  assert.throws(() => optionId({ field: null }, STATUS.REVIEW), /In review/)
})

const environment = { GITHUB_REPOSITORY: "owner/repo", GITHUB_EVENT_PATH: "event.json" }

/** Runs the script on an event with fake GraphQL callers; returns what was written and logged. */
function runWith(event, { closing = [], issues = {} } = {}) {
  const writes = []
  const logs = []
  const read = (query, variables) => {
    if (query.includes("closingIssuesReferences")) {
      return { repository: { pullRequest: { closingIssuesReferences: { nodes: closing.map((number) => ({ number })) } } } }
    }
    return { repository: { issue: issues[variables.number] ? { id: `I_${variables.number}` } : null } }
  }
  const write = (query, variables) => {
    writes.push(variables)
    if (query.includes("projectV2(")) {
      const options = Object.values(STATUS).map((name) => ({ id: `opt-${name}`, name }))
      return { user: { projectV2: { id: "P", field: { id: "F", options } } } }
    }
    if (query.includes("addProjectV2ItemById")) return { addProjectV2ItemById: { item: { id: `item-${variables.content}` } } }
    return {}
  }
  run(environment, () => event, read, write, (line) => logs.push(line))
  return { writes, logs }
}

test("a linked issue is added to the board and gets the status", () => {
  const event = { action: "ready_for_review", pull_request: pr({ body: "Closes #3" }) }
  const { writes, logs } = runWith(event, { closing: [4], issues: { 3: true, 4: true } })
  const statuses = writes.filter((variables) => variables.option)
  assert.deepEqual(
    statuses.map((variables) => [variables.item, variables.option]),
    [["item-I_3", `opt-${STATUS.REVIEW}`], ["item-I_4", `opt-${STATUS.REVIEW}`]],
  )
  assert.deepEqual(logs, [`#3: ${STATUS.REVIEW}`, `#4: ${STATUS.REVIEW}`])
})

test("a number that is not an issue is skipped with a warning", () => {
  const event = { action: "closed", pull_request: pr({ state: "closed", merged: true, body: "Closes #8" }) }
  const { writes, logs } = runWith(event)
  assert.equal(writes.some((variables) => variables.option), false)
  assert.match(logs[0], /^::warning::#8/)
})

test("a pull request without linked issues, or an ignored action, writes nothing", () => {
  assert.deepEqual(runWith({ action: "opened", pull_request: pr() }).writes, [])
  assert.deepEqual(runWith({ action: "labeled", pull_request: pr({ body: "Closes #3" }) }).writes, [])
})
