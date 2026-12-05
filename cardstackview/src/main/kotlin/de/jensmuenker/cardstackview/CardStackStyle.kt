package de.jensmuenker.cardstackview

/** Presentation of the waiting cards: classic stack or carousel. */
public enum class CardStackStyle {
    Stack,
    Carousel,
}

/**
 * Arrangement of the cards relative to each other.
 *
 * [Overlay] stacks the cards on top of each other like Tinder, [Linear] lines them up one behind another
 * ([CardStackConfig.translationInterval] is then the spacing).
 */
public enum class StackLayout {
    Overlay,
    Linear,
}
