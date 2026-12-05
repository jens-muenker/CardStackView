package de.jensmuenker.cardstackview

/** Defines whether cards may be swiped by gesture, by code or both. */
public enum class SwipeableMethod {
    AutomaticAndManual,
    Automatic,
    Manual,
    ;

    public fun canSwipe(): Boolean = canSwipeAutomatically() || canSwipeManually()

    public fun canSwipeAutomatically(): Boolean = this == AutomaticAndManual || this == Automatic

    public fun canSwipeManually(): Boolean = this == AutomaticAndManual || this == Manual
}
