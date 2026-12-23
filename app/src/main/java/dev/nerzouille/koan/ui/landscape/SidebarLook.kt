package dev.nerzouille.koan.ui.landscape

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import dev.nerzouille.koan.ui.kit.DesignLab
import dev.nerzouille.koan.ui.theme.KoanPalette
import dev.nerzouille.koan.ui.theme.LandscapeTokens

/** The sidebar's space colour (Design lab `sidebar_tint`), in the lab's order: the accent's share over the panel in each theme. */
enum class SpaceTint(private val light: Float, private val dark: Float) {
    Off(0f, 0f),

    /** A switch tints the panel, which goes back to neutral about a second later. */
    OnSwitch(LandscapeTokens.TINT_LIGHT, LandscapeTokens.TINT_STRONG),
    Always(LandscapeTokens.TINT_STRONG, LandscapeTokens.TINT_STRONG),
    AlwaysSoft(LandscapeTokens.TINT_LIGHT, LandscapeTokens.TINT_DARK),
    ;

    val always: Boolean get() = this == Always || this == AlwaysSoft

    /** The share of the space's accent over the panel. */
    fun alpha(inDark: Boolean): Float = if (inDark) dark else light
}

/** What the lab has picked. */
@Composable
internal fun labTint(): SpaceTint = SpaceTint.entries[DesignLab.option(DesignLab.SIDEBAR_TINT)]

/**
 * The colours drawn on the panel. The palette's greys are too weak on a tint (glyphs at 2.6:1 in
 * dark), so a sidebar that can be tinted uses shares of the text colour instead, all the time: they
 * don't change with the fade. ≥ 4.5:1 for any space colour (SidebarTintTest).
 */
@Immutable
data class SidebarInk(
    val secondary: Color,
    val hint: Color,
    val glyph: Color,
    val close: Color,
    /** The address pill, the search circle and the current tab. */
    val field: Color,
    /** An Essential's tile. */
    val tile: Color,
    val line: Color,
) {
    companion object {
        fun of(palette: KoanPalette, tinted: Boolean): SidebarInk {
            if (!tinted) {
                return SidebarInk(
                    palette.TextSecondary, palette.FieldHint, palette.Icon, palette.CloseIcon,
                    palette.BarField, palette.Glass, palette.CardBorder,
                )
            }
            val text = palette.TextPrimary
            val soft = text.copy(alpha = LandscapeTokens.TINT_TEXT)
            val field = text.copy(alpha = if (palette.isDark) LandscapeTokens.TINT_FIELD_DARK else LandscapeTokens.TINT_FIELD_LIGHT)
            return SidebarInk(soft, soft, soft, soft, field, field, text.copy(alpha = LandscapeTokens.TINT_LINE))
        }
    }
}

/** What the sidebar's parts draw with; set by [LandscapeSidebar]. */
val LocalSidebarInk = staticCompositionLocalOf<SidebarInk> { error("only inside LandscapeSidebar") }
