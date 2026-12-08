package dev.nerzouille.koan.ui.kit

import dev.nerzouille.koan.ui.theme.PagerTokens
import kotlin.math.abs
import kotlin.math.sign

/**
 * The rule both strips of pages share (batch 4, E6): the space pager in the overview and the tab
 * swipe on the dock. A drag reaches only the [anchor]'s neighbours, with a rubber band past them
 * (and past the first / last page); a release goes one page on when dragged past
 * [PagerTokens.COMMIT_FRACTION] or flung that way, else back. Positions are fractional page
 * indices; pure, so it is unit-tested (NeighbourDragTest).
 */
object NeighbourDrag {
    /** Where a drag that wants to be at [wanted] shows, from [anchor] in pages 0..[last]. */
    fun follow(anchor: Int, last: Int, wanted: Float): Float {
        val lo = (anchor - 1).coerceAtLeast(0).toFloat()
        val hi = (anchor + 1).coerceAtMost(last).toFloat()
        return when {
            wanted < lo -> lo - (lo - wanted) * PagerTokens.RUBBER_BAND
            wanted > hi -> hi + (wanted - hi) * PagerTokens.RUBBER_BAND
            else -> wanted
        }
    }

    /**
     * The page a release at [pos] lands on. [velocity] in pages (or px) per second, > 0 towards the
     * next page; [fling] the speed (same unit) past which a flick decides alone, in the drag's
     * direction (a flick back against the drag stays).
     */
    fun land(anchor: Int, last: Int, pos: Float, velocity: Float, fling: Float): Int {
        val d = pos - anchor
        val dir = when {
            abs(velocity) > fling -> if (d == 0f || sign(velocity) == sign(d)) sign(velocity).toInt() else 0
            d > PagerTokens.COMMIT_FRACTION -> 1
            d < -PagerTokens.COMMIT_FRACTION -> -1
            else -> 0
        }
        return (anchor + dir).coerceIn(0, last)
    }
}
