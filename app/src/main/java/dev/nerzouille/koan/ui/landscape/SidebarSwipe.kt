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
import dev.nerzouille.koan.ui.overview.SpaceModel
import dev.nerzouille.koan.ui.overview.SpacePager
import dev.nerzouille.koan.ui.theme.LandscapeTokens
import dev.nerzouille.koan.ui.theme.PagerTokens
import kotlin.math.ceil
import kotlin.math.floor

/**
 * The spaces' lists side by side while [pager] turns, [LandscapeTokens.SpaceGap] between two of them,
 * each under the finger; [space]'s alone at rest. Past the first or last one there is nothing: its
 * list stretches away from the edge and comes back.
 */
@Composable
internal fun SpaceStrip(space: SpaceModel?, spaces: List<SpaceModel>, pager: SpacePager, list: @Composable (SpaceModel?) -> Unit) {
    val turning by remember(pager) { derivedStateOf { if (pager.moving) floor(pager.pos).toInt()..ceil(pager.pos).toInt() else null } }
    val rest = spaces.indexOfFirst { it.uuid == space?.uuid }
    for (i in turning ?: rest..rest) {
        val shown = spaces.getOrNull(i) ?: if (turning == null) space else continue
        key(shown?.uuid) {
            val turn = Modifier.graphicsLayer {
                translationX = if (pager.moving) (i - pager.pos) * (size.width + LandscapeTokens.SpaceGap.toPx()) else 0f
            }
            Box(turn) { list(shown) }
        }
    }
}

/**
 * A sideways swipe on the list turns to the next space, one at a time, the list under the finger.
 * [pager] counts in window widths (the overview's pages): this turns it by list widths.
 */
internal fun Modifier.swipeSpaces(pager: SpacePager, onTurn: () -> Unit) = pointerInput(pager) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        val slop = awaitHorizontalTouchSlopOrCancellation(down.id) { change, _ -> change.consume() } ?: return@awaitEachGesture
        val scale = pager.pageWidthPx / (size.width + LandscapeTokens.SpaceGap.toPx())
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
