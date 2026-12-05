# XML → Compose Migration (CMP-22)

Source: Google AST `migrate-xml-views-to-jetpack-compose` (Apache-2.0), adapted for the project.

CardStackView itself is already pure Compose. Use this only when helping a consumer or the sample migrate View layouts.

## When to use

Migrate single XML layouts to Compose step by step: **UI only**, interop with existing fragments and ViewModels stays.

## MUST

- Migrate **incrementally**: one layout or candidate per PR, no big bang.
- ViewModel, domain and data layers stay **unchanged**; only the presentation layer changes.
- Visual parity before removing XML (screenshot baseline or existing screenshot test).
- After migrating, remove the XML layout and unused ViewBinding references.

## 10-step workflow

1. **Pick a candidate**: leaves first (list item, widget, simple detail row); not a complex coordinator or custom view monster.
2. **Analyze the layout**: hierarchy, custom views, `include`/`merge`, data binding vs. manual binding.
3. **Plan**: order, interop points (`ComposeView` in a fragment vs. a full Compose screen), documented risks.
4. **Baseline**: screenshot of the XML screen (Espresso, UI Automator or manual).
5. **Dependencies**: Compose BOM, compiler plugin, `compose-ui-tooling-preview` for previews if needed.
6. **Theming**: `MaterialTheme` or app theme at the Compose root; do not copy loose colors from XML.
7. **Migrate the layout**: declarative Compose; `Modifier` instead of `layout_*`; ViewModel state through `collectAsStateWithLifecycle()`.
8. **Validate**: compare against the baseline; check scroll, inset and IME behaviour.
9. **Replace usages**: `ComposeView.setContent { }` or a screen composable.
10. **Remove XML**: layout XML, and styles or drawables only if truly obsolete.

## Hybrid (fragment with ComposeView)

```kotlin
// Fragment: ViewBinding only for the ComposeView container
binding.composeHost.setContent {
    AppTheme {
        MigratedScreen(
            uiState = viewModel.uiState.collectAsStateWithLifecycle().value,
            onAction = viewModel::onAction,
        )
    }
}
```

- **MUST NOT:** call a repository or use case inside a composable.
- **SHOULD:** split screen and content as in `ui-jetpack-compose.md` (CMP-15).

## Candidate priority

| Priority | Candidate | Reason |
|----------|-----------|--------|
| High | List items, chips, small cards | Little state, high reuse |
| Medium | Simple detail sections | ViewModel already exists |
| Low | Complex custom views, WebView embeds | High interop effort |

## MUST NOT

- Maintain XML and Compose for the **same** UI in parallel for good.
- Migrate without theme integration (hardcoded `Color(0xFF…)`).
- Call `setContent` without lifecycle awareness in fragment hosts.

## Review checklist

- [ ] One candidate, one PR?
- [ ] ViewModel API unchanged?
- [ ] Baseline screenshot compared?
- [ ] XML and dead binding references removed?
- [ ] No repository access from composables?

## See also

- `ui-jetpack-compose.md` (CMP-11.3 migration)
- `material-3` skill (theming)
