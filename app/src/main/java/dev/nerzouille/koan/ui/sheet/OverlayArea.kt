package dev.nerzouille.koan.ui.sheet

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import kotlin.math.roundToInt

/**
 * Landscape: the part of the screen that sheets and cards keep to, the page's, so they never sit
 * across the sidebar. [left] and [right] are what is left out on each side.
 */
@Immutable
data class OverlayArea(
    val left: Dp,
    val right: Dp,
    /** The sidebar's width now, for the panel beside it ([SidePanel]). Read in layout and draw only. */
    val sidebar: () -> Dp,
    /** The sidebar is on the right. */
    val onRight: Boolean = false,
)

/** Null in portrait: sheets and cards have the screen's whole width. */
val LocalOverlayArea = compositionLocalOf<OverlayArea?> { null }

/** Where something at most [cap] wide goes across a screen [width] px wide: its left edge and its width (px). */
internal fun OverlayArea?.across(width: Int, cap: Dp, density: Density): Pair<Int, Int> = with(density) {
    if (this@across == null) return 0 to width
    val room = (width - (left + right).roundToPx()).coerceAtLeast(0)
    val taken = minOf(room, cap.roundToPx())
    left.roundToPx() + ((room - taken) / 2f).roundToInt() to taken
}

/** At most [cap] wide, in the middle of [area] (none: as wide as the screen). */
internal fun Modifier.across(area: OverlayArea?, cap: Dp): Modifier = layout { measurable, constraints ->
    val (x, width) = area.across(constraints.maxWidth, cap, this)
    val p = measurable.measure(Constraints.fixed(width, constraints.maxHeight))
    layout(constraints.maxWidth, constraints.maxHeight) { p.place(x, 0) }
}

/** Whether a touch at [at] is beside what [across] placed. */
internal fun OverlayArea?.beside(at: Offset, width: Int, cap: Dp, density: Density): Boolean {
    val (x, taken) = across(width, cap, density)
    return at.x < x || at.x > x + taken
}
