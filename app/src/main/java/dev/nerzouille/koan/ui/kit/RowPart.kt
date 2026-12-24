package dev.nerzouille.koan.ui.kit

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection

/** The first [width] px of a row, rounded [radius] px at its four corners: a row wider than what shows of it. */
internal data class RowPart(val width: Float, val radius: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        Outline.Rounded(RoundRect(0f, 0f, width.coerceAtMost(size.width), size.height, CornerRadius(radius)))
}
