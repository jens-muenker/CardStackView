package de.jensmuenker.cardstackview.internal

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import de.jensmuenker.cardstackview.Direction
import kotlin.math.abs
import kotlin.math.min

/** Pure gesture math, testable without the Compose runtime. */
internal object SwipeMath {
    fun direction(
        dx: Float,
        dy: Float,
    ): Direction =
        if (abs(dy) < abs(dx)) {
            if (dx < 0) Direction.Left else Direction.Right
        } else {
            if (dy < 0) Direction.Top else Direction.Bottom
        }

    /** Ratio of the offset to half the card size along the dominant axis, at most 1. */
    fun ratio(
        offset: Offset,
        size: IntSize,
    ): Float {
        val absDx = abs(offset.x)
        val absDy = abs(offset.y)
        val half = if (absDx < absDy) size.height / 2f else size.width / 2f
        if (half == 0f) return 0f
        val extent = if (absDx < absDy) absDy else absDx
        return min(extent / half, 1f)
    }

    fun isSwipeCompleted(
        ratio: Float,
        threshold: Float,
    ): Boolean = ratio > threshold

    fun rotation(
        dx: Float,
        width: Int,
        maxDegree: Float,
    ): Float {
        if (width <= 0) return 0f
        return (dx / width).coerceIn(-1f, 1f) * maxDegree
    }

    /** Target position outside the visible area for a direction. */
    fun targetOffset(
        direction: Direction,
        size: IntSize,
    ): Offset {
        val x = size.width * OFF_SCREEN_FACTOR
        val y = size.height * OFF_SCREEN_FACTOR
        return when (direction) {
            Direction.Left -> Offset(-x, 0f)
            Direction.Right -> Offset(x, 0f)
            Direction.Top -> Offset(0f, -y)
            Direction.Bottom -> Offset(0f, y)
        }
    }

    /** Limits the offset to the allowed directions. */
    fun clamp(
        offset: Offset,
        directions: List<Direction>,
    ): Offset {
        var x = offset.x
        var y = offset.y
        if (Direction.Left !in directions) x = maxOf(x, 0f)
        if (Direction.Right !in directions) x = minOf(x, 0f)
        if (Direction.Top !in directions) y = maxOf(y, 0f)
        if (Direction.Bottom !in directions) y = minOf(y, 0f)
        return Offset(x, y)
    }

    private const val OFF_SCREEN_FACTOR = 2f
}
