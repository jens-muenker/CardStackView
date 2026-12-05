---
description: Android PR code review checklist — CMP-15, CMP-18.5
paths:
  - "cardstackview/**/*.kt"
  - "sample/**/*.kt"
---

# Android Code Review

When reviewing PRs or diffs, use this structure:

## Critical (must fix)

- [Rule ID]: issue → concrete fix

## Suggestion (should fix)

- …

## Nice to have

- …

## Checklist sources

- Master: @.claude/skills/android-code-style/references/code-review-checklists.md
- XML views do not exist in this project (pure Compose, see AGENTS.md)
- Compose: CMP-15 + CMP-18.5 + CMP-14.6 (one composable per file) + CMP-12.1 (preview) in @.claude/skills/android-code-style/references/ui-jetpack-compose.md
- MD3: @.claude/skills/material-3/SKILL.md for Compose UI changes

Always cite rule IDs (CMP-xx). For an architecture review, delegate to the `/android-reviewer` subagent.
