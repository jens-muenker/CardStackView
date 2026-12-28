# Performance

Compose library without caches, images or background work. Memory limits apply to the consuming app; the library must stay cheap and must not retain what the app passes in. Rules: `.claude/rules/android-performance.md` (PERF-01–PERF-06).

## Recomposition

State that changes every frame belongs in the draw phase:

```kotlin
Modifier.graphicsLayer { translationX = state.offset.x }
```

A slot that needs the value as a parameter gets its own composable, so that only this scope recomposes:

```kotlin
@Composable
private fun BoxScope.TopOverlay(
    state: CardStackState,
    overlay: @Composable BoxScope.(Direction?, Float) -> Unit,
) {
    val ratio = state.swipeRatio
    overlay(if (ratio > 0f) state.dragDirection else null, ratio)
}
```

Do not add `@Immutable` or `ImmutableList` to force skipping: strong skipping already compares unstable parameters by instance.

## Allocations

Code inside `graphicsLayer` runs for every card and frame. Reuse a remembered holder (`CardTransform`) and avoid `Pair` or other generic tuples there.

## Retained references

A `CardStackState` may live in a ViewModel. Everything a composable attaches to it has to be detached in `onDispose`, and only by the composable that attached it: during screen transitions the successor is composed before the predecessor leaves.

## Card content

All `visibleCount` cards are composed at once. The sample and the docs must not suggest loading images in full resolution.

## R8

- The library itself is not minified; the consuming app optimizes it.
- `./gradlew :sample:assembleRelease` builds the sample with R8.
- Keep rule impact: skill `r8-analyzer`, task `:sample:analyzeReleaseR8Config`.

## Measuring

| Question | Tool |
|----------|------|
| Does a gesture recompose too much? | Compose UI test that counts `key` or slot invocations |
| Stability of parameters | Compose compiler reports |
| Memory of the sample | `adb shell dumpsys meminfo de.jensmuenker.cardstackview.sample` |
| Startup and frame time | Macrobenchmark on a physical device; emulators are too noisy for small effects |
