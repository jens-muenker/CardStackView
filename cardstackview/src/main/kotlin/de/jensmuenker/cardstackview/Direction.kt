package de.jensmuenker.cardstackview

/** Direction in which a card is swiped away. */
public enum class Direction {
    Left,
    Right,
    Top,
    Bottom,
    ;

    public companion object {
        public val Horizontal: List<Direction> = listOf(Left, Right)
        public val Vertical: List<Direction> = listOf(Top, Bottom)
        public val Freedom: List<Direction> = entries.toList()
    }
}
