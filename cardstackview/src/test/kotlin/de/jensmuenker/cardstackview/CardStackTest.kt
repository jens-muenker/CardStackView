package de.jensmuenker.cardstackview

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertTopPositionInRootIsEqualTo
import androidx.compose.ui.test.center
import androidx.compose.ui.test.down
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.moveBy
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.up
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CardStackTest {
    @get:Rule
    val rule = createComposeRule()

    private val events = mutableListOf<String>()
    private val recorder =
        object : CardStackListener {
            override fun onCardDragging(
                direction: Direction,
                ratio: Float,
            ) {
                events += "drag:$direction"
            }

            override fun onCardSwiped(direction: Direction) {
                events += "swiped:$direction"
            }

            override fun onCardRewound() {
                events += "rewound"
            }

            override fun onCardCanceled() {
                events += "canceled"
            }

            override fun onCardAppeared(position: Int) {
                events += "appeared:$position"
            }

            override fun onCardDisappeared(position: Int) {
                events += "disappeared:$position"
            }
        }

    private lateinit var state: CardStackState
    private lateinit var scope: CoroutineScope

    private fun setStack(
        items: List<Int> = listOf(0, 1, 2, 3, 4),
        config: CardStackConfig = CardStackConfig(),
        initialIndex: Int = 0,
        overlay: (@Composable androidx.compose.foundation.layout.BoxScope.(Direction?, Float) -> Unit)? = null,
    ) {
        rule.setContent {
            state = rememberCardStackState(initialIndex)
            scope = rememberCoroutineScope()
            Box(Modifier.size(300.dp, 500.dp)) {
                CardStack(
                    items = items,
                    state = state,
                    config = config,
                    listener = recorder,
                    key = { _, item -> item },
                    overlay = overlay,
                    modifier = Modifier.fillMaxSize(),
                ) { item, _ ->
                    Box(Modifier.fillMaxSize().testTag("card-$item"))
                }
            }
        }
        rule.waitForIdle()
    }

    private fun swipeProgrammatically(direction: Direction = Direction.Right): Boolean {
        var result = false
        scope.launch { result = state.swipe(direction) }
        rule.waitForIdle()
        return result
    }

    private fun dragTop(
        dx: Float,
        dy: Float,
        tag: String = "card-0",
    ) {
        rule.onNodeWithTag(tag).performTouchInput {
            down(center)
            moveBy(Offset(dx / 2, dy / 2))
            moveBy(Offset(dx / 2, dy / 2))
            up()
        }
        rule.waitForIdle()
    }

    @Test
    fun rendersOnlyVisibleCount() {
        setStack(config = CardStackConfig(visibleCount = 2))
        rule.onNodeWithTag("card-0").assertExists()
        rule.onNodeWithTag("card-1").assertExists()
        rule.onNodeWithTag("card-2").assertDoesNotExist()
        assertEquals(listOf("appeared:0"), events)
    }

    @Test
    fun startsAtInitialIndex() {
        setStack(initialIndex = 3)
        rule.onNodeWithTag("card-3").assertExists()
        rule.onNodeWithTag("card-2").assertDoesNotExist()
        assertEquals(3, state.currentIndex)
    }

    @Test
    fun emptyList_rendersNothingAndFiresNoEvents() {
        setStack(items = emptyList())
        assertTrue(events.isEmpty())
        assertFalse(swipeProgrammatically())
    }

    @Test
    fun swipe_advancesAndReportsEvents() {
        setStack()
        assertTrue(swipeProgrammatically(Direction.Left))
        assertEquals(1, state.currentIndex)
        assertEquals(CardStackState.Status.Idle, state.status)
        assertEquals(Offset.Zero, state.offset)
        assertEquals(listOf("appeared:0", "swiped:Left", "disappeared:0", "appeared:1"), events)
        rule.onNodeWithTag("card-0").assertDoesNotExist()
    }

    @Test
    fun swipe_pastLastCard_endsEmptyWithoutAppearEvent() {
        setStack(items = listOf(0))
        assertTrue(swipeProgrammatically())
        assertEquals(1, state.currentIndex)
        assertFalse(events.contains("appeared:1"))
        assertFalse(swipeProgrammatically())
    }

    @Test
    fun swipe_isRejectedWhenOnlyManual() {
        setStack(config = CardStackConfig(swipeableMethod = SwipeableMethod.Manual))
        assertFalse(swipeProgrammatically())
        assertEquals(0, state.currentIndex)
    }

    @Test
    fun rewind_bringsLastCardBack() {
        setStack()
        swipeProgrammatically()
        events.clear()
        var result = false
        scope.launch { result = state.rewind() }
        rule.waitForIdle()
        assertTrue(result)
        assertEquals(0, state.currentIndex)
        assertEquals(listOf("rewound", "appeared:0"), events)
        rule.onNodeWithTag("card-0").assertExists()
    }

    @Test
    fun rewind_isRejectedAtStart() {
        setStack()
        var result = true
        scope.launch { result = state.rewind() }
        rule.waitForIdle()
        assertFalse(result)
    }

    @Test
    fun dragPastThreshold_swipesCard() {
        setStack()
        dragTop(dx = 250f, dy = 0f)
        assertEquals(1, state.currentIndex)
        assertTrue(events.contains("swiped:Right"))
        assertTrue(events.any { it.startsWith("drag:") })
    }

    @Test
    fun dragLeft_swipesLeft() {
        setStack()
        dragTop(dx = -250f, dy = 0f)
        assertTrue(events.contains("swiped:Left"))
    }

    @Test
    fun shortDrag_cancelsAndSnapsBack() {
        setStack()
        dragTop(dx = 20f, dy = 0f)
        assertEquals(0, state.currentIndex)
        assertEquals(Offset.Zero, state.offset)
        assertTrue(events.contains("canceled"))
    }

    @Test
    fun verticalDrag_isIgnoredForHorizontalDirections() {
        setStack()
        dragTop(dx = 0f, dy = -400f)
        assertEquals(0, state.currentIndex)
    }

    @Test
    fun verticalDrag_swipesWhenAllowed() {
        setStack(config = CardStackConfig(directions = Direction.Vertical))
        dragTop(dx = 0f, dy = -400f)
        assertTrue(events.contains("swiped:Top"))
    }

    @Test
    fun drag_isIgnoredWhenOnlyAutomatic() {
        setStack(config = CardStackConfig(swipeableMethod = SwipeableMethod.Automatic))
        dragTop(dx = 250f, dy = 0f)
        assertEquals(0, state.currentIndex)
    }

    @Test
    fun overlay_isShownForTopCardWhileDragging() {
        var lastDirection: Direction? = null
        var lastRatio = 0f
        setStack(overlay = { direction, ratio ->
            lastDirection = direction
            lastRatio = ratio
        })
        rule.onNodeWithTag("card-0").performTouchInput {
            down(center)
            moveBy(Offset(60f, 0f))
            moveBy(Offset(60f, 0f))
        }
        rule.waitForIdle()
        assertEquals(Direction.Right, lastDirection)
        assertTrue(lastRatio > 0f)
        rule.onNodeWithTag("card-0").performTouchInput { up() }
    }

    /** The layer of a card reuses its transform, so its position has to follow every change of depth. */
    @Test
    fun waitingCards_moveUpAfterASwipe() {
        setStack(config = CardStackConfig(stackLayout = StackLayout.Linear, stackFrom = StackFrom.Bottom))
        // The screen limits the card height, so the expected step follows the measured card plus the 8 dp interval.
        val step = rule.onNodeWithTag("card-0").getBoundsInRoot().height + 8.dp
        rule.onNodeWithTag("card-1").assertTopPositionInRootIsEqualTo(step)
        rule.onNodeWithTag("card-2").assertTopPositionInRootIsEqualTo(step * 2)

        swipeProgrammatically()

        rule.onNodeWithTag("card-1").assertTopPositionInRootIsEqualTo(0.dp)
        rule.onNodeWithTag("card-2").assertTopPositionInRootIsEqualTo(step)
    }

    /** Guards the recompose scope of the overlay: without it every drag step recomposes all cards. */
    @Test
    fun dragging_withOverlay_doesNotRecomposeTheStack() {
        var keyCalls = 0
        val hoisted = CardStackState()
        rule.setContent {
            CardStack(
                items = listOf(0, 1, 2),
                state = hoisted,
                modifier = Modifier.size(300.dp),
                key = { _, item ->
                    keyCalls++
                    item
                },
                overlay = { _, _ -> },
            ) { _, _ -> }
        }
        rule.waitForIdle()
        // One composition for three cards: the first layout must not compose the stack a second time either.
        assertEquals(3, keyCalls)
        rule.runOnIdle { hoisted.startDrag() }

        repeat(5) {
            rule.runOnIdle { hoisted.dragBy(Offset(5f, 0f)) }
            rule.waitForIdle()
        }

        assertEquals(3, keyCalls)
    }

    @Test
    fun listener_isDetachedWhenTheStackLeaves() {
        val hoisted = CardStackState()
        var shown by mutableStateOf(true)
        rule.setContent {
            if (shown) CardStack(items = listOf(0), state = hoisted, listener = recorder) { _, _ -> }
        }
        rule.waitForIdle()
        assertSame(recorder, hoisted.listener)

        shown = false
        rule.waitForIdle()

        assertSame(CardStackListener.None, hoisted.listener)
    }

    /** During screen transitions the successor is composed before the predecessor leaves. */
    @Test
    fun listener_ofASuccessorSurvivesTheLeavingStack() {
        val hoisted = CardStackState()
        val successor = object : CardStackListener {}
        var showFirst by mutableStateOf(true)
        var showSecond by mutableStateOf(false)
        rule.setContent {
            if (showFirst) CardStack(items = listOf(0), state = hoisted, listener = recorder) { _, _ -> }
            if (showSecond) CardStack(items = listOf(0), state = hoisted, listener = successor) { _, _ -> }
        }
        rule.waitForIdle()
        showSecond = true
        rule.waitForIdle()

        showFirst = false
        rule.waitForIdle()

        assertSame(successor, hoisted.listener)
    }

    @Test
    fun jumpTo_movesWithoutAnimation() {
        setStack()
        rule.runOnIdle { state.jumpTo(3) }
        rule.waitForIdle()
        assertEquals(3, state.currentIndex)
        rule.onNodeWithTag("card-3").assertExists()
        assertTrue(events.containsAll(listOf("disappeared:0", "appeared:3")))
    }

    @Test
    fun jumpTo_clampsAndIgnoresSameIndex() {
        setStack()
        rule.runOnIdle {
            state.jumpTo(0)
            state.jumpTo(99)
        }
        assertEquals(5, state.currentIndex)
        assertFalse(events.contains("appeared:5"))
    }

    @Test
    fun linearAndCarouselLayoutsRender() {
        setStack(config = CardStackConfig(stackLayout = StackLayout.Linear, stackFrom = StackFrom.Bottom))
        rule.onNodeWithTag("card-1").assertExists()
    }

    @Test
    fun carouselRenders() {
        setStack(config = CardStackConfig(stackStyle = CardStackStyle.Carousel))
        rule.onNodeWithTag("card-2").assertExists()
    }

    @Test
    fun saver_roundTripsIndex() {
        val saved =
            with(CardStackState.Saver) {
                SaverScope { true }.save(CardStackState(4))
            }
        assertNotNull(saved)
        assertEquals(4, CardStackState.Saver.restore(saved!!)!!.currentIndex)
    }

    @Test
    fun negativeInitialIndex_isClampedToZero() {
        assertEquals(0, CardStackState(-5).currentIndex)
    }

    @Test
    fun dragProperties_reflectOffset() {
        val s = CardStackState()
        assertEquals(Direction.Bottom, s.dragDirection)
        assertEquals(0f, s.swipeRatio, 0f)
        assertTrue(CardStackState.Status.Swiping.isBusy)
        assertFalse(CardStackState.Status.Idle.isBusy)
    }
}
