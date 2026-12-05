# Compose Adaptive UI (MD3-ADP)

Source: Google AST `adaptive` (Apache-2.0), complements `layout-and-responsive.md` and `navigation-patterns.md`.

## Requirements

- **Compose** for all affected screens.
- **Navigation 3** for scene and multi-pane layouts.

## MUST

- Build adaptive layouts with **window size classes** or Material 3 adaptive scaffolds; fixed width breakpoints must not be the only strategy.
- Adapt navigation to the form factor: bottom bar (phone portrait) → navigation rail (tablet, unfolded foldable).
- Use multi-pane only if the content justifies it.

## Workflow (subset depending on the task)

1. **Verify UI:** `@Preview` for phone, foldable, tablet and desktop (`FormFactorPreviews` pattern); screenshot tests where useful.
2. **Adaptive navigation:** `NavigationSuiteScaffold` or an adaptive bar and rail.
3. **Multi-pane:** `ListDetailPaneScaffold`, `SupportingPaneScaffold`; Navigation 3 scenes for per-pane back stacks.
4. **List columns:** grid, FlexBox or `LazyVerticalGrid` instead of a narrow phone list on tablets.
5. **App bar on scroll:** `exitUntilCollapsed` for more content space.

## Form factor previews

```kotlin
@Preview(name = "Phone", device = Devices.PHONE, showBackground = true)
@Preview(name = "Foldable", device = Devices.FOLDABLE, showBackground = true)
@Preview(name = "Tablet", device = Devices.TABLET, showBackground = true)
@Preview(name = "Desktop", device = Devices.DESKTOP, showBackground = true)
annotation class FormFactorPreviews
```

## MediaQuery, Grid and FlexBox

- Use the **MediaQuery API** for pointer (mouse) and text input (keyboard); do not assume touch only.
- Use **Grid/FlexBox** for a responsive column count instead of manual `when (windowSizeClass)`.
- Use **Navigation 3 scenes** for pane-specific back stacks.

## Typical adjustments

| Form factor | Adjustment |
|-------------|------------|
| Phone | Bottom navigation, single pane |
| Tablet and foldable | Navigation rail, list-detail |
| Desktop (rare) | Rail plus wider content columns |

## MUST NOT

- Scale a phone layout 1:1 to watch or XR.
- Build adaptive navigation without inset handling.
- Run two parallel navigation systems on the same screen.

## See also

- `layout-and-responsive.md`
- `navigation-patterns.md`
