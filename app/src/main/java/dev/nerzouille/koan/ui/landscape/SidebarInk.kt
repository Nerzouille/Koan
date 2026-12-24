package dev.nerzouille.koan.ui.landscape

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import dev.nerzouille.koan.ui.theme.KoanPalette
import dev.nerzouille.koan.ui.theme.LandscapeTokens

/**
 * The colours drawn on the panel. The palette's greys are too weak on a tint (glyphs at 2.6:1 in
 * dark), so a sidebar that can be tinted (any but Private's) uses shares of the text colour
 * instead, all the time: they don't change with the fade. ≥ 4.5:1 for any space colour (SidebarTintTest).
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
