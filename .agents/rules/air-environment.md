# Working in the Air Environment

These rules apply when the agent runs in the Air agentic development environment: `AIR_*` environment variables are
set (for example `AIR_AGENT_HOST_VERSION`), or the current branch is a session branch named `air/<session>`.

## What Air does with git

* When pushing is enabled for the session, Air commits **everything left in the working tree** at the end of every
  agent turn to the session branch `air/<session>` and pushes it to `origin`. `main` is not touched.
* The automatic commit has the message `Auto-commited changes` and a `Co-Authored-By` trailer. Both violate
  [Commit messages](commit-messages.md), so such a commit must never reach `main` as is.
* The automatic commit is a transport snapshot, **not** a human commit or approval. [Rules #3–#4](../../AGENTS.md)
  still apply: changes are handed over for human review, and the agent commits only when the human explicitly asks.
* Between turns Air may reset the local session branch to its remote state. Local commits or amends that were not
  pushed in the same turn can disappear from the branch.

## Rules

1. **Check the actual state before any git operation.** Run `git fetch origin`, `git status -sb`,
   `git branch -vv` and `git log --oneline -3`. Do not assume the local branch still looks as it did at the end of
   the previous turn.
2. **Keep the working tree limited to the task.** Anything left in it, including scratch files, is committed and
   pushed at the end of the turn. Put temporary output outside the repository.
3. **When the human approves a commit, rewrite the automatic commit instead of creating a new one.** The changes are
   usually already committed, so `git commit` reports nothing to commit. Give the commit the message prepared under
   [Commit messages](commit-messages.md), with no trailers:
   * one logical change: `git commit --amend -m '<title>'`;
   * several automatic commits or several logical changes: `git reset --soft <base>` onto the last commit the human
     accepted, then make the intended commits.

   Confirm the content is unchanged with `git diff --quiet <old-sha> <new-sha>`.
4. **Push the rewritten session branch in the same turn**, otherwise the next reset may discard it:
   `git push --force-with-lease=air/<session>:<old-sha> origin air/<session>`. Force-push only the current session
   branch and only with the human's approval in the current conversation. Never force-push `main` or another branch.
5. **Move commits to `main` only on explicit request.** After `git fetch origin`, check that `origin/main` is the
   parent of the commits (a fast-forward). Then run `git push origin <sha>:refs/heads/main` and
   `git branch -f main origin/main`. If `origin/main` has moved, stop and ask whether to rebase or open a PR.
6. **Report the result** with the commit hashes of `main` and the session branch on `origin`.
