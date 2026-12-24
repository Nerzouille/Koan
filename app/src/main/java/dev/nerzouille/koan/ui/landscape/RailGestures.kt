package dev.nerzouille.koan.ui.landscape

import android.view.View
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalView
import dev.nerzouille.koan.ui.kit.KoanHaptics
import dev.nerzouille.koan.ui.kit.dragUntilUp
import dev.nerzouille.koan.ui.overview.CardModel
import dev.nerzouille.koan.ui.theme.LandscapeTokens
import dev.nerzouille.koan.ui.theme.SheetTokens
import dev.nerzouille.koan.ui.theme.SwipeTokens
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

/** Sideways drags, > 0 to the right, once [wants] takes the way they start; [onEnd] with the speed (px/s), always called. */
private suspend fun PointerInputScope.sideways(
    wants: (toRight: Boolean) -> Boolean,
    onStart: () -> Unit,
    onDrag: (Float) -> Unit,
    onEnd: (Float) -> Unit,
) = awaitEachGesture {
    val down = awaitFirstDown(requireUnconsumed = false)
    val tracker = VelocityTracker()
    tracker.addPosition(down.uptimeMillis, down.position)
    var over = 0f
    awaitHorizontalTouchSlopOrCancellation(down.id) { change, by ->
        if (wants(by > 0f)) {
            change.consume()
            over = by
        }
    } ?: return@awaitEachGesture
    onStart()
    onDrag(over)
    var speed = 0f
    try {
        speed = dragUntilUp(down.id, tracker) { onDrag(it.x) }.x
    } finally {
        onEnd(speed)
    }
}

/** The drawer under the finger, 1:1: out with a drag toward the page, back with one toward the rail ([onRight]: its side). */
@Composable
internal fun Modifier.drawerDrag(drawer: RailDrawerState, onRight: Boolean): Modifier {
    val view = LocalView.current
    return pointerInput(drawer, onRight) {
        val way = (LandscapeTokens.ExpandedWidth + LandscapeTokens.DrawerMargin).toPx()
        val sign = if (onRight) -1f else 1f
        sideways(
            wants = { toRight -> (toRight != onRight) != drawer.open },
            onStart = drawer::grab,
            onDrag = { drawer.dragBy(it * sign / way) },
            onEnd = { if (drawer.release(it * sign / way, SheetTokens.FlingVelocity.toPx() / way)) KoanHaptics.tick(view) },
        )
    }
}

/**
 * A row that closes with a swipe [toRight] (away from the rail): it follows the finger, flies off past
 * [SwipeTokens.COMMIT] or flung, else comes back. The other way is the drawer's.
 */
@Composable
internal fun Modifier.swipeToClose(enabled: Boolean, toRight: Boolean, onClose: () -> Unit): Modifier {
    if (!enabled) return this
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val offset = remember { mutableFloatStateOf(0f) }
    val settling = remember { arrayOfNulls<Job>(1) }
    val close by rememberUpdatedState(onClose)
    fun settle(to: Float, then: suspend () -> Unit = {}) {
        settling[0]?.cancel()
        settling[0] = scope.launch {
            val spec = if (to == 0f) SwipeTokens.Back else tween(SwipeTokens.OUT_MS)
            animate(offset.floatValue, to, animationSpec = spec) { v, _ -> offset.floatValue = v }
            then()
        }
    }
    return this
        .graphicsLayer { translationX = offset.floatValue }
        .pointerInput(toRight) {
            val sign = if (toRight) 1f else -1f
            sideways(
                wants = { it == toRight },
                onStart = { settling[0]?.cancel() },
                onDrag = { offset.floatValue = ((offset.floatValue + it) * sign).coerceAtLeast(0f) * sign },
                onEnd = { v ->
                    val far = abs(offset.floatValue) > size.width * SwipeTokens.COMMIT
                    if (far || v * sign > SwipeTokens.FLING_DP_PER_S * density) {
                        KoanHaptics.confirm(view)
                        settle(size.width * sign) {
                            close()
                            // Still there after all: it comes back.
                            delay(LandscapeTokens.ARMED_MS)
                            settle(0f)
                        }
                    } else {
                        settle(0f)
                    }
                },
            )
        }
}

/**
 * Rail: a tap on the current tab, whose page already shows, turns its icon into a ✕ for
 * [LandscapeTokens.ARMED_MS]; a second one closes it. False: the tap is an ordinary one.
 */
internal fun SidebarState.tapCloses(card: CardModel, current: Boolean, view: View, close: () -> Unit): Boolean {
    if (!current || !rail || !canArm()) return false
    if (armed != card.id) {
        KoanHaptics.tick(view)
        armed = card.id
    } else {
        KoanHaptics.confirm(view)
        armed = null
        close()
    }
    return true
}
