package dev.nerzouille.koan.ui.landscape

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import dev.nerzouille.koan.ui.kit.DesignLab
import dev.nerzouille.koan.ui.theme.KoanPalette
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.LandscapeTokens
import dev.nerzouille.koan.ui.theme.LocalPrivateBrowsing
import dev.nerzouille.koan.ui.theme.SidebarDensity

/** The sidebar's space colour (Design lab `sidebar_tint`), in the lab's order; [strong]: 24% in dark, else 14%. */
enum class SpaceTint(val strong: Boolean) {
    Off(true),

    /** A switch tints the panel, which goes back to neutral about a second later. */
    OnSwitch(true),
    Always(true),
    AlwaysSoft(false),
    ;

    val always: Boolean get() = this == Always || this == AlwaysSoft

    /** The share of the space's accent over the panel. */
    fun alpha(dark: Boolean): Float = when {
        strong -> if (dark) LandscapeTokens.TINT_DARK else LandscapeTokens.TINT_LIGHT
        else -> if (dark) LandscapeTokens.TINT_SOFT_DARK else LandscapeTokens.TINT_SOFT_LIGHT
    }
}

@Immutable
data class SidebarLook(val tint: SpaceTint, val density: SidebarDensity) {
    companion object {
        /** What the lab has picked. */
        @Composable
        fun fromLab() = SidebarLook(
            SpaceTint.entries[DesignLab.option(DesignLab.SIDEBAR_TINT)],
            SidebarDensity.entries[DesignLab.option(DesignLab.SIDEBAR_DENSITY)],
        )
    }
}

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
@Immutable
class SidebarStyle(val density: SidebarDensity, val ink: SidebarInk)

val LocalSidebarStyle = staticCompositionLocalOf<SidebarStyle> { error("only inside LandscapeSidebar") }

/** Private keeps its own violet panel: it is no space, and shows none's colour. */
@Composable
internal fun SidebarLook.shownTint(): SpaceTint = if (LocalPrivateBrowsing.current) SpaceTint.Off else tint

@Composable
internal fun SidebarLook.style(): SidebarStyle =
    SidebarStyle(density, SidebarInk.of(KoanTheme.colors, tinted = shownTint() != SpaceTint.Off))
