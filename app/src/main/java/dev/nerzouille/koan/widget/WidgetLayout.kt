package dev.nerzouille.koan.widget

/**
 * What the search widget shows at a width (pure, JVM-tested). The widget is 2 to 5 cells wide:
 * on a 4-column grid 185 / 278 / 371 dp, on a 5-column grid about 157 / 235 / 314 / 393 dp.
 * Widths include the 3dp side margin.
 */
object WidgetLayout {
    /** From here both icons fit next to the full placeholder (4 cells, and 5). */
    const val BOTH_ICONS_DP = 300f

    /** From here the mic fits (3 cells); below, "Search" alone (2 cells). */
    const val ONE_ICON_DP = 225f

    data class Look(val mic: Boolean, val scan: Boolean, val short: Boolean)

    /** [hasMic]: the phone has a speech recogniser; without one the mic never shows. */
    fun lookFor(widthDp: Float, hasMic: Boolean): Look = when {
        widthDp >= BOTH_ICONS_DP -> Look(mic = hasMic, scan = true, short = false)
        // QR drops first; with no mic, the QR keeps its place instead.
        widthDp >= ONE_ICON_DP -> Look(mic = hasMic, scan = !hasMic, short = false)
        else -> Look(mic = false, scan = false, short = true)
    }

    /** The widths the widget is laid out for (Android 12+ picks the largest that fits). */
    val breakpoints = listOf(1f, ONE_ICON_DP, BOTH_ICONS_DP)
}
