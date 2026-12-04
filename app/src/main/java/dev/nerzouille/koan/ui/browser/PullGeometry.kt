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

/** The page card's scale at [p] px down: 1 at rest, [PullTokens.CARD_SCALE] from the trigger on. */
internal fun cardScale(p: Float, triggerPx: Float): Float =
    1f - (1f - PullTokens.CARD_SCALE) * if (triggerPx <= 0f) 1f else (p / triggerPx).coerceIn(0f, 1f)

/**
 * Everything from [top] to [bottom] that the page card (its top edge at [p], [inset] px in from each
 * side, its two top corners rounded [r] px) doesn't cover.
 */
internal fun Path.outsideCard(top: Float, bottom: Float, w: Float, p: Float, r: Float, inset: Float) {
    rewind()
    moveTo(0f, top)
    lineTo(w, top)
    lineTo(w, bottom)
    lineTo(w - inset, bottom)
    lineTo(w - inset, p + r)
    if (r > 0f) arcTo(Rect(w - inset - 2f * r, p, w - inset, p + 2f * r), RIGHT, -QUARTER, false)
    lineTo(inset + r, p)
    if (r > 0f) arcTo(Rect(inset, p, inset + 2f * r, p + 2f * r), UP, -QUARTER, false)
    lineTo(inset, bottom)
    lineTo(0f, bottom)
    close()
}

/** The card's top edge at [p] (from [left] to [right]), round [r] px at the corners, [inset] px inside it. */
internal fun Path.topEdge(left: Float, right: Float, p: Float, r: Float, inset: Float) {
    rewind()
    val ri = (r - inset).coerceAtLeast(0f)
    val l = left + inset
    val rt = right - inset
    moveTo(l, p + r)
    if (ri > 0f) arcTo(Rect(l, p + inset, l + 2f * ri, p + inset + 2f * ri), LEFT, QUARTER, false)
    lineTo(right - r, p + inset)
    if (ri > 0f) arcTo(Rect(rt - 2f * ri, p + inset, rt, p + inset + 2f * ri), UP, QUARTER, false)
}

private const val RIGHT = 0f
private const val LEFT = 180f
private const val UP = 270f
private const val QUARTER = 90f
