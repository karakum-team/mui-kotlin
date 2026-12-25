[![CI Status](https://github.com/karakum-team/mui-kotlin/workflows/declarations/badge.svg)](https://github.com/karakum-team/mui-kotlin/actions)
[![Kotlin](https://img.shields.io/badge/kotlin-2.0.0-blue.svg?logo=kotlin)](http://kotlinlang.org)

# [MUI](https://github.com/mui-org/material-ui) Kotlin

| Library            | NPM version                                              | Version                                                                                                                                                                                                |
|--------------------|----------------------------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------| 
| MUI Material       | ![npm](https://img.shields.io/npm/v/@mui/material)       | [![Maven Central](https://img.shields.io/maven-central/v/org.jetbrains.kotlin-wrappers/kotlin-mui-material)](https://mvnrepository.com/artifact/org.jetbrains.kotlin-wrappers/kotlin-mui)                       |
| MUI Icons          | ![npm](https://img.shields.io/npm/v/@mui/icons-material) | [![Maven Central](https://img.shields.io/maven-central/v/org.jetbrains.kotlin-wrappers/kotlin-mui-icons-material)](https://mvnrepository.com/artifact/org.jetbrains.kotlin-wrappers/kotlin-mui-icons)           |
| MUI Lab            | ![npm](https://img.shields.io/npm/v/@mui/lab)            | [![Maven Central](https://img.shields.io/maven-central/v/org.jetbrains.kotlin-wrappers/kotlin-mui-lab)](https://mvnrepository.com/artifact/org.jetbrains.kotlin-wrappers/kotlin-mui-lab)                       |
| MUI X Tree View    | ![npm](https://img.shields.io/npm/v/@mui/x-tree-view)    | [![Maven Central](https://img.shields.io/maven-central/v/org.jetbrains.kotlin-wrappers/kotlin-muix-tree-view)](https://mvnrepository.com/artifact/org.jetbrains.kotlin-wrappers/kotlin-muix-tree-view) |
| MUI X Date Pickers | ![npm](https://img.shields.io/npm/v/@mui/x-date-pickers) | [![Maven Central](https://img.shields.io/maven-central/v/org.jetbrains.kotlin-wrappers/kotlin-muix-date-pickers)](https://mvnrepository.com/artifact/org.jetbrains.kotlin-wrappers/kotlin-muix-date-pickers)                       |

## Base UI migration

Migration to `@base-ui/react` is **in progress**, alongside the frozen `@mui/base` bindings.
The generator exposes bindings from **all 43 public runtime modules** of `@base-ui/react` **1.9.0**
in the `baseui` package. The playground covers them in 42 registered samples. Radio and Toggle
each share a sample with their group. Slider has a second sample for styling.
Generated Material declarations are independent of `mui.base`. The legacy runtime checks
remain in the playground. The [Base UI plan](docs/plans/base-ui.md) tracks upstream
adoption, gaps in type coverage and prerequisites for retirement.
See the [playground guide](playground/README.md) to run the samples.

## Plans and history

| Work area | Current plan | Completed work and verification |
|---|---|---|
| Base UI migration | [Base UI](docs/plans/base-ui.md) | [Acceptance log](docs/history/base-ui.md) |
| Generator limitations and deferred MUI work | [Generator](docs/plans/generator.md) | [MUI 6](docs/history/mui-v6.md), [MUI 7](docs/history/mui-v7.md), [MUI 9](docs/history/mui-v9.md) |
| Future work | [Future improvements](docs/plans/future-improvements.md) | Evidence linked from each plan |

Live plans begin with **Resume here**: the current state, next task, prerequisites, and verification references.
History preserves the results and decisions from the recorded revision.

## Integration with Agentic Tools

[AGENTS.md](AGENTS.md) contains the shared project instructions for AI coding agents. The repository provides
tool-specific entry points that reference it:

- **Claude CLI (Claude Code):** [CLAUDE.md](CLAUDE.md).
- **Gemini CLI:** [GEMINI.md](GEMINI.md).
- **Codex:** [CODEX.md](CODEX.md).

For Cursor or Windsurf, configure `.cursorrules` or `.windsurfrules` to reference [AGENTS.md](AGENTS.md).
