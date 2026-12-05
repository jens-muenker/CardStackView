# Edge-to-Edge (CMP-21)

Source: Google AST `edge-to-edge` (Apache-2.0), adapted for Compose.

## MUST

- **targetSdk** ≥ 35 for full edge-to-edge behaviour.
- Every `ComponentActivity` with Compose calls `enableEdgeToEdge()` **before** `setContent { }`.
- Activities with a keyboard: `android:windowSoftInputMode="adjustResize"` in the manifest.
- Critical UI **MUST** respect system insets (status bar, navigation bar, IME): no covered FABs or list ends.

## SHOULD (Compose)

1. **Preferred:** `Scaffold` and pass `PaddingValues` to the content:

```kotlin
Scaffold { innerPadding ->
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .consumeWindowInsets(innerPadding),
        contentPadding = innerPadding,
    ) { /* … */ }
}
```

2. **Alternative:** Material 3 components with built-in inset handling, or `Modifier.safeDrawingPadding()`.
3. **Only one** inset strategy per screen: no double padding (Scaffold plus manual `systemBarsPadding` without `consumeWindowInsets`).

## IME (input fields)

- `TextField` / `OutlinedTextField`: if the keyboard overlaps, use `Modifier.imePadding()` or Scaffold insets.
- In hybrid screens (a View host with Compose): handle the IME at the **Compose root**, not only in the XML container.

## Hybrid XML and Compose

- XML activities and fragments: handle system bars with `WindowCompat.setDecorFitsSystemWindows(window, false)` only when edge-to-edge is active at activity level.
- Compose inside a `ComposeView`: resolve insets in the Compose tree; do not set fragment padding twice.
- See also `material-3/references/layout-and-responsive.md` (`WindowInsets`, `imePadding`).

## MUST NOT

- Use a fixed `padding(top = 24.dp)` instead of system insets.
- Enable edge-to-edge without inset handling on scrollable content.

## Review checklist

- [ ] `enableEdgeToEdge()` in all relevant activities?
- [ ] Lists and FABs at the bottom not covered by the navigation bar?
- [ ] IME does not cover the active input field?
- [ ] No double inset padding?

## See also

- `ui-jetpack-compose.md` (layout rules)
- `material-3` skill (Scaffold, M3 insets)
