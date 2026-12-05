package de.jensmuenker.cardstackview.internal

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import de.jensmuenker.cardstackview.Direction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SwipeMathTest {
    private val size = IntSize(400, 800)

    @Test
    fun direction_prefersDominantAxis() {
        assertEquals(Direction.Left, SwipeMath.direction(-10f, 3f))
        assertEquals(Direction.Right, SwipeMath.direction(10f, -3f))
        assertEquals(Direction.Top, SwipeMath.direction(3f, -10f))
        assertEquals(Direction.Bottom, SwipeMath.direction(3f, 10f))
    }

    @Test
    fun direction_tieGoesVertical() {
        assertEquals(Direction.Bottom, SwipeMath.direction(5f, 5f))
        assertEquals(Direction.Top, SwipeMath.direction(5f, -5f))
    }

    @Test
    fun ratio_usesHalfWidthForHorizontal() {
        assertEquals(0.5f, SwipeMath.ratio(Offset(100f, 0f), size), 0.0001f)
    }

    @Test
    fun ratio_usesHalfHeightForVertical() {
        assertEquals(0.25f, SwipeMath.ratio(Offset(0f, 100f), size), 0.0001f)
    }

    @Test
    fun ratio_isCappedAtOne() {
        assertEquals(1f, SwipeMath.ratio(Offset(5000f, 0f), size), 0f)
    }

    @Test
    fun ratio_isZeroWithoutSize() {
        assertEquals(0f, SwipeMath.ratio(Offset(10f, 0f), IntSize.Zero), 0f)
        assertEquals(0f, SwipeMath.ratio(Offset(0f, 10f), IntSize.Zero), 0f)
    }

    @Test
    fun isSwipeCompleted_requiresMoreThanThreshold() {
        assertTrue(SwipeMath.isSwipeCompleted(0.31f, 0.3f))
        assertFalse(SwipeMath.isSwipeCompleted(0.3f, 0.3f))
    }

    @Test
    fun rotation_followsHorizontalOffsetAndIsLimited() {
        assertEquals(10f, SwipeMath.rotation(200f, 400, 20f), 0.0001f)
        assertEquals(-20f, SwipeMath.rotation(-4000f, 400, 20f), 0.0001f)
        assertEquals(0f, SwipeMath.rotation(100f, 0, 20f), 0f)
    }

    @Test
    fun targetOffset_leavesScreenInEveryDirection() {
        assertEquals(Offset(-800f, 0f), SwipeMath.targetOffset(Direction.Left, size))
        assertEquals(Offset(800f, 0f), SwipeMath.targetOffset(Direction.Right, size))
        assertEquals(Offset(0f, -1600f), SwipeMath.targetOffset(Direction.Top, size))
        assertEquals(Offset(0f, 1600f), SwipeMath.targetOffset(Direction.Bottom, size))
    }

    @Test
    fun clamp_allDirectionsKeepsOffset() {
        assertEquals(Offset(-5f, 7f), SwipeMath.clamp(Offset(-5f, 7f), Direction.Freedom))
    }

    @Test
    fun clamp_horizontalRemovesVerticalMovement() {
        assertEquals(Offset(-5f, 0f), SwipeMath.clamp(Offset(-5f, 7f), Direction.Horizontal))
        assertEquals(Offset(-5f, 0f), SwipeMath.clamp(Offset(-5f, -7f), Direction.Horizontal))
    }

    @Test
    fun clamp_singleDirectionBlocksOppositeSide() {
        assertEquals(Offset(0f, 0f), SwipeMath.clamp(Offset(-5f, 0f), listOf(Direction.Right)))
        assertEquals(Offset(5f, 0f), SwipeMath.clamp(Offset(5f, 0f), listOf(Direction.Right)))
        assertEquals(Offset(0f, 0f), SwipeMath.clamp(Offset(0f, 5f), listOf(Direction.Top)))
        assertEquals(Offset(0f, -5f), SwipeMath.clamp(Offset(0f, -5f), listOf(Direction.Top)))
    }
}
