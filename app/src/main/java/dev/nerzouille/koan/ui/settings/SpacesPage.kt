package dev.nerzouille.koan.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import dev.nerzouille.koan.ui.icons.KoanIcons
import dev.nerzouille.koan.ui.icons.ZenIcon
import dev.nerzouille.koan.ui.kit.ListReorder
import dev.nerzouille.koan.ui.kit.rememberRowReorder
import dev.nerzouille.koan.ui.kit.reorderDrag
import dev.nerzouille.koan.ui.kit.reorderLift
import dev.nerzouille.koan.ui.theme.KoanPalette
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.SettingsTokens
import dev.nerzouille.koan.ui.theme.SpaceColors

/**
 * One space as Settings › Spaces and its edit sheet show it. [gradient]: as Room stores it (ARGB
 * longs); [theme]: the whole theme JSON as Zen syncs it, if any ([dev.nerzouille.koan.data.SpaceTheme]).
 */
@Immutable
data class SpaceItem(
    val uuid: String,
    val name: String,
    val icon: String,
    val gradient: List<Long>,
    val zen: Boolean,
    val tabs: Int,
    val theme: String? = null,
) {
    /** The space's accent, pill and ink in [palette] (docs/DESIGN_SYSTEM.md "Space colours"). */
    fun colors(palette: KoanPalette) = SpaceColors.of(gradient.map { Color(it.toInt()) }, palette)
}

/** Settings › Spaces: the list and what it does. Editing happens on the space sheet (the caller's). */
@Immutable
class SpacesUi(
    val items: List<SpaceItem>,
    /** Makes a space ([SpaceIcons.newName]) and opens its sheet. */
    val onNew: () -> Unit,
    val onOpen: (uuid: String) -> Unit,
    /** Every space's uuid in its new order. */
    val onReorder: (List<String>) -> Unit,
)

/**
 * The space edit sheet (docs/DESIGN_SYSTEM.md "Edit sheet"): every change applies at once, no
 * Save. [spaces]: all of them, for the strip on top; [canDelete]: not the last space.
 */
@Immutable
class SpaceEditUi(
    val item: SpaceItem,
    val spaces: List<SpaceItem>,
    val canDelete: Boolean,
    /** The emoji last picked for a space icon, newest first (the Icon tab's "Recent"). */
    val recentEmoji: List<String>,
    /** The switcher on top: edit another space in the same sheet. */
    val onSwitch: (uuid: String) -> Unit,
    /** The name as typed; the caller keeps the old one while it's empty ([SpaceIcons.nameToSave]). */
    val onRename: (String) -> Unit,
    val onIcon: (String) -> Unit,
    /** One of Zen's presets as a Zen theme; null for "None" (no gradient, the default accent). */
    val onTheme: (dev.nerzouille.koan.data.SpaceTheme?) -> Unit,
    /** Asks first; Undo in the toast. */
    val onDelete: () -> Unit,
    /** The strip's "+": makes a space ([SpaceIcons.newName]) and edits it here; null: no "+". */
    val onNew: (() -> Unit)? = null,
)

/**
 * Settings › Spaces (docs/DESIGN_SYSTEM.md "Settings page"): every space in the phone's order
 * (the switcher's), Zen's and the phone's alike. Tap one for its sheet, hold and drag to reorder,
 * "New space" at the end.
 */
@Composable
internal fun SpacesPage(ui: SpacesUi, on: Boolean, onBack: () -> Unit) {
    SettingsPageFrame("Spaces", on, onBack) {
        SettingsSection("Switcher order")
        ReorderableSpaces(ui, on) { ui.onOpen(it.uuid) }
        SettingsDivider()
        SettingsRow(KoanIcons.Plus, "New space", on, onClick = ui.onNew)
        SettingsFootnote(
            "Hold a space and drag it to change the order. A space from Zen changes in Zen; its place here is the phone's own.",
        )
    }
}

/** Settings' row into Settings › Spaces (nothing when [ui] is null). */
@Composable
internal fun SpacesEntry(ui: SpacesUi?, on: Boolean, onOpen: () -> Unit) {
    if (ui == null) return
    SettingsRow(KoanIcons.Spaces, "Spaces", on, value = ui.items.size.toString(), chevron = true, onClick = onOpen)
    SettingsDivider()
}

@Composable
private fun ReorderableSpaces(ui: SpacesUi, on: Boolean, onOpen: (SpaceItem) -> Unit) {
    val palette = KoanTheme.colors
    val drag = rememberRowReorder()
    // Room's own list (its names and icons) in the dropped order until Room has that order too:
    // its writes in between never show (ListReorder.shown).
    val order = drag.shown(ui.items) { it.uuid }
    val keys = order.map { it.uuid }
    order.forEachIndexed { i, item ->
        key(item.uuid) {
            Column(
                Modifier
                    .reorderLift(drag, keys, item.uuid, SettingsTokens.RowRadius, { palette.Base })
                    .reorderDrag(drag, keys, item.uuid, enabled = on, onReorder = ui.onReorder),
            ) {
                key(drag.drops[item.uuid] ?: 0) {
                    SettingsRow(
                        null, item.name, on,
                        value = if (item.zen) "From Zen" else tabsLabel(item.tabs),
                        chevron = true,
                        leading = {
                            ZenIcon(item.icon.ifBlank { SpaceIcons.DEFAULT }, SettingsTokens.RowGlyph, tint = item.colors(palette).accent)
                        },
                        onClick = { onOpen(item) },
                    )
                }
                if (i < order.lastIndex) SettingsDivider()
            }
        }
    }
}

private fun tabsLabel(n: Int) = when (n) {
    0 -> "No tabs"
    1 -> "1 tab"
    else -> "$n tabs"
}
