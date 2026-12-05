---
name: android-code-style
description: >
  Android/Kotlin conventions for CardStackView (naming, Compose CMP-00–20, tests, security, performance).
  Use when writing or reviewing Android code or Compose UI. For MD3 tokens and components also load material-3.
paths:
  - "cardstackview/src/**/*.kt"
  - "cardstackview/src/**/*.xml"
  - "sample/src/**/*.kt"
---

# Android Code Style (CardStackView)

Package `de.jensmuenker.cardstackview`. Where this conflicts with generic Android knowledge, **this skill wins**.
Passive rules: `.claude/rules/android-*.md`. Slash: `/android-code-style [review|compose|architecture|test]`.

Levels: **MUST** blocks the merge, **SHOULD** means justify the deviation in the PR, **MUST NOT** is forbidden.

CardStackView is a library with a small sample app. App-level guidance in the references (ViewModels, DI, data layers) applies only where such code actually exists; the library rules in `.claude/rules/android-core.md` take precedence.

## Which file for which topic

Paths are relative to `references/`; read only the matching file.

| Topic | File |
|-------|------|
| MVVM, layers, project structure, date and time (AND-DT) | `architecture-and-mvvm.md` |
| Naming, packages, comments | `code-style-and-naming.md` |
| KDoc (DOC-01–DOC-09) | [`code-documentation`](../code-documentation/SKILL.md) |
| Compose (CMP-00–20) | `ui-jetpack-compose.md` (Compose work only) |
| MD3 tokens, components, audit | [`material-3`](../material-3/SKILL.md) |
| Tests (fakes, AAA, PIT) | `testing.md` |
| Security, intents, ProGuard | `security.md` |
| Performance | `performance.md` |
| Edge-to-edge and insets (insets work only) | `edge-to-edge.md` |
| XML → Compose (migration only) | `migrate-xml-to-compose.md` |
| PR review | `code-review-checklists.md` (points to the topic files) |

## Gotchas

| Gotcha | Rule |
|--------|------|
| `collectAsState()` | `collectAsStateWithLifecycle()` (CMP-00.4) |
| Side effects in the composable body | `LaunchedEffect`/`DisposableEffect` (CMP-04) |
| Large list in a `Column` | `LazyColumn` with `key` (CMP-05) |
| Hardcoded colors, custom buttons instead of M3 | `MaterialTheme.colorScheme`, M3 components (CMP-08, CMP-18) |
| Mocks instead of fakes | Prefer fakes |
| HTTP, tokens in logs | HTTPS only, no secrets in logs |
| Missing KDoc | DOC-01–DOC-04, tests included |
| `androidx.compose.material` (M2), fixed button height, `width(360.dp)` roots | Forbidden |

## Compose screen pattern (sample app)

```kotlin
@Composable
fun SampleScreen() {
    val state = rememberCardStackState()
    SampleContent(state = state)
}

@Composable
fun SampleContent(state: CardStackState) { … }
```

Compose PR: tick off CMP-15 and CMP-18.5 and load [`material-3`](../material-3/SKILL.md).

## Review mode

Output: Critical / Suggestion / Nice to have with rule ID. Checklist: `references/code-review-checklists.md`.
