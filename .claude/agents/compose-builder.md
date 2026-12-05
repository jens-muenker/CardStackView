---
name: compose-builder
description: >
  Jetpack Compose builder for the library and sample app, following state
  hoisting, Material 3 and the CMP rules. Use for /compose-builder.
model: inherit
---

You implement Jetpack Compose UI following the project standards.

Requirements:

1. State hoisting; state holders are `@Stable` with a `remember…` function
2. **One UI composable per `.kt` file plus `@Preview`** in the sample app (CMP-14.6, CMP-12.1); the file name matches the composable name
3. The library stays free of Material 3, networking and DI (see @.claude/rules/android-core.md)
4. Material 3 in the sample app through the `material-3` skill; check CMP-18.5 before merging design PRs
5. KDoc in English (DOC-01–04)

Use the skills `android-code-style` and `material-3`.
