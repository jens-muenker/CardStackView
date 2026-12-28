package de.jensmuenker.cardstackview

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import de.jensmuenker.cardstackview.internal.SwipeMath
import kotlinx.coroutines.CancellationException

/** State of a [CardStack]: front card, drag position and programmatic control. */
@Stable
public class CardStackState(
    initialIndex: Int = 0,
) {
    public enum class Status {
        Idle,
        Dragging,
        Swiping,
        Rewinding,
        ;

        public val isBusy: Boolean get() = this != Idle
    }

    /** Index of the front card. If it equals the number of cards, the stack is empty. */
    public var currentIndex: Int by mutableIntStateOf(initialIndex.coerceAtLeast(0))
        private set

    public var status: Status by mutableStateOf(Status.Idle)
        private set

    /** Current offset of the front card in pixels. */
    public var offset: Offset by mutableStateOf(Offset.Zero)
        internal set

    internal var size: IntSize by mutableStateOf(IntSize.Zero)
    internal var itemCount: Int = 0
    internal var config: CardStackConfig = CardStackConfig()
    internal var listener: CardStackListener = CardStackListener.None
        private set

    /** The [CardStack] that attached [listener], so that a leaving stack cannot detach its successor's listener. */
    private var listenerOwner: Any? = null

    /** Direction of the current offset. */
    public val dragDirection: Direction get() = SwipeMath.direction(offset.x, offset.y)

    /** Progress of the gesture between 0 and 1. */
    public val swipeRatio: Float get() = SwipeMath.ratio(offset, size)

    /**
     * Makes [listener] the receiver of all events until [owner] detaches it or another stack attaches its own.
     *
     * @param owner Identity of the attaching stack.
     * @param listener Receiver of the events.
     */
    internal fun attachListener(
        owner: Any,
        listener: CardStackListener,
    ) {
        listenerOwner = owner
        this.listener = listener
    }

    /**
     * Drops the listener, unless another stack has attached its own in the meantime.
     *
     * @param owner Identity passed to [attachListener].
     */
    internal fun detachListener(owner: Any) {
        if (listenerOwner !== owner) return
        listenerOwner = null
        listener = CardStackListener.None
    }

    /** Jumps to card [index] without animation. Ignored while an animation or gesture is running. */
    public fun jumpTo(index: Int) {
        if (status.isBusy) return
        val target = index.coerceIn(0, maxOf(itemCount, 0))
        if (target == currentIndex) return
        val old = currentIndex
        currentIndex = target
        offset = Offset.Zero
        listener.onCardDisappeared(old)
        if (target < itemCount) listener.onCardAppeared(target)
    }

    /**
     * Swipes the front card away in [direction].
     *
     * @return false if the card cannot be swiped (busy, empty or forbidden by [SwipeableMethod])
     */
    public suspend fun swipe(
        direction: Direction = config.swipeDirection,
        durationMillis: Int = config.swipeDurationMillis,
    ): Boolean {
        if (status.isBusy || currentIndex >= itemCount || !config.swipeableMethod.canSwipeAutomatically()) {
            return false
        }
        performSwipe(direction, durationMillis)
        return true
    }

    /** Brings back the most recently swiped card. */
    public suspend fun rewind(): Boolean {
        if (status.isBusy || currentIndex <= 0) return false
        status = Status.Rewinding
        try {
            val previous = currentIndex - 1
            currentIndex = previous
            offset = SwipeMath.targetOffset(config.rewindDirection, size)
            animateOffset(Offset.Zero, config.rewindDurationMillis, config.rewindEasing)
            listener.onCardRewound()
            listener.onCardAppeared(previous)
        } finally {
            status = Status.Idle
        }
        return true
    }

    internal fun startDrag(): Boolean {
        if (status.isBusy || currentIndex >= itemCount || !config.swipeableMethod.canSwipeManually()) return false
        status = Status.Dragging
        return true
    }

    internal fun dragBy(delta: Offset) {
        if (status != Status.Dragging) return
        offset = SwipeMath.clamp(offset + delta, config.directions)
        listener.onCardDragging(dragDirection, swipeRatio)
    }

    internal suspend fun endDrag() {
        if (status != Status.Dragging) return
        val direction = dragDirection
        if (SwipeMath.isSwipeCompleted(swipeRatio, config.swipeThreshold) && direction in config.directions) {
            performSwipe(direction, config.swipeDurationMillis)
        } else {
            status = Status.Swiping
            try {
                animateOffset(Offset.Zero, config.rewindDurationMillis, config.rewindEasing)
                listener.onCardCanceled()
            } finally {
                status = Status.Idle
            }
        }
    }

    private suspend fun performSwipe(
        direction: Direction,
        durationMillis: Int,
    ) {
        status = Status.Swiping
        try {
            animateOffset(SwipeMath.targetOffset(direction, size), durationMillis, config.swipeEasing)
            val swiped = currentIndex
            currentIndex = swiped + 1
            offset = Offset.Zero
            listener.onCardSwiped(direction)
            listener.onCardDisappeared(swiped)
            if (currentIndex < itemCount) listener.onCardAppeared(currentIndex)
        } finally {
            status = Status.Idle
        }
    }

    private suspend fun animateOffset(
        target: Offset,
        durationMillis: Int,
        easing: Easing,
    ) {
        try {
            animate(Offset.VectorConverter, offset, target, animationSpec = tween(durationMillis, easing = easing)) { value, _ ->
                offset = value
            }
        } catch (e: CancellationException) {
            throw e
        }
    }

    public companion object {
        public val Saver: Saver<CardStackState, Any> =
            listSaver(save = { listOf(it.currentIndex) }, restore = { CardStackState(it[0]) })
    }
}
