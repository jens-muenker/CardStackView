---
description: Jetpack Compose rules CMP-00–20 for the library and the sample app
paths:
  - "cardstackview/src/**/*.kt"
  - "sample/src/**/*.kt"
---

# Android Compose

## Mandatory patterns

- **State hoisting:** state down, events up; expose state holders as `@Stable` classes with a `remember…` function
- **One UI composable per file plus `@Preview`** in the sample app (CMP-14.6, CMP-12.1); the file name matches the composable name
- Side effects only through `LaunchedEffect`, `DisposableEffect` and similar (CMP-04), never in the composable body
- Long lists: `LazyColumn`/`LazyRow` with `key` (CMP-05, CMP-20.4.4)
- Read frequently changing state (drag offset) in layout or draw phase lambdas such as `graphicsLayer`
- Every public composable accepts a `modifier: Modifier = Modifier` parameter

## Material 3

- The library depends on Compose Foundation only; Material 3 is used in the sample app
- No `Color(0xFF…)` or magic `fontSize` in feature composables (CMP-08, CMP-18)
- Official M3 components, no `Box` + `clickable` instead of `Button` (CMP-18.3.3)
- Full MD3 tokens and audit: @.claude/skills/material-3/SKILL.md

## Before merge

Check CMP-15 and CMP-18.5 in @.claude/skills/android-code-style/references/ui-jetpack-compose.md
