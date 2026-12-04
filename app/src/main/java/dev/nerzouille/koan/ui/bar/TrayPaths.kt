package dev.nerzouille.koan.ui.bar

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import dev.nerzouille.koan.ui.search.PickerMorph
import dev.nerzouille.koan.ui.theme.SearchCardColors
import dev.nerzouille.koan.ui.theme.SearchCardTokens

/** What the search tray draws with, made once (drawWithCache). */
internal class TrayPaths {
    val card = Path()
    val joined = Path()
    val edge = Path()
    val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
}

/**
 * The dock as the search tray ([t] 0 … 1, [tray] its path from [trayTop], top corners [r]) and the
 * "@" picker's card ([picker]): coming in above it, joining it, parting from it and becoming the
 * top hit (its geometry from [PickerMorph]). Shadows first (the tray's cast upward, the card's up
 * on the tray and down as the top hit), then the fills over them (no shadow lands on either
 * surface), then the edges: top and sides for the tray (not the bottom, on the keyboard), all round
 * for the card, the two where they meet fading as they join. Once the gap between them is under a
 * pixel they are one shape: one fill, one edge, no seam.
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
    val e = SearchCardTokens.Edge.toPx()
    val stroke = Stroke(e)
    val h = e / 2f
    val w = size.width
    val card = picker?.takeIf { it.drawn() && t > 0f }
    if (card == null) {
        shadowed(p.paint, tray, fill, colors.topShadow, t, -1f)
        drawPath(tray, fill)
        p.edge.apply {
            rewind()
            sides(h, w - h, trayTop + r.coerceAtLeast(h), size.height)
            top(h, w - h, trayTop, r, h)
        }
        drawPath(p.edge, colors.edge, alpha = t, style = stroke)
        return
    }
    val a = card.surfaceAlpha() * t
    val inset = card.cardInset
    val left = inset
    val right = w - inset
    val cardTop = trayTop + card.cardTop()
    val cardBottom = trayTop + card.cardBottom()
    val rt = card.cardTopRadius
    val rb = card.cardBottomRadius
    p.card.apply {
        rewind()
        addRoundRect(
            RoundRect(
                left, cardTop, right, cardBottom,
                topLeftCornerRadius = CornerRadius(rt), topRightCornerRadius = CornerRadius(rt),
                bottomRightCornerRadius = CornerRadius(rb), bottomLeftCornerRadius = CornerRadius(rb),
            ),
        )
    }
    if (trayTop - cardBottom <= 1f && a >= 1f) {
        drawJoined(p, tray, Rect(left, cardTop, right, trayTop + 2f * e), rt, fill, colors, t, e)
        return
    }
    shadowed(p.paint, tray, fill, colors.topShadow, t, -1f)
    shadowed(p.paint, p.card, fill, colors.topShadow, a, card.shadowDir)
    drawPath(tray, fill)
    drawPath(p.card, fill, alpha = a)
    drawEdges(p, colors.edge, stroke, Rect(left, cardTop, right, cardBottom), trayTop, r, rt, rb, t, a, card.jointEdges())
}

/**
 * The card and the tray as one surface: the card's bottom into the tray ([card] reaches into it,
 * so no sub-pixel gap is left between them, which would draw both edges as a line).
 */
private fun DrawScope.drawJoined(
    p: TrayPaths,
    tray: Path,
    card: Rect,
    rt: Float,
    fill: Color,
    colors: SearchCardColors,
    t: Float,
    e: Float,
) {
    p.card.apply {
        rewind()
        addRoundRect(RoundRect(card, topLeft = CornerRadius(rt), topRight = CornerRadius(rt)))
    }
    p.joined.apply {
        rewind()
        op(p.card, tray, PathOperation.Union)
    }
    shadowed(p.paint, p.joined, fill, colors.topShadow, t, -1f)
    drawPath(p.joined, fill)
    // Its outline inside it (as a border), not along the bottom (on the keyboard).
    clipPath(p.joined) {
        clipRect(bottom = size.height - 2f * e) {
            drawPath(p.joined, colors.edge, alpha = t, style = Stroke(2f * e))
        }
    }
}

/**
 * The edges while card and tray are apart: the tray's sides, and its top (gone while joined,
 * [joint]); the card's sides and top, and its bottom (gone while joined).
 */
