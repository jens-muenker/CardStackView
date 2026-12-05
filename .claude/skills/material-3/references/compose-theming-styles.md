# Compose Styles API (MD3-STY)

Source: Google AST `styles` (Apache-2.0), complements `theming-and-dynamic-color.md`.

## Status

**Experimental**: only for **custom components** and **custom themes**, not for standard Material Design components.

## Requirements

| Requirement | Value |
|-------------|-------|
| `compileSdk` | ≥ 37 |
| Compose BOM | `2026.04.01+` or `foundation` ≥ `1.12.0-alpha01` |
| Opt-in | `-opt-in=androidx.compose.foundation.style.ExperimentalFoundationStyleApi` |

```kotlin
// build.gradle.kts (module)
kotlin {
    compilerOptions {
        freeCompilerArgs.add("-opt-in=androidx.compose.foundation.style.ExperimentalFoundationStyleApi")
    }
}
```

## When to use

- An own design system with reusable **component styles** instead of duplicated `Modifier` chains.
- Migrating layout properties (padding, background, size) into unified `Style` definitions.
- State-based styles (`pressed`, `hovered`, `focused`) through `Modifier.styleable`.

## When **not** to use

- Standard M3 buttons, text fields and cards: use `MaterialTheme` and M3 composables.
- Projects whose Compose migration is not finished.
- Projects still on Material 2: move to MD3 first.

## Core concepts

1. **`ComponentStyles` object:** central `Style` definitions per custom component.
2. **`Modifier.styleable`:** binds a style to a composable and animates states.
3. **Theme integration:** provide styles through a `CompositionLocal` or custom theme.
4. **Styles vs. modifiers:** styles for reusable token combinations, modifiers for one-off layout adjustments.

## Migration workflow

1. Analyze the theme structure (`Theme.kt`, color scheme, typography, shapes).
2. Create `ComponentStyles.kt` with one `Style` per custom component.
3. Move hardcoded `Modifier.padding/background/size` into styles step by step.
4. Define state transitions in the style instead of inline modifiers.

## MUST NOT

- Enable the Styles API without opt-in and compileSdk 37.
- Replace M3 component styling where `MaterialTheme` is enough.
- Use the experimental API in merge-blocking rules without justification in the PR.

## See also

- `theming-and-dynamic-color.md`
- `color-system.md`, `typography-and-shape.md`
