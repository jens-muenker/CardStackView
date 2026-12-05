# Usage guides

## Overlays (like / dislike)

The `overlay` slot is drawn on the top card. `direction` is `null` when the card is not moved, `ratio` runs from 0 to 1.

```kotlin
CardStack(
    items = items,
    overlay = { direction, ratio ->
        if (direction == Direction.Right) Text("LIKE", Modifier.alpha(ratio))
        if (direction == Direction.Left) Text("NOPE", Modifier.alpha(ratio))
    },
) { item, _ -> ItemCard(item) }
```

## Paging

Swiped cards stay in the list. Append new items when the stack runs low:

```kotlin
val listener = remember {
    object : CardStackListener {
        override fun onCardAppeared(position: Int) {
            if (position == items.size - 3) viewModel.loadMore()
        }
    }
}
```

Use `key` so cards keep their identity when the list changes.

## Callbacks

Implement only what you need of `CardStackListener`. Use `onCardSwiped(direction)` to react to a decision and `onCardCanceled()` when a drag ends below the threshold.

## Custom animations

Set `swipeDurationMillis`, `swipeEasing`, `rewindDurationMillis` and `rewindEasing` in `CardStackConfig`, or pass `durationMillis` to a single `state.swipe(...)` call.

## Rewind

`state.rewind()` moves the previous card back from `config.rewindDirection`. It returns `false` on the first card.
