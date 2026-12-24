# CODEX.md — Project Instructions

This project uses a unified, tool-agnostic AI agent manual. To maintain project invariants, run commands, execute tasks,
and understand conventions, please defer to the root `AGENTS.md` file:

👉 [**AGENTS.md**](./AGENTS.md)

### Parallel worktrees

Codex discovers [`$parallel-worktrees`](.agents/skills/parallel-worktrees/SKILL.md) from this checkout.
For a planning pass, ask “Use `$parallel-worktrees` to split this migration among agents, propose
checks and local integration, and wait for my approval.” The project’s Git and review rules still apply.

---

### Core Guidelines Recap

* **Invariant:** `mui-kotlin/src/jsMain/kotlin/**` is 100% generated. NEVER edit it directly. All changes must be done
  in the generator source code under `buildSrc/src/main/kotlin/karakum/mui/**`.
* **Verification:** Verify generator changes by running `./gradlew build` and testing new API coverage on the playground
  with `./gradlew :playground:jsViteDev` (Vite port `5173`); see [`playground/README.md`](./playground/README.md) for
  routes, conventions and how to drive it.
* **Specialized Prompts:** Use the subagent instructions located under the `.agents/subagents/` directory (e.g.
  `.agents/subagents/mui-code-review.md`).