private fun DrawScope.drawEdges(
    p: TrayPaths,
    edge: Color,
    stroke: Stroke,
    card: Rect,
    trayTop: Float,
    r: Float,
    rt: Float,
    rb: Float,
    t: Float,
    a: Float,
    joint: Float,
) {
    val h = stroke.width / 2f
    val w = size.width
    val left = card.left
    val right = card.right
    val cardTop = card.top
    val cardBottom = card.bottom
    // The tray: sides, and its top (gone while joined).
    p.edge.apply {
        rewind()
        sides(h, w - h, trayTop + r.coerceAtLeast(h), size.height)
    }
    drawPath(p.edge, edge, alpha = t, style = stroke)
    p.edge.apply {
        rewind()
        top(h, w - h, trayTop, r, h)
    }
    drawPath(p.edge, edge, alpha = t * joint, style = stroke)
    // The card: sides and top, and its bottom (gone while joined).
    p.edge.apply {
        rewind()
        sides(left + h, right - h, cardTop + rt.coerceAtLeast(h), cardBottom - rb.coerceAtLeast(h))
        top(left + h, right - h, cardTop, rt, h)
    }
    drawPath(p.edge, edge, alpha = a, style = stroke)
    p.edge.apply {
        rewind()
        bottom(left + h, right - h, cardBottom, rb, h)
    }
    drawPath(p.edge, edge, alpha = a * joint, style = stroke)
}

/**
 * [path] filled with [fill] and its shadow, both at [alpha] (hardware shadow layer): cast up
 * ([dir] −1) or down (1) by the top-hit card's offset.
 */
private fun DrawScope.shadowed(paint: android.graphics.Paint, path: Path, fill: Color, shadow: Color, alpha: Float, dir: Float) {
    if (shadow.alpha <= 0f || alpha <= 0f) return
    paint.style = android.graphics.Paint.Style.FILL
    paint.color = fill.copy(alpha = fill.alpha * alpha).toArgb()
    paint.setShadowLayer(
        SearchCardTokens.TopShadowBlur.toPx(), 0f, dir * SearchCardTokens.TopShadowY.toPx(),
        shadow.copy(alpha = shadow.alpha * alpha).toArgb(),
    )
    drawContext.canvas.nativeCanvas.drawPath(path.asAndroidPath(), paint)
    paint.clearShadowLayer()
}

// Arc angles (degrees, clockwise from the right).
private const val QUARTER = 90f
private const val LEFT = 180f
private const val UP = 270f

// Edge pieces along the stroke's centre: [l] and [r] its left and right lines, [h] half the stroke.

private fun Path.sides(l: Float, r: Float, from: Float, to: Float) {
    if (to <= from) return
    moveTo(l, from)
    lineTo(l, to)
    moveTo(r, from)
    lineTo(r, to)
}

/** The top edge with its corners (radius [radius] outside), from the left side's top to the right's. */
private fun Path.top(l: Float, r: Float, y: Float, radius: Float, h: Float) {
    val c = radius.coerceAtLeast(h)
    val s = 2f * (c - h)
    moveTo(l, y + c)
    corner(Rect(l, y + h, l + s, y + h + s), LEFT, QUARTER, l + c - h, y + h)
    lineTo(r - (c - h), y + h)
    corner(Rect(r - s, y + h, r, y + h + s), UP, QUARTER, r, y + c)
}

/** The bottom edge with its corners, from the left side's bottom to the right's. */
private fun Path.bottom(l: Float, r: Float, y: Float, radius: Float, h: Float) {
    val c = radius.coerceAtLeast(h)
    val s = 2f * (c - h)
    moveTo(l, y - c)
    corner(Rect(l, y - h - s, l + s, y - h), LEFT, -QUARTER, l + c - h, y - h)
    lineTo(r - (c - h), y - h)
    corner(Rect(r - s, y - h - s, r, y - h), QUARTER, -QUARTER, r, y - c)
}

/** An arc, or a straight line to its end once the corner is square. */
private fun Path.corner(oval: Rect, start: Float, sweep: Float, endX: Float, endY: Float) {
    if (oval.width < 1f) lineTo(endX, endY) else arcTo(oval, start, sweep, false)
}
