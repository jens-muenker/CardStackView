package de.jensmuenker.cardstackview.internal

import androidx.compose.ui.unit.dp
import de.jensmuenker.cardstackview.CardStackConfig
import de.jensmuenker.cardstackview.CardStackStyle
import de.jensmuenker.cardstackview.CarouselOrientation
import de.jensmuenker.cardstackview.CarouselSetting
import de.jensmuenker.cardstackview.StackFrom
import de.jensmuenker.cardstackview.StackLayout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class CardTransformTest {
    private fun transform(
        depth: Float,
        config: CardStackConfig,
    ) = CardTransform.forDepth(depth, config, intervalPx = 10f, width = 400, height = 800)

    @Test
    fun topCard_isIdentity() {
        assertEquals(CardTransform(), transform(0f, CardStackConfig()))
        assertEquals(CardTransform(), transform(-1f, CardStackConfig()))
    }

    /** A card keeps one instance for its whole life, so no value of an earlier frame may survive. */
    @Test
    fun reusedInstance_isOverwrittenCompletely() {
        val reused = CardTransform(scale = 9f, translationX = 9f, translationY = 9f, rotationX = 9f, rotationY = 9f)

        val result = CardTransform.forDepth(1f, CardStackConfig(scaleInterval = 0.9f), 10f, 400, 800, into = reused)

        assertSame(reused, result)
        assertEquals(CardTransform(scale = 0.9f), result)
    }

    @Test
    fun overlay_scalesDownPerStep() {
        val t = transform(2f, CardStackConfig(scaleInterval = 0.9f))
        assertEquals(0.81f, t.scale, 0.0001f)
        assertEquals(0f, t.translationX, 0f)
        assertEquals(0f, t.translationY, 0f)
    }

    @Test
    fun overlay_shiftsTowardsStackFrom() {
        val cases =
            mapOf(
                StackFrom.Top to (0f to -20f),
                StackFrom.TopAndLeft to (-20f to -20f),
                StackFrom.TopAndRight to (20f to -20f),
                StackFrom.Bottom to (0f to 20f),
                StackFrom.BottomAndLeft to (-20f to 20f),
                StackFrom.BottomAndRight to (20f to 20f),
                StackFrom.Left to (-20f to 0f),
                StackFrom.Right to (20f to 0f),
                StackFrom.None to (0f to 0f),
            )
        cases.forEach { (from, expected) ->
            val t = transform(2f, CardStackConfig(stackFrom = from))
            assertEquals("$from x", expected.first, t.translationX, 0f)
            assertEquals("$from y", expected.second, t.translationY, 0f)
        }
    }

    @Test
    fun linear_placesCardsInSequenceAlongVerticalAxis() {
        val config = CardStackConfig(stackLayout = StackLayout.Linear, stackFrom = StackFrom.Bottom)
        val t = transform(2f, config)
        assertEquals(1f, t.scale, 0f)
        assertEquals(2f * (800 + 10f), t.translationY, 0f)
        assertEquals(0f, t.translationX, 0f)
    }

    @Test
    fun linear_topGoesUpwards() {
        val t = transform(1f, CardStackConfig(stackLayout = StackLayout.Linear, stackFrom = StackFrom.Top))
        assertEquals(-(800 + 10f), t.translationY, 0f)
    }

    @Test
    fun linear_horizontalForLeftAndRight() {
        val left = transform(1f, CardStackConfig(stackLayout = StackLayout.Linear, stackFrom = StackFrom.Left))
        val right = transform(1f, CardStackConfig(stackLayout = StackLayout.Linear, stackFrom = StackFrom.Right))
        assertEquals(-(400 + 10f), left.translationX, 0f)
        assertEquals(400 + 10f, right.translationX, 0f)
    }

    @Test
    fun carousel_vertical_tiltsAroundX() {
        val config =
            CardStackConfig(
                stackStyle = CardStackStyle.Carousel,
                carouselSetting = CarouselSetting(CarouselOrientation.Vertical, 0.2f, 0.5f, 10f),
            )
        val t = transform(1f, config)
        assertEquals(0.8f, t.scale, 0.0001f)
        assertEquals(-10f, t.rotationX, 0f)
        assertEquals(10f, t.translationY, 0f)
    }

    @Test
    fun carousel_horizontal_tiltsAroundY() {
        val config =
            CardStackConfig(
                stackStyle = CardStackStyle.Carousel,
                carouselSetting = CarouselSetting(CarouselOrientation.Horizontal),
            )
        val t = transform(1f, config)
        assertEquals(10f, t.translationX, 0f)
        assertEquals(8f, t.rotationY, 0f)
    }

    @Test
    fun carousel_scaleNeverFallsBelowMinimum() {
        val config =
            CardStackConfig(
                stackStyle = CardStackStyle.Carousel,
                carouselSetting = CarouselSetting(scaleMultiplier = 0.5f, minScale = 0.6f),
            )
        assertEquals(0.6f, transform(5f, config).scale, 0f)
        assertTrue(transform(5f, config).rotationX == -8f)
    }

    @Test
    fun intervalDpIsAppliedByCaller() {
        assertEquals(8.dp, CardStackConfig().translationInterval)
    }
}
