package dev.nerzouille.koan.ui.overview

import androidx.compose.animation.core.animate
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.nerzouille.koan.ui.kit.NeighbourDrag
import dev.nerzouille.koan.ui.theme.Motion
import dev.nerzouille.koan.ui.theme.PagerTokens
import kotlin.math.roundToInt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Pager across spaces, driven only by the workspace switcher. [pos] is fractional while dragging;
 * [settled] only changes when a gesture starts or a switch lands, so neighbour pages are composed
 * before the drag and never mid-gesture.
 */
@Stable
class SpacePager(initial: Int, private val scope: CoroutineScope) {
    var pos by mutableFloatStateOf(initial.toFloat())
        private set
    var settled by mutableIntStateOf(initial)
        private set

    /** Where a switch is landing; equals [settled] at rest and while dragging. */
    var target by mutableIntStateOf(initial)
        private set
    var count = 1

    /** A finger is on the switcher or a switch is landing. Background work waits for this. */
    var moving by mutableStateOf(false)
        private set

    /** One page of travel: the page width plus the gap between spaces, so pages follow the finger 1:1. */
    var pageWidthPx = 1f
    private var job: Job? = null

    /** Where the finger alone would have the pages: the rubber band is worked out from it, never from a place it already held back. */
    private var wanted = 0f

    /** Jump without animation, e.g. when the overview opens on the current space. */
    fun snapTo(index: Int) {
        job?.cancel()
        pos = index.toFloat()
        settled = index
        target = index
        moving = false
    }

    /** Finger down on the switcher: freeze. A switch that was still landing counts as landed. */
    fun grab() {
        job?.cancel()
        settled = pos.roundToInt().coerceIn(0, count - 1)
        target = settled
        wanted = pos
        moving = true
    }

    /** 1:1 with the finger; never more than one page away from the settled one. */
    fun dragBy(dxPx: Float) {
        wanted -= dxPx / pageWidthPx
        pos = NeighbourDrag.follow(settled, count - 1, wanted)
    }

    /**
     * Finger up with horizontal velocity [vxPx] px/s. Dragged past [PagerTokens.COMMIT_FRACTION] of
     * a page, or flung faster than [flingPx] px/s in the drag direction: go to that neighbour.
     * Otherwise spring back. Returns true when this commits to another space.
     */
    fun release(vxPx: Float, flingPx: Float): Boolean {
        val from = settled
        return releaseTo(vxPx, flingPx) != from
    }

    /** [release], returning the space it lands on (known before the motion ends). */
    fun releaseTo(vxPx: Float, flingPx: Float): Int {
        val v = -vxPx // > 0 = towards the next space
        val target = NeighbourDrag.land(settled, count - 1, pos, v, flingPx)
        animateTo(target, v / pageWidthPx)
        return target
    }

    fun animateTo(index: Int, velocity: Float = 0f) {
        job?.cancel()
        moving = true
        target = index
        job = scope.launch {
            animate(pos, index.toFloat(), velocity, Motion.PagerSettle) { v, _ -> pos = v }
            settled = index
            moving = false
        }
    }
}
