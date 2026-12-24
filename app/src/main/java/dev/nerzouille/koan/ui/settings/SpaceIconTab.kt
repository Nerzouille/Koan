package dev.nerzouille.koan.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import dev.nerzouille.koan.ui.icons.KoanIcons
import dev.nerzouille.koan.ui.icons.ZenIcon
import dev.nerzouille.koan.ui.kit.KoanChip
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.SearchTokens
import dev.nerzouille.koan.ui.theme.SettingsTokens
import dev.nerzouille.koan.ui.theme.SheetTokens
import dev.nerzouille.koan.ui.theme.SpacesTokens

/**
 * The Icon tab (design 6c): a chip row ("Zen icons", Recent when there is any, the emoji
 * categories) over one grid that scrolls sideways, every item in it at both heights: 2 rows in
 * compact, 5 in full, each item gliding between the two as the sheet moves ([progress], see
 * [GlideGrid]). Zen icons: "+ Emoji" first (2 rows tall; opens Recent, else Smileys), then Zen's
 * 87 icons. A category: its emoji. Filled column by column; opens with the chosen one in view.
 */
@Composable
internal fun IconTab(ui: SpaceEditUi, interactive: Boolean, startLayer: String, rows: SheetRows, progress: () -> Float) {
    val emoji by rememberSpaceEmoji()
    var layer by rememberSaveable { mutableStateOf(startLayer) }
    val focus = LocalFocusManager.current
    val open: (String) -> Unit = { id ->
        focus.clearFocus()
        layer = id
    }
    val list = when (layer) {
        ZEN_ICONS -> SpaceIcons.all.map { SpaceIcons.address(it) }
        RECENT -> ui.recentEmoji
        else -> emoji[layer].orEmpty()
    }
    Column(verticalArrangement = Arrangement.spacedBy(SpacesTokens.IconGap)) {
        LayerChips(layer, ui.recentEmoji.isNotEmpty(), interactive, open)
        IconGrid(ui, interactive, layer, list, rows, progress) {
            open(if (ui.recentEmoji.isNotEmpty()) RECENT else SpaceEmoji.categories[0].id)
        }
    }
}

/** [list] (with "+ Emoji" first in the Zen icons layer) in 2 rows or 5, gliding between them. */
@Composable
private fun IconGrid(
    ui: SpaceEditUi,
    interactive: Boolean,
    layer: String,
    list: List<String>,
    rows: SheetRows,
    progress: () -> Float,
    onEmoji: () -> Unit,
) {
    // In the Zen icons layer, item 0 is "+ Emoji", as tall as compact.
    val lead = if (layer == ZEN_ICONS) 1 else 0
    val density = LocalDensity.current
    val layout = remember(layer, list, rows, density) {
        val tile = with(density) { SpacesTokens.IconTile.toPx() }
        val step = tile + with(density) { SpacesTokens.IconGap.toPx() }
        GlideLayout(
            list.size + lead, rows.compact, rows.full, tile, step, step,
            lead = if (lead == 1) rows.compact else 1,
        )
    }
    val chosen = list.indexOf(ui.item.icon).let { if (it < 0) -1 else it + lead }
    val columns = visibleColumns()
    val state = remember(ui.item.uuid, layer, list.isEmpty()) { GlideGridState(layout.openingAnchor(chosen, columns)) }
    GlideGrid(layout, state, progress, gridHeight(rows.full)) { i ->
        if (i == 0 && lead == 1) EmojiTile(ui, interactive, rows.compact, onEmoji) else Choice(ui, list[i - lead], interactive)
    }
}

/** "Zen icons", Recent (only when there is any), then the emoji categories; the chosen one ringed and kept in view. */
@Composable
private fun LayerChips(layer: String, hasRecent: Boolean, interactive: Boolean, open: (String) -> Unit) {
    val chips = rememberLazyListState()
    val ids = buildList {
        add(ZEN_ICONS)
        if (hasRecent) add(RECENT)
        SpaceEmoji.categories.forEach { add(it.id) }
    }
    LaunchedEffect(layer) {
        val at = ids.indexOf(layer).takeIf { it >= 0 } ?: return@LaunchedEffect
        val info = chips.layoutInfo
        val shown = info.visibleItemsInfo.firstOrNull { it.index == at }
        val whole = shown != null && shown.offset >= info.viewportStartOffset && shown.offset + shown.size <= info.viewportEndOffset
        if (!whole) chips.animateScrollToItem((at - 1).coerceAtLeast(0))
    }
    LazyRow(
        Modifier.fillMaxWidth().height(SearchTokens.ChipHeight),
        state = chips,
        horizontalArrangement = Arrangement.spacedBy(SpacesTokens.ChipGap),
    ) {
        item(key = ZEN_ICONS) {
            val on = layer == ZEN_ICONS
            KoanChip("Zen icons", if (on) null else KoanIcons.Back, selected = on, enabled = interactive) { open(ZEN_ICONS) }
        }
        if (hasRecent) item(key = RECENT) { KoanChip("Recent", null, selected = layer == RECENT, enabled = interactive) { open(RECENT) } }
        items(SpaceEmoji.categories, key = { it.id }) { c ->
            KoanChip(c.label, null, selected = layer == c.id, enabled = interactive) { open(c.id) }
        }
    }
}

/** "+ Emoji", as tall as compact's grid; the space's emoji instead of the + when it has one. */
@Composable
private fun EmojiTile(ui: SpaceEditUi, interactive: Boolean, rows: Int, onClick: () -> Unit) {
    val palette = KoanTheme.colors
    val chosen = SpaceIcons.isEmoji(ui.item.icon)
    Tile(chosen, interactive, Modifier.height(gridHeight(rows)), onClick = onClick) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (chosen) {
                ZenIcon(ui.item.icon, SheetTokens.TileGlyph, tint = palette.TextPrimary)
            } else {
                Icon(KoanIcons.Plus, null, tint = palette.TextPrimary, modifier = Modifier.size(SheetTokens.RowGlyph))
            }
            Text("Emoji", color = palette.TextPrimary, fontSize = SettingsTokens.RowSubtitleSize)
        }
    }
}

/** One icon or emoji; the chosen one ringed, a chosen Zen icon in the space's accent. */
@Composable
private fun Choice(ui: SpaceEditUi, icon: String, interactive: Boolean) {
    val palette = KoanTheme.colors
    val chosen = icon == ui.item.icon
    val tint = if (chosen && !SpaceIcons.isEmoji(icon)) ui.item.colors(palette).accent else palette.TextPrimary
    Tile(chosen, interactive, Modifier.height(SpacesTokens.IconTile), onClick = { ui.onIcon(icon) }) {
        ZenIcon(icon, SheetTokens.TileGlyph, tint = tint)
    }
}
