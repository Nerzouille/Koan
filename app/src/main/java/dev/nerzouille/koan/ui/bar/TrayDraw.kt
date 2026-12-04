package dev.nerzouille.koan.ui.bar

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import dev.nerzouille.koan.ui.search.FieldLayout
import dev.nerzouille.koan.ui.search.PickerMorph
import dev.nerzouille.koan.ui.theme.SearchCardColors
import dev.nerzouille.koan.ui.theme.SearchCardTokens

/** What the search tray draws with, made once (drawWithCache). */
internal class TrayPaths {
    val card = Path()
    val edge = Path()
    val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
}

/**
 * The dock as the search tray ([t] 0 … 1, [tray] its path, top corners [r]) and, while "@" is
 * typed, the engine picker's card above it ([picker]), merging into it. Shadows first (the top-hit
 * card's, cast upward), then the fills over them (no shadow lands on either surface), then the
 * edges: top and sides for the tray (not the bottom, on the keyboard), all round for the card; the
 * two edges where they meet fade out as they merge.
 */
internal fun DrawScope.drawSearchTray(
    p: TrayPaths,
    tray: Path,
    trayTop: Float,
    r: Float,
    fill: Color,
    colors: SearchCardColors,
    t: Float,
    picker: PickerMorph?,
) {
    val appear = if (picker != null && picker.heightPx > 0f) picker.appear() * t else 0f
    val merge = if (appear > 0f) picker!!.merge() else 0f
    val radius = FieldLayout.TrayRadius.toPx()
    var cardTop = 0f
    var cardBottom = 0f
    val rb = radius * (1f - merge)
    if (appear > 0f) {
        cardBottom = trayTop + picker!!.cardBottomOffset()
        cardTop = trayTop + picker.contentOffset() - picker.heightPx
        p.card.apply {
            rewind()
            addRoundRect(
                RoundRect(
                    0f, cardTop, size.width, cardBottom,
                    topLeftCornerRadius = CornerRadius(radius), topRightCornerRadius = CornerRadius(radius),
                    bottomRightCornerRadius = CornerRadius(rb), bottomLeftCornerRadius = CornerRadius(rb),
                ),
            )
        }
    }
    shadowed(p.paint, tray, fill, colors.topShadow, t)
    if (appear > 0f) shadowed(p.paint, p.card, fill, colors.topShadow, appear)
    drawPath(tray, fill)
    if (appear > 0f) drawPath(p.card, fill, alpha = appear)

    val e = SearchCardTokens.Edge.toPx()
    val stroke = Stroke(e)
    val h = e / 2f
    val w = size.width
    // The tray: sides, and its top (gone once merged).
    p.edge.apply {
        rewind()
        sides(w, trayTop + r.coerceAtLeast(h), size.height, h)
    }
    drawPath(p.edge, colors.edge, alpha = t, style = stroke)
    p.edge.apply {
        rewind()
        top(w, trayTop, r, h)
    }
    drawPath(p.edge, colors.edge, alpha = t * (1f - merge), style = stroke)
    if (appear <= 0f) return
    // The card: sides and top, and its bottom (gone once merged).
    p.edge.apply {
        rewind()
        sides(w, cardTop + radius, cardBottom - rb.coerceAtLeast(h), h)
        top(w, cardTop, radius, h)
    }
    drawPath(p.edge, colors.edge, alpha = appear, style = stroke)
    p.edge.apply {
        rewind()
        bottom(w, cardBottom, rb, h)
    }
    drawPath(p.edge, colors.edge, alpha = appear * (1f - merge), style = stroke)
}

/** [path] filled with [fill] and its shadow cast upward, both at [alpha] (hardware shadow layer). */
private fun DrawScope.shadowed(paint: android.graphics.Paint, path: Path, fill: Color, shadow: Color, alpha: Float) {
    if (shadow.alpha <= 0f || alpha <= 0f) return
    paint.style = android.graphics.Paint.Style.FILL
    paint.color = fill.copy(alpha = fill.alpha * alpha).toArgb()
    paint.setShadowLayer(
        SearchCardTokens.TopShadowBlur.toPx(), 0f, -SearchCardTokens.TopShadowY.toPx(),
        shadow.copy(alpha = shadow.alpha * alpha).toArgb(),
    )
    drawContext.canvas.nativeCanvas.drawPath(path.asAndroidPath(), paint)
    paint.clearShadowLayer()
}

// Edge pieces, the stroke's centre [h] inside the shape, full width [w].

private fun Path.sides(w: Float, from: Float, to: Float, h: Float) {
    if (to <= from) return
    moveTo(h, from)
    lineTo(h, to)
    moveTo(w - h, from)
    lineTo(w - h, to)
}

/** The top edge with its corners, from the left side's top to the right side's. */
private fun Path.top(w: Float, y: Float, r: Float, h: Float) {
    val c = r.coerceAtLeast(h)
    val s = 2f * (c - h)
    moveTo(h, y + c)
    corner(Rect(h, y + h, h + s, y + h + s), 180f, 90f, c, y + h)
    lineTo(w - c, y + h)
    corner(Rect(w - h - s, y + h, w - h, y + h + s), 270f, 90f, w - h, y + c)
}

/** The bottom edge with its corners, from the left side's bottom to the right side's. */
private fun Path.bottom(w: Float, y: Float, r: Float, h: Float) {
    val c = r.coerceAtLeast(h)
    val s = 2f * (c - h)
    moveTo(h, y - c)
    corner(Rect(h, y - h - s, h + s, y - h), 180f, -90f, c, y - h)
    lineTo(w - c, y - h)
    corner(Rect(w - h - s, y - h - s, w - h, y - h), 90f, -90f, w - h, y - c)
}

/** An arc, or a straight line to its end once the corner is square. */
private fun Path.corner(oval: Rect, start: Float, sweep: Float, endX: Float, endY: Float) {
    if (oval.width < 1f) lineTo(endX, endY) else arcTo(oval, start, sweep, false)
}
