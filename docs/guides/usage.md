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

## Performance and memory

- Build your release with R8. The library ships no keep rules and needs none.
- All `visibleCount` cards are composed at the same time, so their images are in memory together. Keep the count low and load images at the size they are shown, for example with an image loader such as Coil. `painterResource` decodes a bitmap in full resolution.
- `remember` a `CardStackListener` that you create inside a composable. A new listener object on every recomposition prevents Compose from skipping the stack.

## Indicators without recomposition

The `overlay` slot is recomposed on every frame of a gesture. For an elaborate or animated indicator, draw it as part of the card instead and read the progress inside `graphicsLayer`. Then dragging recomposes neither the stack nor the cards.

```kotlin
val state = rememberCardStackState()

CardStack(items = items, state = state) { item, index ->
    ItemCard(item)
    Text(
        "LIKE",
        Modifier.graphicsLayer {
            val likes = index == state.currentIndex && state.dragDirection == Direction.Right
            alpha = if (likes) state.swipeRatio else 0f
        },
    )
}
```
