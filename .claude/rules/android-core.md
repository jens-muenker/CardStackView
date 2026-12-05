---
description: Core rules for the CardStackView Compose library (library module, not an app stack)
paths:
  - "cardstackview/**/*.{kt,kts}"
  - "sample/**/*.{kt,kts}"
  - "**/build.gradle.kts"
  - "gradle/libs.versions.toml"
---

# Android Core (Library)

**MUST** = merge blocker, **SHOULD** = justify deviations in the PR, **MUST NOT** = forbidden.

- Pure Jetpack Compose. No Views, no RecyclerView, no AppCompat in `cardstackview/`.
- The public API stays small and stable: only `CardStack`, `CardStackState`, settings types and callbacks are `public`. Everything else is `internal` (`explicitApi()` is enabled).
- Public data types are `@Immutable` or `@Stable`. The library has no dependency on Hilt, Room or Retrofit and does no networking.
- Logic (thresholds, direction, transforms) lives in plain Kotlin that is testable with JVM unit tests.
- Java 21 (toolchain). `minSdk` and `compileSdk` are defined in the module build scripts only.
- Dependency versions live in the version catalog only. New dependencies need a reason and must pass the Trivy license policy.
- Line coverage of the library is at least 80 % (Kover `verify`); the sample app is excluded.
- Public API changes: add an entry to `CHANGELOG.md`; mark breaking changes with `!` in the commit.
