package dev.nerzouille.koan.ui.settings

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import dev.nerzouille.koan.data.ZenPresets
import dev.nerzouille.koan.data.SpaceTheme
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.SpacesTokens

private const val RGB = 0xFFFFFF

/**
 * "None" and all of Zen's preset themes ([ZenPresets], Zen's picker order, column by column),
 * scrolling sideways; the chosen one ringed. As tall as the Icon tab (its chip row and grid) at
 * both heights, every swatch in it at both: 3 rows in compact, 6 in full, each gliding between the
 * two as the sheet moves ([progress], see [GlideGrid]), so switching tabs never moves the sheet. A
 * preset is saved as the theme Zen itself saves for it ([SpaceTheme.of]).
 */
@Composable
internal fun ColourTab(ui: SpaceEditUi, interactive: Boolean, progress: () -> Float) {
    val current = ui.item.gradient.map { (it and RGB.toLong()).toInt() }
    val chosen = ZenPresets.all.indexOfFirst { it.rgbs == current }
    val area = ChipBand + gridHeight(SpacesTokens.EXPANDED_ROWS)
    // Compact's area holds exactly COMPACT_SWATCH_ROWS rows; the same spacing in full.
    val compact = ChipBand + gridHeight(SpacesTokens.ICON_ROWS)
    val gap = (compact - SpacesTokens.IconTile * COMPACT_SWATCH_ROWS) / (COMPACT_SWATCH_ROWS - 1)
    val density = LocalDensity.current
    val layout = remember(density) {
        val tile = with(density) { SpacesTokens.IconTile.toPx() }
        GlideLayout(
            ZenPresets.all.size + 1, COMPACT_SWATCH_ROWS, SWATCH_ROWS, tile,
            stepXPx = tile + with(density) { SpacesTokens.IconGap.toPx() },
            stepYPx = tile + with(density) { gap.toPx() },
        )
    }
    // Opens with the chosen preset in view, a column in from the edge.
    val columns = visibleColumns()
    val state = remember(ui.item.uuid) { GlideGridState(layout.openingAnchor(if (chosen < 0) 0 else chosen + 1, columns)) }
    GlideGrid(layout, state, progress, area) { i ->
        if (i == 0) {
            val none = SolidColor(KoanTheme.colors.GroupedRow)
            Swatch(current.isEmpty(), interactive, none, { ui.onTheme(null) }) { NoneSlash() }
        } else {
            val preset = ZenPresets.all[i - 1]
            val fill = preset.rgbs.map { Color(it or OPAQUE) }
                .let { if (it.size == 1) SolidColor(it[0]) else Brush.linearGradient(it) }
            Swatch(i - 1 == chosen, interactive, fill, { ui.onTheme(SpaceTheme.of(preset)) })
        }
    }
}

private const val OPAQUE = 0xFF shl 24
private const val COMPACT_SWATCH_ROWS = SpacesTokens.ICON_ROWS + 1
private const val SWATCH_ROWS = SpacesTokens.EXPANDED_ROWS + 1

/** A colour: the sheet's [Tile], round, filled with the preset. */
@Composable
private fun Swatch(
    chosen: Boolean,
    interactive: Boolean,
    fill: Brush,
    onClick: () -> Unit,
    content: @Composable () -> Unit = {},
) {
    Tile(
        chosen, interactive, Modifier.height(SpacesTokens.IconTile),
        shape = CircleShape, fill = fill, inset = (SpacesTokens.IconTile - SpacesTokens.Swatch) / 2,
        onClick = onClick, content = content,
    )
}

/** "None": a slash across the empty swatch. */
@Composable
private fun NoneSlash() {
    val ink = KoanTheme.colors.TextSecondary
    Canvas(Modifier.size(SpacesTokens.Swatch)) {
        val a = Offset(size.width * SLASH_IN, size.height * (1 - SLASH_IN))
        val b = Offset(size.width * (1 - SLASH_IN), size.height * SLASH_IN)
        drawLine(ink, a, b, SpacesTokens.Ring.toPx())
    }
}

private const val SLASH_IN = 0.28f
