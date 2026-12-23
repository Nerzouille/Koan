package dev.nerzouille.koan.ui.landscape

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import androidx.compose.ui.unit.Dp
import dev.nerzouille.koan.ui.overview.SpaceModel
import dev.nerzouille.koan.ui.overview.SpacePager
import dev.nerzouille.koan.ui.theme.LandscapeTokens
import dev.nerzouille.koan.ui.theme.PagerTokens
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor

/**
 * The spaces' lists side by side while [pager] turns, [LandscapeTokens.SpaceGap] between two of them,
 * each under the finger; [space]'s alone at rest. Past the first or last one there is nothing: its
 * list stretches away from the edge and comes back. [narrow] (collapsed, the overview turns them): one
 * fades out, then the other in; sliding, their titles would cross the icons' column.
 */
@Composable
internal fun SpaceStrip(
    space: SpaceModel?,
    spaces: List<SpaceModel>,
    pager: SpacePager,
    narrow: Boolean,
    list: @Composable (SpaceModel?) -> Unit,
) {
    val turning by remember(pager) { derivedStateOf { if (pager.moving) floor(pager.pos).toInt()..ceil(pager.pos).toInt() else null } }
    val rest = spaces.indexOfFirst { it.uuid == space?.uuid }
    val strip = turning?.mapNotNull { i -> spaces.getOrNull(i)?.let { i to it } } ?: listOf(rest to (spaces.getOrNull(rest) ?: space))
    // Nothing but the key in the loop: a list keeps its state when the space before it comes in.
    for ((i, shown) in strip) {
        key(shown?.uuid) {
            val turn = Modifier.graphicsLayer {
                val away = if (pager.moving) i - pager.pos else 0f
                if (narrow) {
                    alpha = (1f - 2f * abs(away)).coerceIn(0f, 1f)
                } else {
                    translationX = away * (size.width + LandscapeTokens.SpaceGap.toPx())
                }
            }
            Box(turn) { list(shown) }
        }
    }
}

/**
 * A sideways swipe turns to the next space, one at a time, what is swiped under the finger: the
 * sidebar's list, or the overview's page. [pager] counts in window widths (portrait's pages): this
 * turns it by the width of what is swiped, and the [gap] between two.
 */
internal fun Modifier.swipeSpaces(pager: SpacePager, gap: Dp, onTurn: () -> Unit) = pointerInput(pager, gap) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        val slop = awaitHorizontalTouchSlopOrCancellation(down.id) { change, _ -> change.consume() } ?: return@awaitEachGesture
        val scale = pager.pageWidthPx / (size.width + gap.toPx())
        val velocity = VelocityTracker()
        pager.grab()
        val up = horizontalDrag(slop.id) { change ->
            velocity.addPointerInputChange(change)
            pager.dragBy(change.positionChange().x * scale)
            change.consume()
        }
        val speed = if (up) velocity.calculateVelocity().x * scale else 0f
        if (pager.release(speed, PagerTokens.FlingVelocity.toPx() * scale)) onTurn()
    }
}
