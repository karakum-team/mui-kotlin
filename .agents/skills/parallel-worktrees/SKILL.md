---
name: parallel-worktrees
description: "Plan, execute or resume a batch of related changes delegated to multiple agents in Git worktrees. Use when asked to split a migration, refactor or backlog among agents, coordinate independent review and shared verification, or integrate their results locally. A single isolated edit rarely needs this workflow."
---

# Coordinate parallel worktrees

The coordinator owns scope, shared decisions, the integrated candidate and the final report.
Split work according to dependencies and file ownership. Parallelize independent changes.

## Establish the mode and authority

- **Plan only.** When the user wants to discuss the plan or approve it first, inspect the available
  evidence read-only, present the proposed assignments and stop. Wait before starting agents,
  builds, branches or worktrees.
- **Execute.** Apply existing authorization within its scope. Track permission to delegate, choose
  APIs, modify files, commit locally, integrate into the target branch and publish separately.
  Invoking this skill grants none of these by itself. An exception for an earlier batch expires with
  that batch. Account for automatic publication by the environment when push is prohibited.
- **Resume.** Reconcile the last accepted step with history, worktrees, pending changes and test
  evidence. Preserve uncommitted work. Reuse accepted results where still valid and identify which
  checks a change of revision invalidated.

Read the applicable instructions, live plan, acceptance criteria and relevant decisions.
In this repository follow the [mui-kotlin profile](references/mui-kotlin.md).
Check environment flags by presence only. Avoid printing environment values.

## Propose assignments

Identify the actual baseline and local target branch. Compare open tasks with the code, state what
is out of scope and give each deliverable a row. Adapt this migration example to the dependencies.

| Deliverable           | Requires                          | Owner and files         | Acceptance and reviewer                   | Integration         |
|-----------------------|-----------------------------------|-------------------------|-------------------------------------------|---------------------|
| Shared contract       | Consumer inventory                | Coordinator, shared API | Compatibility tests, independent reviewer | First               |
| Independent consumers | Agreed contract                   | One owner per area      | Consumer tests and peer review            | As accepted         |
| Retire legacy path    | All consumers and reference audit | Coordinator             | Full regression and review                | Last, if authorized |

Give shared dispatchers, generators, registries and lockfiles a single writer each. Other agents can
study inputs, write isolated modules and tests or propose specific edits in parallel. Settle shared
contracts before dependent implementation. Reserve capacity for independent review or rotate roles
between steps when slots are limited.

## Start approved work

1. Check the working tree, branches, worktrees, base SHA and environment sync rules before writes.
   Keep unrelated user changes intact. Account explicitly for any required local dependencies.
   When permitted, create an integration worktree and separate worker worktrees from the agreed
   revision. Start later work from a revision containing accepted prerequisites. A worktree from
   HEAD omits pending edits. Supply a verified patch or make dependent edits in the integration
   tree when prerequisites are uncommitted.
2. Size the team to available slots. Check availability of any requested model and reasoning level
   before launch. If delegation is unavailable, explain what can run sequentially and which
   independent checks remain outstanding.
3. Give each worker a brief like the one below. Agents may share a default working directory.
   Set the worktree explicitly for each operation and confirm its root and branch before writing.
   Without isolation, keep one writer and parallelize read-only analysis. Coordinate shared caches,
   ports, browser sessions and generation.
4. Resolve worker questions centrally. Evaluate API options against common criteria and record
   compatibility costs. Pause only the dependent work when a decision exceeds current authority.
   Report verified progress and blockers.

### Worker brief

> Deliver [outcome] from [SHA] in [worktree and branch]. Read [rules and contracts] first.
> Edit only [paths]. [Owner] handles [shared files]. Respect [build and Git limits].
> Verify [positive case, rejection and regression]. Return the baseline, changes including new files,
> transfer method, decisions and risks, commands actually run, results and skipped checks.
> Report overlaps to the coordinator before touching another owner's files.

## Accept one change at a time

- Inspect the full diff including additions and deletions. Verify the base and ownership. Bring
  approved commits or reviewed patches into the integration tree in dependency order. Preserve
  newer shared edits. Reconcile divergent contracts and test both sides together. When commits are
  unavailable, keep separate patches or snapshots outside the repository.
- Freeze the candidate during verification and review. Exercise edge cases and neighboring consumers
  in the integrated tree. Check unrelated output against the baseline. For reproducible generation,
  [compare snapshots](references/snapshots.md) of the candidate and the clean rebuild.
- Give a different agent the review manual, exact revision or diff including new files, and acceptance
  criteria. Request read-only review without regeneration. Ask for concrete defects with locations,
  impact and unverified areas. An author's own checks do not count as independent review.
- Repeat affected checks and review after fixes. Recheck all dependent consumers after shared edits.
  When authorized, make one logical commit per accepted change following repository conventions.
- Keep a short handoff per step. Distinguish work in progress, diff received, verified together,
  accepted and integrated. Record task ID, base, candidate version, owner, decision, checks, review,
  risks and next action. Use the project's plan and log when applicable. Keep plan-only responses in chat.

## Integrate and report

Verify the whole batch on a single revision. Match each row of the plan to evidence and list omissions.

Before an authorized integration, recheck the target branch and its working tree. If it moved, revisit
the base and test the new combination. For an agreed fast-forward run `git merge --ff-only` with the
verified revision from the target branch. On divergence preserve the candidate separately until a
permitted integration method is clear. Without integration authority, hand over the reviewed diff
and acceptance instructions.

Check the final SHA, diff and working tree. Repeat checks that depend on the checkout. Clean up only
task-owned resources after verifying transfer of valuable changes. Preserve unaccepted drafts and
other people's processes. Report the location of the result, checks, remaining work, commits and any
publication.
