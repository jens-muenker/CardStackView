# Configuration

All settings live in the immutable `CardStackConfig`. Pass it to `CardStack(config = ...)`; invalid values throw `IllegalArgumentException`.

| Property | Default | Description |
|----------|---------|-------------|
| `stackFrom` | `None` | Side from which waiting cards peek out (`Top`, `TopAndLeft`, `Bottom`, `Left`, ...) |
| `stackLayout` | `Overlay` | `Overlay` stacks cards, `Linear` places them in sequence |
| `stackStyle` | `Stack` | `Stack` or `Carousel` |
| `carouselSetting` | `CarouselSetting()` | Orientation, `scaleMultiplier`, `minScale`, `tiltAngle` for the carousel |
| `visibleCount` | `3` | Number of composed cards (at least 1) |
| `translationInterval` | `8.dp` | Offset between cards (spacing for `Linear`) |
| `scaleInterval` | `0.95f` | Scale factor per step (0 to 1) |
| `swipeThreshold` | `0.3f` | Share of half the card size that completes a swipe (0 to 1) |
| `maxDegree` | `20f` | Maximum rotation while dragging |
| `directions` | `Direction.Horizontal` | Allowed swipe directions. Others are blocked while dragging |
| `swipeableMethod` | `AutomaticAndManual` | Gesture, code, or both |
| `swipeDirection` | `Right` | Default direction of `state.swipe()` |
| `swipeDurationMillis` / `swipeEasing` | `200` / `FastOutLinearInEasing` | Swipe animation |
| `rewindDirection` | `Bottom` | Side from which the card returns on `rewind()` |
| `rewindDurationMillis` / `rewindEasing` | `200` / `LinearOutSlowInEasing` | Rewind and cancel animation |

## Examples

```kotlin
// Tinder style with all four directions
CardStackConfig(stackFrom = StackFrom.Top, directions = Direction.Freedom)

// Carousel
CardStackConfig(
    stackStyle = CardStackStyle.Carousel,
    carouselSetting = CarouselSetting(CarouselOrientation.Horizontal, tiltAngle = 12f),
)

// Buttons only, no gestures
CardStackConfig(swipeableMethod = SwipeableMethod.Automatic)
```
