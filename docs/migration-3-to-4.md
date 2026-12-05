# Migration from 3.x to 4.0

Version 4.0 replaces the RecyclerView-based API with a Compose API.

| 3.x (View) | 4.0 (Compose) |
|------------|---------------|
| `CardStackView` + `CardStackLayoutManager` | `CardStack(items, state, config)` |
| `RecyclerView.Adapter` | `content` lambda of `CardStack` |
| `manager.setStackFrom(...)`, `setVisibleCount(...)`, ... | `CardStackConfig(stackFrom = ..., visibleCount = ...)` |
| `manager.setDirections(...)`, `setCanScrollHorizontal(...)` | `CardStackConfig(directions = ...)` |
| `SwipeAnimationSetting.Builder()` | `swipeDirection`, `swipeDurationMillis`, `swipeEasing` |
| `RewindAnimationSetting.Builder()` | `rewindDirection`, `rewindDurationMillis`, `rewindEasing` |
| `cardStackView.swipe()` / `rewind()` | `state.swipe(direction)` / `state.rewind()` (suspend) |
| `manager.topPosition` | `state.currentIndex` |
| `CardStackListener` with `View` parameters | `CardStackListener` with positions only |
| Package `com.yuyakaido.android.cardstackview` | `de.jensmuenker.cardstackview` |

## Removed without replacement

- `manualRewindDirections` (manual rewind gesture)
- `lastItemAppearingAnimationDuration`
- `overlayInterpolator` (use `Modifier.alpha` inside the overlay slot)
- `Duration` helper enum

`minSdk` is now 24. Version 3.2.0 and older stay available via their JitPack tags.
