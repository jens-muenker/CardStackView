package de.jensmuenker.cardstackview

/** Events of a [CardStack]. All methods are optional. */
public interface CardStackListener {
    /** The front card is being dragged. [ratio] is between 0 and 1. */
    public fun onCardDragging(
        direction: Direction,
        ratio: Float,
    ) {}

    public fun onCardSwiped(direction: Direction) {}

    public fun onCardRewound() {}

    public fun onCardCanceled() {}

    public fun onCardAppeared(position: Int) {}

    public fun onCardDisappeared(position: Int) {}

    public companion object {
        /** Listener that does nothing. */
        public val None: CardStackListener = object : CardStackListener {}
    }
}
