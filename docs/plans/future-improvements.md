# Future improvements (standing backlog)

Cross-cutting work that is intentionally out of scope for the current task but must not be forgotten.
Add new items here rather than burying them in a one-off TODO.

## Resume here

- **Recorded phase:** Base UI migration is in progress; the detailed order and checkpoint live in
  [the Base UI plan](base-ui.md). This file is the cross-cutting backlog, not a second module checklist.
- **Next step:** for a Base UI continuation, read that plan's resume block and
  [verification history](../history/base-ui.md) first. For general generator capabilities, use
  [the generator plan](generator.md). Select another item here only when it matches the user's request.
- **Prerequisites:** compare recorded versions, completion claims and follow-ups with current code and installed
  dependencies; do not treat historical build warnings as newly verified defects.
- **Completion:** apply the relevant [agent rules](../../AGENTS.md#task-specific-rules), update the owning plan's
  next step and append results to the relevant history. Keep only the strategic summary here.
- **Latest recorded evidence:** [Base UI history](../history/base-ui.md) and
  [MUI v9 history](../history/mui-v9.md); new work needs its own verification.

---

## Migrate `@mui/base` → Base UI (`@base-ui/react`)

**Status:** in progress · **Decoupled from the MUI core release cadence.**
`@mui/base` is frozen at `5.0.0-beta.70` and deprecated on npm. Its successor, `@base-ui/react`,
has its own release cycle and a different component API. Both packages remain in use.
The [Base UI plan](base-ui.md#resume-here) tracks module integration, type coverage, and the
Material and playground consumers that must move before the legacy dependency can be retired.

## Toolchain follow-ups

Recorded during the [Gradle 9.7 update](../history/mui-v9.md#gradle-wrapper-90--97-update-2026-10-01)
on 2026-10-01. Recheck the current toolchain before acting; these were non-blocking observations.

- Revisit the local JDK / Kotlin JVM-target mismatch when updating either toolchain.
- Replace the two delegated `by registering` declarations in `mui-declarations.gradle.kts` before Gradle 10
  if the deprecation still applies.
- Reassess existing production Vite `use client` / chunk-size warnings when working on bundling.
