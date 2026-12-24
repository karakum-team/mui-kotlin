# mui-kotlin coordination

Paths below are relative to the repository root. Apply current instructions and the user's
authorization for this batch.

## Sources and ownership

1. Read `AGENTS.md`, applicable files in `.agents/rules/`, the live plan's **Resume here** block and
   relevant acceptance records. For Base UI use `docs/plans/base-ui.md` and `docs/history/base-ui.md`.
   Reconcile open items with commits and installed npm typings.
2. Compare Kotlin API options with pinned declarations, current consumers and recent analogous
   decisions in JetBrains/kotlin-wrappers. Check public FC access, inference, nullability and invalid
   calls. Record alternatives, the decision, compatibility costs and Kotlin limitations.
3. Change the generator under `buildSrc/src/main/kotlin/karakum/mui/`. Never hand-edit
   `mui-kotlin/src/jsMain/kotlin/`. In Base UI Group 4, agents prepared Slider, callbacks and utility
   types separately. The coordinator integrated shared converters, ran generation and builds in one
   tree and maintained the log. Reassign work according to the current dependencies.
4. Follow `.agents/subagents/mui-code-review.md` for independent review. Supply a frozen diff, new
   files, tests and generated examples. The reviewer works read-only without Gradle. Check current
   commit, publication and Air rules. Group 4's local integration exception applied only to that batch.

## Verify generator changes

- Read `.agents/rules/generator-verification.md` and `playground/README.md`. Check source `.d.ts`,
  JS exports and Kotlin types. Register samples for new components and narrowed types. When testing
  invalid calls, compile negative examples separately and confirm the expected diagnostics.
  An infrastructure failure cannot establish that a call was rejected.
- Run normal formatted generation in the integration tree, for example
  `./gradlew :mui-kotlin:build :buildSrc:test`. Take a [snapshot](snapshots.md) of
  `mui-kotlin/src/jsMain/kotlin`. Inspect the diff, unrelated packages and runtime bindings.
- Run a clean build, compile both modules and sync the development bundle. Compare with the
  candidate snapshot. After authorized staging or commit, check
  `git diff --exit-code -- mui-kotlin/src/jsMain/kotlin` and look for untracked output.

```sh
./gradlew :mui-kotlin:clean build :buildSrc:test \
  :mui-kotlin:compileKotlinJs :playground:compileKotlinJs \
  :playground:jsDevelopmentExecutableCompileSync
```

- For visible browser verification use Chrome DevTools CLI with `--headless=false`. Start or locate
  `:playground:jsViteDev` for this worktree. Read the actual port from its output and wait for the
  bundle sync. Exercise affected routes and `#/all` with real interactions, status, console and DOM
  checks. For shared inheritance edits cover all affected samples. Prove state changes on routes
  without built-in counters.
- On `#/all` wait for a settled aggregate. Compare distinct `[data-sample]` frames with the registry,
  count `[data-check]`, confirm zero `[data-check=fail]` and reconcile `#all-summary` with the console.
  Check resource errors and exceptions separately. Use current counts. Recheck the target build
  after switching worktrees.
- During Group 4 a clean build passed while two DOM inheritance paths broke the `className` setter
  at runtime. For similar symptoms verify the loaded bundle, rebuild the library and playground
  from scratch, inspect the linked JS, repeat the failing interaction and add a regression test.
- Update the live plan's status and next step. Record evidence and limitations in the history
  following documentation rules. Track module integration separately from full type coverage.
