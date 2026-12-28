# API reference

Package `de.jensmuenker.cardstackview`. The API is declared with `explicitApi()`; everything in `internal` is private to the library.

## Composables

```kotlin
@Composable
fun <T> CardStack(
    items: List<T>,
    modifier: Modifier = Modifier,
    state: CardStackState = rememberCardStackState(),
    config: CardStackConfig = CardStackConfig(),
    listener: CardStackListener = CardStackListener.None,
    key: ((index: Int, item: T) -> Any)? = null,
    overlay: (@Composable BoxScope.(direction: Direction?, ratio: Float) -> Unit)? = null,
    content: @Composable BoxScope.(item: T, index: Int) -> Unit,
)

@Composable
fun rememberCardStackState(initialIndex: Int = 0): CardStackState
```

## CardStackState

| Member | Description |
|--------|-------------|
| `currentIndex` | Index of the top card |
| `status` | `Idle`, `Dragging`, `Swiping`, `Rewinding` |
| `offset` | Current drag offset of the top card in pixels |
| `dragDirection`, `swipeRatio` | Direction and progress (0 to 1) of the current gesture |
| `suspend swipe(direction, durationMillis): Boolean` | Swipes the top card away |
| `suspend rewind(): Boolean` | Brings the last swiped card back |
| `jumpTo(index)` | Jumps without animation |
| `CardStackState.Saver` | Saver used by `rememberCardStackState` |

## CardStackListener

A listener receives events only while a `CardStack` shows its state. A state kept longer, for example in a ViewModel, does not retain it.

All methods have empty defaults: `onCardDragging(direction, ratio)`, `onCardSwiped(direction)`, `onCardRewound()`, `onCardCanceled()`, `onCardAppeared(position)`, `onCardDisappeared(position)`.

## Enums and settings

`Direction`, `StackFrom`, `StackLayout`, `CardStackStyle`, `SwipeableMethod`, `CarouselOrientation`, `CarouselSetting`, `CardStackConfig`. See [Configuration](configuration.md).
