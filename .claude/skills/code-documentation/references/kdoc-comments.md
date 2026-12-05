# KDoc Comments

Kotlin documentation with KDoc (`/** … */`). Principles: `principles.md` (DOC-01–DOC-09). The comment text is written in English (DOC-02).

## DOC-04 (Kotlin)

| Tag | When |
|-----|------|
| `@param name` | Every function parameter |
| `@return` | Non-`Unit` return type |
| `@throws Type` | Checked or expected exceptions |
| `@property name` | Property in the primary constructor |

## Excluded paths (DOC-09)

- `**/build/` and generated sources

## Basic format

```kotlin
/**
 * Loads a user profile from the repository.
 *
 * @param id The unique user ID.
 * @return The loaded [Profile].
 * @throws DomainException on network or not-found errors.
 */
suspend fun loadProfile(id: String): Profile { ... }
```

## Primary constructor properties (`@property`)

```kotlin
/**
 * A conversion rule between two units.
 *
 * @property fromUnitId Source unit (canonical owner of the rule).
 * @property toUnitId Target unit.
 * @property factor Factor in the canonical storage direction.
 */
data class UnitConversionRule(
    val fromUnitId: Int,
    val toUnitId: Int,
    val factor: Double,
)
```

## State holders and composables

- State holders: why the state model looks as it does, side effects of public methods
- Composables: purpose and non-obvious parameters (state hoisting, callbacks)

## Forbidden

- Non-English doc text (DOC-02)
- Repeating the obvious without a why (DOC-03)
- Missing `@param` with several parameters (DOC-04)
