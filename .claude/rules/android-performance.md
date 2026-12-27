---
description: Performance and memory rules PERF-01–PERF-06 for the library and the sample app
paths:
  - "cardstackview/**"
  - "sample/**"
---

# Android Performance and Memory

**MUST** = merge blocker, **SHOULD** = justify deviations in the PR, **MUST NOT** = forbidden.

- PERF-01 **MUST NOT** ship package-wide or `public *` consumer keep rules. The library uses no reflection; if a rule becomes necessary, name the exact class and the reason.
- PERF-02 **MUST** read per-frame state (`offset`, `swipeRatio`) in draw or layout lambdas. Where composition needs it, isolate the read in its own composable: `Box`, `Column` and `key` are inline and open no recompose scope.
- PERF-03 **MUST** release consumer objects (listeners, lambdas) from hoisted state when the composable leaves (`DisposableEffect`).
- PERF-04 **SHOULD** avoid allocations per card and frame.
- PERF-05 **MUST** keep `:sample:assembleRelease` (R8) green.
- PERF-06 **SHOULD** measure before claiming a gain, and add no baseline profile without a measured benefit (narrows CMP-06.5 for this library).

Details and measuring: @.claude/skills/android-code-style/references/performance.md
