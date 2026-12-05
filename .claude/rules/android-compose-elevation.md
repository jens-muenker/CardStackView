---
description: MD3 elevation instead of hard shadows in Compose (CMP-18.2.7)
paths:
  - "sample/src/**/*.kt"
---

# Compose Elevation (CMP-18.2.7)

Authoritative details: @.claude/skills/android-code-style/references/ui-jetpack-compose.md (CMP-18.2.5–18.2.8)

## MUST

- Express depth through M3 `Surface`/`Card`: `tonalElevation` first (theme elevation tokens)
- `shadowElevation` only as a secondary cue on light surfaces, never alone
- Screen chrome: top bar + `HorizontalDivider(outlineVariant)`; avoid `shadowElevation` on chrome

## MUST NOT

- Hard offset shadows (`drawBehind` rectangles, fake drop-shadow tricks with `Box` padding)
- `modifier.shadow()` for card chrome
- Magic `2.dp` elevation literals in feature composables (CMP-18.2.8)

## Exceptions

- Brand logos with an intentional offset shadow
- Stacked card UIs that deliberately use flat elevation tokens
