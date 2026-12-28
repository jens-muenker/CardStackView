package de.jensmuenker.cardstackview.internal

import de.jensmuenker.cardstackview.CardStackConfig
import de.jensmuenker.cardstackview.CardStackStyle
import de.jensmuenker.cardstackview.CarouselOrientation
import de.jensmuenker.cardstackview.StackFrom
import de.jensmuenker.cardstackview.StackLayout
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * Presentation of a waiting card, depending on its depth in the stack.
 *
 * Mutable on purpose: every card reuses one instance, so that dragging does not allocate per card and frame.
 *
 * @property scale Uniform scale factor.
 * @property translationX Horizontal shift in pixels.
 * @property translationY Vertical shift in pixels.
 * @property rotationX Tilt around the horizontal axis in degrees.
 * @property rotationY Tilt around the vertical axis in degrees.
 */
internal data class CardTransform(
    var scale: Float = 1f,
    var translationX: Float = 0f,
    var translationY: Float = 0f,
    var rotationX: Float = 0f,
    var rotationY: Float = 0f,
) {
    /**
     * Overwrites all values. Omitted ones fall back to their neutral value, so that nothing from the previous frame
     * survives in a reused instance.
     *
     * @param scale See [CardTransform.scale].
     * @param translationX See [CardTransform.translationX].
     * @param translationY See [CardTransform.translationY].
     * @param rotationX See [CardTransform.rotationX].
     * @param rotationY See [CardTransform.rotationY].
     * @return this instance.
     */
    private fun set(
        scale: Float = 1f,
        translationX: Float = 0f,
        translationY: Float = 0f,
        rotationX: Float = 0f,
        rotationY: Float = 0f,
    ): CardTransform {
        this.scale = scale
        this.translationX = translationX
        this.translationY = translationY
        this.rotationX = rotationX
        this.rotationY = rotationY
        return this
    }

    companion object {
        /**
         * @param depth Distance to the front card, 0 is the front card. Fractions occur while dragging.
         * @param config Layout and style of the stack.
         * @param intervalPx Spacing between the cards in pixels.
         * @param width Width of the stack in pixels.
         * @param height Height of the stack in pixels.
         * @param into Instance to overwrite, pass a remembered one in per-frame code.
         * @return [into] with the presentation for [depth].
         */
        fun forDepth(
            depth: Float,
            config: CardStackConfig,
            intervalPx: Float,
            width: Int,
            height: Int,
            into: CardTransform = CardTransform(),
        ): CardTransform {
            val d = max(depth, 0f)
            if (d == 0f) return into.set()
            return when (config.stackStyle) {
                CardStackStyle.Carousel -> carousel(d, config, intervalPx, into)
                CardStackStyle.Stack -> stack(d, config, intervalPx, width, height, into)
            }
        }

        private fun stack(
            d: Float,
            config: CardStackConfig,
            interval: Float,
            width: Int,
            height: Int,
            into: CardTransform,
        ): CardTransform {
            if (config.stackLayout == StackLayout.Linear) {
                return linear(d, config.stackFrom, interval, width, height, into)
            }
            val shift = interval * d
            return into.set(
                scale = config.scaleInterval.pow(d),
                translationX = shift * horizontalSign(config.stackFrom),
                translationY = shift * verticalSign(config.stackFrom),
            )
        }

        /**
         * @param from Side the waiting cards peek out from.
         * @return horizontal direction of the shift: -1, 0 or 1.
         */
        private fun horizontalSign(from: StackFrom): Float =
            when (from) {
                StackFrom.Left, StackFrom.TopAndLeft, StackFrom.BottomAndLeft -> -1f
                StackFrom.Right, StackFrom.TopAndRight, StackFrom.BottomAndRight -> 1f
                StackFrom.None, StackFrom.Top, StackFrom.Bottom -> 0f
            }

        /**
         * @param from Side the waiting cards peek out from.
         * @return vertical direction of the shift: -1, 0 or 1.
         */
        private fun verticalSign(from: StackFrom): Float =
            when (from) {
                StackFrom.Top, StackFrom.TopAndLeft, StackFrom.TopAndRight -> -1f
                StackFrom.Bottom, StackFrom.BottomAndLeft, StackFrom.BottomAndRight -> 1f
                StackFrom.None, StackFrom.Left, StackFrom.Right -> 0f
            }

        private fun linear(
            d: Float,
            from: StackFrom,
            interval: Float,
            width: Int,
            height: Int,
            into: CardTransform,
        ): CardTransform {
            val horizontal = from == StackFrom.Left || from == StackFrom.Right
            val sign = if (from == StackFrom.Top || from == StackFrom.Left) -1f else 1f
            return if (horizontal) {
                into.set(translationX = sign * d * (width + interval))
            } else {
                into.set(translationY = sign * d * (height + interval))
            }
        }

        private fun carousel(
            d: Float,
            config: CardStackConfig,
            interval: Float,
            into: CardTransform,
        ): CardTransform {
            val setting = config.carouselSetting
            val scale = max(setting.minScale, 1f - setting.scaleMultiplier * d)
            val tilt = setting.tiltAngle * min(d, 1f)
            return when (setting.orientation) {
                CarouselOrientation.Vertical -> into.set(scale, translationY = interval * d, rotationX = -tilt)
                CarouselOrientation.Horizontal -> into.set(scale, translationX = interval * d, rotationY = tilt)
            }
        }
    }
}
