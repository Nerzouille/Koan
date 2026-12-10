package dev.nerzouille.koan.ui.browser

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Whether the page on screen is short: once the dock (and Hide on scroll's status bar) have gone,
 * the engine could scroll it no further than what would hide ([PageFitRules.nextShort]). A short
 * page keeps its dock and status bar still, and the page view stops above the dock instead of
 * running under it (no dynamic toolbar), so its last lines can still be scrolled into view.
 * Each new page starts long (today's behaviour) until judged; BrowserScreen judges it once its
 * load has settled, with no finger down and the page still.
 */
@Stable
class PageFit {
    var short by mutableStateOf(false)
        private set

    private var page: Any? = null

    /** The page on screen is [key] (tab and address): a new one starts long. */
    fun forPage(key: Any?) {
        if (key == page) return
        page = key
        short = false
    }

    /** Judges the page: see [PageFitRules.nextShort]. */
    fun judge(rangeGonePx: Float?, hidesPx: Float, hysteresisPx: Float) {
        short = PageFitRules.nextShort(short, rangeGonePx, hidesPx, hysteresisPx)
    }
}

/** When a page is short (PageFitRulesTest). */
internal object PageFitRules {
    /**
     * How far the engine could scroll a page [contentPx] tall once the dock and the status bar have
     * gone, in a view [fullViewPx] tall at that point. Null while the page's height isn't known.
     */
    fun rangeGonePx(contentPx: Float?, fullViewPx: Float): Float? =
        contentPx?.let { (it - fullViewPx).coerceAtLeast(0f) }

    /**
     * Short when that range is no larger than what would hide ([hidesPx]: the dock, plus the
     * status bar with Hide on scroll). Once short, a page turns long again only past [hidesPx] +
     * [hysteresisPx], so a page whose height wobbles never flips back and forth. Unknown: no change.
     */
    fun nextShort(short: Boolean, rangeGonePx: Float?, hidesPx: Float, hysteresisPx: Float): Boolean = when {
        rangeGonePx == null -> short
        short -> rangeGonePx <= hidesPx + hysteresisPx
        else -> rangeGonePx <= hidesPx
    }
}
