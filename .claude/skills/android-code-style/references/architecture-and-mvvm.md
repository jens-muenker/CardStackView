# Architecture

## SOLID principles

- **Single responsibility:** every class or component has one clear responsibility
- **Open/closed:** open for extension, closed for modification
- **Liskov substitution:** subtypes must be able to replace their base types
- **Interface segregation:** many specific interfaces instead of a few generic ones
- **Dependency inversion:** depend on abstractions, not concretions

## DRY (Don't Repeat Yourself)

- No code duplication
- Build reusable components and utilities
- Move shared logic into extension functions or utility classes
- In Compose: move structurally identical UI into shared composables, see [CMP-19](ui-jetpack-compose.md#cmp-19-reusable-compose-ui-and-structural-duplicates)

## KISS and YAGNI

- Prefer simple solutions, no over-engineering
- Implement only what is needed now; no premature optimization, no features for hypothetical requirements

## Clean code

- Meaningful names
- Small, focused functions
- Self-explanatory code; comments for complex logic only
- Explicit error handling, no ignored exceptions
- Constants instead of magic numbers

## Library architecture

```text
Public API          CardStack, CardStackState, CardStackConfig, CardStackListener
       |
Compose layer       layout, gestures, animation
       |
Pure logic          internal/SwipeMath, internal/CardTransform
```

- The public API is small; implementation details are `internal`.
- Pure logic has no Compose runtime dependency and is covered by JVM unit tests.
- State is hoisted into `CardStackState`; the composable renders it and forwards gestures.

## Sample app

The sample is a demo, not an app architecture reference: state down, events up, one composable per file.
