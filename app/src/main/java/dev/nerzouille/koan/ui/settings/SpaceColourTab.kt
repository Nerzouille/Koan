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
 * "None" and all of Zen's preset themes ([ZenPresets], arranged by [swatchOrder]: one tone family
 * per column), scrolling sideways; the chosen one ringed. As tall as the Icon tab (its chip row and grid) at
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
    val order = remember { swatchOrder() }
    val layout = remember(density) {
        val tile = with(density) { SpacesTokens.IconTile.toPx() }
        GlideLayout(
            order.size, COMPACT_SWATCH_ROWS, SWATCH_ROWS, tile,
            stepXPx = tile + with(density) { SpacesTokens.IconGap.toPx() },
            stepYPx = tile + with(density) { gap.toPx() },
        )
    }
    // Opens with the chosen preset in view, a column in from the edge.
    val columns = visibleColumns()
    val state = remember(ui.item.uuid) { GlideGridState(layout.openingAnchor(order.indexOf(if (chosen < 0) NONE else chosen), columns)) }
    GlideGrid(layout, state, progress, area) { i ->
        val at = order[i]
        when {
            at == GAP -> Unit
            at == NONE -> {
                val none = SolidColor(KoanTheme.colors.GroupedRow)
                Swatch(current.isEmpty(), interactive, none, { ui.onTheme(null) }) { NoneSlash() }
            }
            else -> {
                val preset = ZenPresets.all[at]
                val fill = preset.rgbs.map { Color(it or OPAQUE) }
                    .let { if (it.size == 1) SolidColor(it[0]) else Brush.linearGradient(it) }
                Swatch(at == chosen, interactive, fill, { ui.onTheme(SpaceTheme.of(preset)) })
            }
        }
    }
}

/** In [swatchOrder]: "None", and an empty cell. */
internal const val NONE = -1
internal const val GAP = -2

/**
 * The colour grid's order, filled column by column into [SWATCH_ROWS] rows (index in
 * [ZenPresets.all], or [NONE] / [GAP]). Zen's presets are three tiers (bright, pastel, dark) of
 * nine hues, each as one colour then as an analogous gradient, then nine greys. First "None" and
 * the greys, light to dark (the rest of that column empty); then one column per hue, in hue order:
 * pastel, bright, dark, then the same three as gradients. Full: every column one tone family,
 * every row one tier. Compact (3 rows: half a column) the same way: a hue's colours, then its
 * gradients, then the next hue. Neighbours look alike both ways at both heights. Pastel pairs with
 * bright as Zen lists them; dark, by hue rank (its hues differ a little).
 */
internal fun swatchOrder(): List<Int> {
    val bright = (0 until HUES).sortedBy { hueKey(ZenPresets.all[it].rgbs[0]) }
    val dark = (DARK until DARK + HUES).sortedBy { hueKey(ZenPresets.all[it].rgbs[0]) }
    val neutrals = listOf(NONE) + (GREYS until ZenPresets.all.size)
    return buildList {
        addAll(neutrals)
        repeat((SWATCH_ROWS - neutrals.size % SWATCH_ROWS) % SWATCH_ROWS) { add(GAP) }
        bright.forEachIndexed { rank, b ->
            val p = b + PASTEL
            val d = dark[rank]
            addAll(listOf(p, b, d, p + HUES, b + HUES, d + HUES))
        }
    }
}

/** A colour's hue in degrees, turned so the pinks (from 300°) come first and the purples last. */
private fun hueKey(rgb: Int): Float {
    val r = (rgb shr RED and BYTE) / MAX
    val g = (rgb shr GREEN and BYTE) / MAX
    val b = (rgb and BYTE) / MAX
    val max = maxOf(r, g, b)
    val d = max - minOf(r, g, b)
    val hue = when {
        d == 0f -> 0f
        max == r -> SECTOR * (((g - b) / d) % SECTORS)
        max == g -> SECTOR * ((b - r) / d + 2f)
        else -> SECTOR * ((r - g) / d + 4f)
    }
    return (hue + TURN + HUE_TURN) % TURN
}

// ZenPresets.all: each tier is HUES single colours then their HUES gradients.
private const val HUES = 9
private const val PASTEL = 2 * HUES
private const val DARK = 4 * HUES
private const val GREYS = 6 * HUES
private const val HUE_TURN = 60f
private const val RED = 16
private const val GREEN = 8
private const val BYTE = 0xFF
private const val MAX = 255f
private const val SECTOR = 60f
private const val SECTORS = 6f
private const val TURN = 360f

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
