#!/usr/bin/env node
// Keeps the issues closed by a pull request in step with it on the "me ~ Dashboard" board (project 3, a user-level
// GitHub Project): In review when it is open for review, In development when it is a draft or was
// closed without merge, Done when it was merged.
//
// Usage (in CI): node scripts/project-status.mjs
// Environment: GITHUB_REPOSITORY and GITHUB_EVENT_PATH as GitHub Actions provides them, GH_TOKEN
// (the workflow token, reads the repository) and PROJECT_TOKEN (a classic token with the `project`
// scope, writes the board). `gh` must be on the PATH.

import { execFileSync } from "node:child_process"
import { readFileSync } from "node:fs"
import { fileURLToPath } from "node:url"

export const PROJECT_OWNER = "SamiPr0"
export const PROJECT_NUMBER = 3
export const STATUS_FIELD = "Status"
export const STATUS = { DEVELOPMENT: "In development", REVIEW: "In review", DONE: "Done" }
export const HANDLED_ACTIONS = ["opened", "reopened", "ready_for_review", "converted_to_draft", "closed"]
/** `Closes #N`, `Fixes #N` and `Resolves #N`, whatever the case. */
const CLOSING_KEYWORD = /\b(?:closes|fixes|resolves)\s+#(\d+)/gi

const CLOSING_ISSUES_QUERY = `
query($owner: String!, $name: String!, $number: Int!) {
  repository(owner: $owner, name: $name) {
    pullRequest(number: $number) { closingIssuesReferences(first: 50) { nodes { number } } }
  }
}`
const ISSUE_QUERY = `
query($owner: String!, $name: String!, $number: Int!) {
  repository(owner: $owner, name: $name) { issue(number: $number) { id } }
}`
const PROJECT_QUERY = `
query($owner: String!, $number: Int!, $field: String!) {
  user(login: $owner) {
    projectV2(number: $number) {
      id
      field(name: $field) { ... on ProjectV2SingleSelectField { id options { id name } } }
    }
  }
}`
const ADD_ITEM_MUTATION = `
mutation($project: ID!, $content: ID!) {
  addProjectV2ItemById(input: {projectId: $project, contentId: $content}) { item { id } }
}`
const SET_STATUS_MUTATION = `
mutation($project: ID!, $item: ID!, $field: ID!, $option: String!) {
  updateProjectV2ItemFieldValue(input: {
    projectId: $project, itemId: $item, fieldId: $field, value: {singleSelectOptionId: $option}
  }) { clientMutationId }
}`

/** The board status a pull request event calls for, or null when the event is not one to act on. */
export function targetStatus(action, pullRequest) {
  if (!HANDLED_ACTIONS.includes(action)) return null
  if (pullRequest.merged) return STATUS.DONE
  if (pullRequest.state === "closed" || pullRequest.draft) return STATUS.DEVELOPMENT
  return STATUS.REVIEW
}

/** The issue numbers named by closing keywords in a pull request body. */
export function issuesFromBody(body) {
  return [...(body ?? "").matchAll(CLOSING_KEYWORD)].map((found) => Number(found[1]))
}

/** The linked issues: the ones GitHub knows, plus the ones the body names, without duplicates. */
export function linkedIssues(closingNumbers, body) {
  return [...new Set([...closingNumbers, ...issuesFromBody(body)])].sort((a, b) => a - b)
}

/** The id of the option called `name` in the project query answer; throws when it is not there. */
export function optionId(project, name) {
  const option = project.field?.options.find((candidate) => candidate.name === name)
  if (!option) throw new Error(`The ${STATUS_FIELD} field has no option called "${name}".`)
  return option.id
}

/** Moves each linked issue to the status of the event; `read` and `write` are replaceable for tests. */
export function run(env, readEvent, read, write, log = console.log) {
  const { action, pull_request: pullRequest } = readEvent(env.GITHUB_EVENT_PATH)
  const status = targetStatus(action, pullRequest)
  if (!status) return log(`Nothing to do for "${action}".`)

  const [owner, name] = env.GITHUB_REPOSITORY.split("/")
  const repository = { owner, name }
  const closing = read(CLOSING_ISSUES_QUERY, { ...repository, number: pullRequest.number })
  const numbers = linkedIssues(
    closing.repository.pullRequest.closingIssuesReferences.nodes.map((issue) => issue.number),
    pullRequest.body,
  )
  if (numbers.length === 0) return log(`#${pullRequest.number} closes no issue: nothing to do.`)

  const project = write(PROJECT_QUERY, { owner: PROJECT_OWNER, number: PROJECT_NUMBER, field: STATUS_FIELD }).user
    .projectV2
  const option = optionId(project, status)
  for (const number of numbers) {
    const issue = read(ISSUE_QUERY, { ...repository, number }).repository.issue
    if (!issue) {
      log(`::warning::#${number} is not an issue: skipped.`)
      continue
    }
    const added = write(ADD_ITEM_MUTATION, { project: project.id, content: issue.id })
    write(SET_STATUS_MUTATION, {
      project: project.id,
      item: added.addProjectV2ItemById.item.id,
      field: project.field.id,
      option,
    })
    log(`#${number}: ${status}`)
  }
}

/** Builds a GraphQL caller that runs `gh` with `token`; values go as arguments, never a shell. */
export function ghGraphql(token) {
  return (query, variables) => {
    const args = ["api", "graphql", "-f", `query=${query}`]
    for (const [key, value] of Object.entries(variables)) {
      args.push(typeof value === "number" ? "-F" : "-f", `${key}=${value}`)
    }
    const env = { ...process.env, GH_TOKEN: token }
    return JSON.parse(execFileSync("gh", args, { encoding: "utf8", env })).data
  }
}

if (process.argv[1] === fileURLToPath(import.meta.url)) {
  try {
    const { GH_TOKEN, PROJECT_TOKEN } = process.env
    run(process.env, (path) => JSON.parse(readFileSync(path, "utf8")), ghGraphql(GH_TOKEN), ghGraphql(PROJECT_TOKEN))
  } catch (e) {
    console.error(e.message)
    process.exitCode = 1
  }
}
