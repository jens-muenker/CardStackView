package de.jensmuenker.cardstackview

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import de.jensmuenker.cardstackview.internal.CardTransform
import de.jensmuenker.cardstackview.internal.SwipeMath
import kotlinx.coroutines.launch

/** Remembers a [CardStackState] across configuration changes. */
@Composable
public fun rememberCardStackState(initialIndex: Int = 0): CardStackState =
    rememberSaveable(saver = CardStackState.Saver) { CardStackState(initialIndex) }

/**
 * Swipeable card stack.
 *
 * @param items All cards. Swiped cards are not removed; [CardStackState.currentIndex] advances instead.
 * @param key Stable ID per card, so that state survives loading more items.
 * @param overlay Drawn on top of the front card (e.g. like/dislike); [Direction] is null without a gesture.
 * @param content Content of a card.
 */
@Composable
public fun <T> CardStack(
    items: List<T>,
    modifier: Modifier = Modifier,
    state: CardStackState = rememberCardStackState(),
    config: CardStackConfig = CardStackConfig(),
    listener: CardStackListener = CardStackListener.None,
    key: ((index: Int, item: T) -> Any)? = null,
    overlay: (@Composable BoxScope.(direction: Direction?, ratio: Float) -> Unit)? = null,
    content: @Composable BoxScope.(item: T, index: Int) -> Unit,
) {
    SideEffect {
        state.itemCount = items.size
        state.config = config
        state.listener = listener
    }
    val currentListener by rememberUpdatedState(listener)
    LaunchedEffect(items.isEmpty()) {
        if (items.isNotEmpty() && state.currentIndex < items.size) currentListener.onCardAppeared(state.currentIndex)
    }

    val scope = rememberCoroutineScope()
    val intervalPx = with(LocalDensity.current) { config.translationInterval.toPx() }
    val top = state.currentIndex
    val last = minOf(items.size, top + config.visibleCount) - 1

    Box(modifier = modifier.onSizeChanged { state.size = it }) {
        // Draw the rearmost card first so that the front card ends up on top.
        for (index in last downTo top) {
            val item = items[index]
            val cardKey = key?.invoke(index, item) ?: index
            androidx.compose.runtime.key(cardKey) {
                val isTop = index == top
                Box(
                    modifier =
                        Modifier
                            .graphicsLayer { applyTransform(state, config, index - state.currentIndex, intervalPx, isTop) }
                            .then(if (isTop) Modifier.dragGestures(state, scope) else Modifier),
                ) {
                    content(item, index)
                    if (isTop && overlay != null) {
                        val ratio = state.swipeRatio
                        overlay(if (ratio > 0f) state.dragDirection else null, ratio)
                    }
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.GraphicsLayerScope.applyTransform(
    state: CardStackState,
    config: CardStackConfig,
    position: Int,
    intervalPx: Float,
    isTop: Boolean,
) {
    val width = state.size.width
    val height = state.size.height
    if (isTop) {
        translationX = state.offset.x
        translationY = state.offset.y
        rotationZ = SwipeMath.rotation(state.offset.x, width, config.maxDegree)
    } else {
        // While dragging, the cards behind move forward continuously.
        val depth = position - state.swipeRatio
        val t = CardTransform.forDepth(depth, config, intervalPx, width, height)
        scaleX = t.scale
        scaleY = t.scale
        translationX = t.translationX
        translationY = t.translationY
        rotationX = t.rotationX
        rotationY = t.rotationY
    }
}

private fun Modifier.dragGestures(
    state: CardStackState,
    scope: kotlinx.coroutines.CoroutineScope,
): Modifier =
    pointerInput(state) {
        detectDragGestures(
            onDragStart = { state.startDrag() },
            onDragEnd = { scope.launch { state.endDrag() } },
            onDragCancel = { scope.launch { state.endDrag() } },
            onDrag = { change, amount ->
                change.consume()
                state.dragBy(amount)
            },
        )
    }
