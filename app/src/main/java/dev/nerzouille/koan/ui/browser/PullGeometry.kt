package dev.nerzouille.koan.ui.browser

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import dev.nerzouille.koan.ui.theme.PullTokens

// Arc's geometry: the page as a card, and where the K sits in the band it uncovers.

/** How much of a card the page is at [p] px down: 0 at rest, 1 from [PullTokens.CARD_IN] of [restPx]. */
internal fun cardIn(p: Float, restPx: Float): Float {
    val full = restPx * PullTokens.CARD_IN
    return if (full <= 0f) 1f else (p / full).coerceIn(0f, 1f)
}

/** Where the K's centre sits below the status bar: its bottom [gap] px above the trigger line. */
internal fun kCenterY(triggerPx: Float, side: Float, gap: Float): Float = triggerPx - gap - side / 2f

/** Everything from [top] down to the page's top edge at [p], and its two top corners rounded [r] px. */
internal fun Path.outsideCard(top: Float, w: Float, p: Float, r: Float) {
    rewind()
    moveTo(0f, top)
    lineTo(w, top)
    lineTo(w, p + r)
    if (r > 0f) arcTo(Rect(w - 2f * r, p, w, p + 2f * r), RIGHT, -QUARTER, false)
    lineTo(r, p)
    if (r > 0f) arcTo(Rect(0f, p, 2f * r, p + 2f * r), UP, -QUARTER, false)
    close()
}

/** The card's top edge at [p], round [r] px at the corners, [inset] px inside it. */
internal fun Path.topEdge(w: Float, p: Float, r: Float, inset: Float) {
    rewind()
    val ri = (r - inset).coerceAtLeast(0f)
    moveTo(inset, p + r)
    if (ri > 0f) arcTo(Rect(inset, p + inset, inset + 2f * ri, p + inset + 2f * ri), LEFT, QUARTER, false)
    lineTo(w - r, p + inset)
    if (ri > 0f) arcTo(Rect(w - inset - 2f * ri, p + inset, w - inset, p + inset + 2f * ri), UP, QUARTER, false)
}

private const val RIGHT = 0f
private const val LEFT = 180f
private const val UP = 270f
private const val QUARTER = 90f
