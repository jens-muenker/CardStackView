package de.jensmuenker.cardstackview

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class ConfigTest {
    @Test
    fun directionGroups() {
        assertEquals(listOf(Direction.Left, Direction.Right), Direction.Horizontal)
        assertEquals(listOf(Direction.Top, Direction.Bottom), Direction.Vertical)
        assertEquals(4, Direction.Freedom.size)
    }

    @Test
    fun swipeableMethod_flags() {
        assertTrue(SwipeableMethod.AutomaticAndManual.canSwipe())
        assertTrue(SwipeableMethod.AutomaticAndManual.canSwipeAutomatically())
        assertTrue(SwipeableMethod.AutomaticAndManual.canSwipeManually())
        assertTrue(SwipeableMethod.Automatic.canSwipeAutomatically())
        assertFalse(SwipeableMethod.Automatic.canSwipeManually())
        assertTrue(SwipeableMethod.Manual.canSwipeManually())
        assertFalse(SwipeableMethod.Manual.canSwipeAutomatically())
    }

    @Test
    fun defaults_matchVersion3() {
        val c = CardStackConfig()
        assertEquals(3, c.visibleCount)
        assertEquals(0.3f, c.swipeThreshold, 0f)
        assertEquals(20f, c.maxDegree, 0f)
        assertEquals(Direction.Horizontal, c.directions)
        assertEquals(Direction.Right, c.swipeDirection)
        assertEquals(Direction.Bottom, c.rewindDirection)
        assertEquals(StackLayout.Overlay, c.stackLayout)
        assertEquals(CardStackStyle.Stack, c.stackStyle)
    }

    @Test(expected = IllegalArgumentException::class)
    fun config_rejectsZeroVisibleCount() {
        CardStackConfig(visibleCount = 0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun config_rejectsBadScaleInterval() {
        CardStackConfig(scaleInterval = 1.5f)
    }

    @Test(expected = IllegalArgumentException::class)
    fun config_rejectsBadThreshold() {
        CardStackConfig(swipeThreshold = -0.1f)
    }

    @Test(expected = IllegalArgumentException::class)
    fun config_rejectsBadMaxDegree() {
        CardStackConfig(maxDegree = 400f)
    }

    @Test(expected = IllegalArgumentException::class)
    fun config_rejectsNegativeDuration() {
        CardStackConfig(swipeDurationMillis = -1)
    }

    @Test(expected = IllegalArgumentException::class)
    fun config_rejectsNegativeRewindDuration() {
        CardStackConfig(rewindDurationMillis = -1)
    }

    @Test(expected = IllegalArgumentException::class)
    fun carousel_rejectsNegativeScaleMultiplier() {
        CarouselSetting(scaleMultiplier = -1f)
    }

    @Test(expected = IllegalArgumentException::class)
    fun carousel_rejectsBadMinScale() {
        CarouselSetting(minScale = 2f)
    }

    @Test(expected = IllegalArgumentException::class)
    fun carousel_rejectsBadTilt() {
        CarouselSetting(tiltAngle = 91f)
    }

    @Test
    fun listenerNone_ignoresAllEvents() {
        val l = CardStackListener.None
        l.onCardDragging(Direction.Left, 0.5f)
        l.onCardSwiped(Direction.Left)
        l.onCardRewound()
        l.onCardCanceled()
        l.onCardAppeared(0)
        l.onCardDisappeared(0)
        assertSame(l, CardStackListener.None)
    }
}
