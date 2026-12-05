# FAQ

**Can I disable gestures and use buttons only?** Yes: `SwipeableMethod.Automatic`.

**Can I block a direction?** Set `directions`, for example `listOf(Direction.Right)`. Other directions cannot be dragged.

**How do I remove swiped cards from my data?** Observe `onCardSwiped` and remove the item in your model. Keep `key` stable and adjust `state.currentIndex` with `jumpTo` if the list shrinks.

**The cards flicker when I add data.** Provide `key` so Compose can match cards across list changes.

**Does it work with Views?** Version 4 is Compose only. Use `ComposeView`, or stay on 3.2.0.

**Which minSdk?** 24.
