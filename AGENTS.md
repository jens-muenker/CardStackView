# AGENTS.md

CardStackView is a pure **Jetpack Compose library** for swipeable card stacks (since 4.0.0, previously RecyclerView). Java 21, Kotlin, Gradle (Kotlin DSL, version catalog).

## Structure

| Path | Content |
|------|---------|
| `cardstackview/` | Library (`src/main`, `src/test`) |
| `sample/` | Compose demo app |
| `docs/` | User documentation (API, configuration, guides, migration 3 → 4) |
| `.github/` | Workflows, templates |

## Branches and releases

Only `main` and `develop`. Details: `.claude/skills/git-flow/SKILL.md`. A release creates the tag `X.Y.Z` automatically; JitPack builds from it.

## Commands

```bash
./gradlew ktlintCheck :cardstackview:lintDebug testDebugUnitTest koverVerify :sample:assembleDebug :sample:assembleRelease
```

## Quality gates (CI, GitHub-hosted runners)

ktlint, Android Lint, unit tests, Kover with at least 80 % line coverage, R8 release build of the sample, Trivy (filesystem, SBOM, licenses), gitleaks, SemVer gate.

## Rules, skills, agents

- General: `.claude/rules/general-principles.md`. Stack: `.claude/rules/android-*.md`.
- Skills (`.claude/skills/`): `android-code-style`, `jetpack-compose-performance`, `migrate-xml-views-to-jetpack-compose`, `material-3`, `agp-9-upgrade`, `r8-analyzer`, `markdown-docs`, `code-documentation`, `git-flow`.
- Agents (`.claude/agents/`): `compose-builder`, `android-reviewer`, `android-verifier`, `testing-specialist`, `performance-specialist`, `mobile-a11y-specialist`, `markdown-reviewer`, `mermaid-auditor`.
- No AI authorship notes in commits, PRs, issues or comments of this project.
