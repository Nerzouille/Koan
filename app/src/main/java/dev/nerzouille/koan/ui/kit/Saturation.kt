package dev.nerzouille.koan.ui.kit

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas

/**
 * Draws the content at [level] saturation (1 = as is, 0 = greys), read at draw time so it can
 * follow an animation without recomposing. Used for emoji space icons of spaces that aren't the
 * current one (docs/DESIGN_SYSTEM.md "Space colours"). Full saturation costs nothing extra.
 */
fun Modifier.saturation(level: () -> Float): Modifier = drawWithContent {
    val s = level().coerceIn(0f, 1f)
    if (s >= 1f) {
        drawContent()
    } else {
        val paint = Paint().apply { colorFilter = ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(s) }) }
        drawIntoCanvas { canvas ->
            canvas.saveLayer(Rect(0f, 0f, size.width, size.height), paint)
            drawContent()
            canvas.restore()
        }
    }
}
