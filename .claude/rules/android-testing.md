---
description: Android testing — AAA, fakes over mocks, Compose UI tests
paths:
  - "cardstackview/src/test/**/*.kt"
  - "cardstackview/src/androidTest/**/*.kt"
  - "sample/src/**/*.kt"
---

# Android Testing

## Unit tests

- Arrange-Act-Assert pattern
- **SHOULD** prefer fakes over Mockito mocks
- Test pure logic (swipe math, transforms, configuration) without Compose

## Coroutines and state

- Drive animations with the Compose test clock, no `Thread.sleep` or real delays

## UI tests

- Compose: `createComposeRule()`, semantics, `onNodeWithText` / `onNodeWithTag`
- Tests run on the JVM with Robolectric

## Naming

- `*Test.kt` in a mirrored package under `test/` or `androidTest/`

## Mutation testing (PIT)

- **SHOULD** apply PIT to pure logic (`src/test`), not to Compose or `androidTest`

Details:

- @.claude/skills/android-code-style/references/testing.md
