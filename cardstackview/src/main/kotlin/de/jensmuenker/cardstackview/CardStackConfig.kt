package de.jensmuenker.cardstackview

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** All settings of a [CardStack]. The defaults match the View-based version 3.x. */
@Immutable
public data class CardStackConfig(
    val stackFrom: StackFrom = StackFrom.None,
    val stackLayout: StackLayout = StackLayout.Overlay,
    val stackStyle: CardStackStyle = CardStackStyle.Stack,
    val carouselSetting: CarouselSetting = CarouselSetting(),
    val visibleCount: Int = 3,
    val translationInterval: Dp = 8.dp,
    val scaleInterval: Float = 0.95f,
    val swipeThreshold: Float = 0.3f,
    val maxDegree: Float = 20f,
    val directions: List<Direction> = Direction.Horizontal,
    val swipeableMethod: SwipeableMethod = SwipeableMethod.AutomaticAndManual,
    val swipeDirection: Direction = Direction.Right,
    val swipeDurationMillis: Int = 200,
    val swipeEasing: Easing = FastOutLinearInEasing,
    val rewindDirection: Direction = Direction.Bottom,
    val rewindDurationMillis: Int = 200,
    val rewindEasing: Easing = LinearOutSlowInEasing,
) {
    init {
        require(visibleCount >= 1) { "visibleCount must be at least 1." }
        require(scaleInterval in 0f..1f) { "scaleInterval must be between 0.0 and 1.0." }
        require(swipeThreshold in 0f..1f) { "swipeThreshold must be between 0.0 and 1.0." }
        require(maxDegree in 0f..360f) { "maxDegree must be between 0 and 360." }
        require(swipeDurationMillis >= 0 && rewindDurationMillis >= 0) { "Durations must not be negative." }
    }
}
