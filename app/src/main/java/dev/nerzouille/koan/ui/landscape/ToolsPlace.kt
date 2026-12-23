package dev.nerzouille.koan.ui.landscape

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import dev.nerzouille.koan.ui.theme.BarTokens
import dev.nerzouille.koan.ui.theme.LandscapeTokens

/** Where the top tools are between the collapsed (0) and the expanded (1) sidebar. */
internal object ToolsPlace {
    private val width = LandscapeTokens.ExpandedWidth - LandscapeTokens.EdgeInset - BarTokens.RowPadding
    val pillWidth = width - (BarTokens.IconTouch + BarTokens.RowGap) * 2
    private val circleInset = (BarTokens.IconTouch - LandscapeTokens.SearchCircle) / 2

    fun pillStart(open: Float): Dp = lerp(circleInset, 0.dp, open)
    fun pillEnd(open: Float): Dp = lerp(circleInset + LandscapeTokens.SearchCircle, pillWidth, open)
    fun pillHeight(open: Float): Dp = lerp(LandscapeTokens.SearchCircle, LandscapeTokens.PillHeight, open)

    /** ⋯, from under the search circle to the row's end: a straight way, clear of the pill all along. */
    fun moreX(open: Float): Dp = lerp(0.dp, width - BarTokens.IconTouch, open)
    fun moreY(open: Float): Dp = lerp(BarTokens.IconTouch, 0.dp, open)

    /** The tab counter, in the middle of what the pill and ⋯ leave between them. */
    fun tabsX(open: Float): Dp = (pillEnd(open) + moreX(open) - BarTokens.IconTouch) / 2
}

/** [t] between [from] and [to] as 0..1. */
internal fun part(t: Float, from: Float, to: Float): Float = ((t - from) / (to - from)).coerceIn(0f, 1f)

/** The search circle growing into the address pill, in the middle of the 48dp row. */
internal class PillShape(private val open: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline = with(density) {
        val height = ToolsPlace.pillHeight(open).toPx()
        val top = (size.height - height) / 2f
        Outline.Rounded(
            RoundRect(
                ToolsPlace.pillStart(open).toPx(), top, ToolsPlace.pillEnd(open).toPx(), top + height, CornerRadius(height / 2f),
            ),
        )
    }
}
