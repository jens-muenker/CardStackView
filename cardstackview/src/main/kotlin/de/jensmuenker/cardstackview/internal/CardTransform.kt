package de.jensmuenker.cardstackview.internal

import de.jensmuenker.cardstackview.CardStackConfig
import de.jensmuenker.cardstackview.CardStackStyle
import de.jensmuenker.cardstackview.CarouselOrientation
import de.jensmuenker.cardstackview.StackFrom
import de.jensmuenker.cardstackview.StackLayout
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/** Presentation of a waiting card, depending on its depth in the stack. */
internal data class CardTransform(
    val scale: Float,
    val translationX: Float,
    val translationY: Float,
    val rotationX: Float = 0f,
    val rotationY: Float = 0f,
) {
    companion object {
        val Identity = CardTransform(1f, 0f, 0f)

        /**
         * @param depth Distance to the front card, 0 is the front card. Fractions occur while dragging.
         * @param intervalPx Spacing between the cards in pixels.
         */
        fun forDepth(
            depth: Float,
            config: CardStackConfig,
            intervalPx: Float,
            width: Int,
            height: Int,
        ): CardTransform {
            val d = max(depth, 0f)
            if (d == 0f) return Identity
            return when (config.stackStyle) {
                CardStackStyle.Carousel -> carousel(d, config, intervalPx)
                CardStackStyle.Stack -> stack(d, config, intervalPx, width, height)
            }
        }

        private fun stack(
            d: Float,
            config: CardStackConfig,
            interval: Float,
            width: Int,
            height: Int,
        ): CardTransform {
            if (config.stackLayout == StackLayout.Linear) {
                return linear(d, config.stackFrom, interval, width, height)
            }
            val scale = config.scaleInterval.pow(d)
            val shift = interval * d
            val (sx, sy) =
                when (config.stackFrom) {
                    StackFrom.None -> 0f to 0f
                    StackFrom.Top -> 0f to -shift
                    StackFrom.TopAndLeft -> -shift to -shift
                    StackFrom.TopAndRight -> shift to -shift
                    StackFrom.Bottom -> 0f to shift
                    StackFrom.BottomAndLeft -> -shift to shift
                    StackFrom.BottomAndRight -> shift to shift
                    StackFrom.Left -> -shift to 0f
                    StackFrom.Right -> shift to 0f
                }
            return CardTransform(scale, sx, sy)
        }

        private fun linear(
            d: Float,
            from: StackFrom,
            interval: Float,
            width: Int,
            height: Int,
        ): CardTransform {
            val horizontal = from == StackFrom.Left || from == StackFrom.Right
            val sign = if (from == StackFrom.Top || from == StackFrom.Left) -1f else 1f
            return if (horizontal) {
                CardTransform(1f, sign * d * (width + interval), 0f)
            } else {
                CardTransform(1f, 0f, sign * d * (height + interval))
            }
        }

        private fun carousel(
            d: Float,
            config: CardStackConfig,
            interval: Float,
        ): CardTransform {
            val setting = config.carouselSetting
            val scale = max(setting.minScale, 1f - setting.scaleMultiplier * d)
            val tilt = setting.tiltAngle * min(d, 1f)
            return when (setting.orientation) {
                CarouselOrientation.Vertical -> CardTransform(scale, 0f, interval * d, rotationX = -tilt)
                CarouselOrientation.Horizontal -> CardTransform(scale, interval * d, 0f, rotationY = tilt)
            }
        }
    }
}
