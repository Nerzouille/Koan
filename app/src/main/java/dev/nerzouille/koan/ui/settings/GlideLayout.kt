package dev.nerzouille.koan.ui.settings

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue

/**
 * Where each item of the space sheet's grids (icons, emoji, colours) sits, in two layouts: compact
 * ([compactRows] rows) and full ([fullRows] rows), both holding every item, filled column by
 * column and scrolling sideways. While the sheet moves between its two heights, each item glides
 * from its compact place to its full one ([x], [y] at the sheet's progress 0…1): nothing pops in,
 * nothing is out of reach. Item 0 may be [lead] rows tall ("+ Emoji"). Pure, in px; unit-tested in
 * SpaceIconsTest.
 *
 * The scroll is kept as an [anchor]: the cell (column-first, fractional) at the grid's left edge.
 * The same anchor in both layouts keeps what was in view at the left while the rows change.
 */
@Immutable
internal class GlideLayout(
    val count: Int,
    private val compactRows: Int,
    private val fullRows: Int,
    private val tilePx: Float,
    private val stepXPx: Float,
    private val stepYPx: Float,
    private val lead: Int = 1,
) {
    // Item i's cell, column-first: item 0 takes the first [lead] cells of the first column.
    private fun column(i: Int, rows: Int) = if (i == 0) 0 else (i - 1 + lead) / rows

    private fun row(i: Int, rows: Int) = if (i == 0) 0 else (i - 1 + lead) % rows

    /** Item [i]'s column and row in compact (`full = false`) or full. */
    fun place(i: Int, full: Boolean): Pair<Int, Int> = (if (full) fullRows else compactRows).let { column(i, it) to row(i, it) }

    fun x(i: Int, progress: Float) = lerp(column(i, compactRows).toFloat(), column(i, fullRows).toFloat(), progress) * stepXPx

    fun y(i: Int, progress: Float) = lerp(row(i, compactRows).toFloat(), row(i, fullRows).toFloat(), progress) * stepYPx

    /** How far the grid scrolls at most: its width (its last column's end) less the view's. */
    private fun maxScroll(progress: Float, viewportPx: Float): Float {
        if (count == 0) return 0f
        val columns = lerp(column(count - 1, compactRows).toFloat(), column(count - 1, fullRows).toFloat(), progress)
        return (columns * stepXPx + tilePx - viewportPx).coerceAtLeast(0f)
    }

    /** Columns per anchor cell at [progress]: 1/rows, between the two layouts. */
    private fun perCell(progress: Float) = lerp(1f / compactRows, 1f / fullRows, progress)

    /** How far the grid is scrolled (px) for [anchor] at [progress], never past either end. */
    fun scrollPx(anchor: Float, progress: Float, viewportPx: Float): Float =
        (anchor * perCell(progress) * stepXPx).coerceIn(0f, maxScroll(progress, viewportPx))

    /** The anchor after scrolling by [deltaPx] (positive: on through the list), and the px actually scrolled. */
    fun scrolled(anchor: Float, progress: Float, viewportPx: Float, deltaPx: Float): Pair<Float, Float> {
        val from = scrollPx(anchor, progress, viewportPx)
        val to = (from + deltaPx).coerceIn(0f, maxScroll(progress, viewportPx))
        return to / stepXPx / perCell(progress) to to - from
    }

    /** The items in view (one column to spare each side) at [progress], scrolled [scrollPx]. */
    fun visible(progress: Float, scrollPx: Float, viewportPx: Float): IntRange {
        if (count == 0) return IntRange.EMPTY
        // x() grows with the item's index in both layouts, so the items in view are a run.
        val endsBefore = { px: Float -> firstWhere(count) { x(it, progress) + tilePx >= px } }
        val first = endsBefore(scrollPx - stepXPx)
        val last = endsBefore(scrollPx + viewportPx + stepXPx) - 1
        return first..last.coerceAtLeast(first - 1)
    }

    /**
     * The anchor to open at so item [chosen] (-1: none) is in view at both heights: the start when
     * it's among compact's first [visibleColumns] columns, else about a column before it in
     * compact, at the start of a column in full (so it's never cut at the left edge there), and in
     * compact too when that still shows it.
     */
    fun openingAnchor(chosen: Int, visibleColumns: Int): Float {
        val col = if (chosen in 0 until count) column(chosen, compactRows) else 0
        val before = (col - 1) * compactRows
        // At a column's start in both layouts (nothing cut at the left edge at either height): a
        // column before the chosen one if that still shows it, else its own column's block; in
        // full only when such a block is wider than the view.
        val both = compactRows * fullRows / gcd(compactRows, fullRows)
        val shows = { a: Int -> col - a / compactRows < visibleColumns }
        val anchor = listOf(before / both * both, col * compactRows / both * both).firstOrNull(shows)
            ?: (before / fullRows * fullRows)
        return if (col < visibleColumns) 0f else anchor.toFloat()
    }
}

/** The first of 0 until [count] where [test] holds, [count] if none ([test] never goes back to false). */
private fun firstWhere(count: Int, test: (Int) -> Boolean): Int {
    var lo = 0
    var hi = count
    while (lo < hi) {
        val mid = (lo + hi) / 2
        if (test(mid)) hi = mid else lo = mid + 1
    }
    return lo
}

/** A [GlideGrid]'s scroll ([GlideLayout] anchor) and width; remember one per list. */
internal class GlideGridState(anchor: Float) {
    var anchor by mutableFloatStateOf(anchor)
    var viewportPx by mutableFloatStateOf(0f)
}

private tailrec fun gcd(a: Int, b: Int): Int = if (b == 0) a else gcd(b, a % b)

private fun lerp(a: Float, b: Float, t: Float) = a + (b - a) * t
