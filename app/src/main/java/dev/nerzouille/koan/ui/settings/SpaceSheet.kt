package dev.nerzouille.koan.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imeAnimationTarget
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.nerzouille.koan.ui.kit.KoanField
import dev.nerzouille.koan.ui.sheet.Detent
import dev.nerzouille.koan.ui.sheet.LocalOverlayArea
import dev.nerzouille.koan.ui.sheet.SheetGroup
import dev.nerzouille.koan.ui.sheet.SheetPageScope
import dev.nerzouille.koan.ui.sheet.SheetRow
import dev.nerzouille.koan.ui.sheet.SheetState
import dev.nerzouille.koan.ui.sheet.across
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.SearchTokens
import dev.nerzouille.koan.ui.theme.SettingsTokens
import dev.nerzouille.koan.ui.theme.SheetTokens
import dev.nerzouille.koan.ui.theme.SpacesTokens

/** The sheet's two tabs. */
private enum class SpaceTab { Icon, Colour }

/** The Icon tab's Zen icons layer; any other layer is an emoji category's id or [RECENT]. */
internal const val ZEN_ICONS = "icons"
internal const val RECENT = "recent"

/** A grid of [rows] tiles, gaps between. */
internal fun gridHeight(rows: Int): Dp = SpacesTokens.IconTile * rows + SpacesTokens.IconGap * (rows - 1)

/** How many whole tile columns the sheet's width shows (less one: the last is often cut). */
@Composable
internal fun visibleColumns(): Int {
    val density = LocalDensity.current
    val sheet = LocalOverlayArea.current.across(LocalWindowInfo.current.containerSize.width, SheetTokens.SideMaxWidth, density).second
    val width = sheet - with(density) { (SheetTokens.Padding * 2).roundToPx() }
    return (width / with(density) { (SpacesTokens.IconTile + SpacesTokens.IconGap).toPx() }).toInt() - 1
}

/** The icon grid's rows at the sheet's two heights (the colours have one more in the same place). */
@Immutable
internal data class SheetRows(val compact: Int, val full: Int)

/** In landscape the sheet has one height, all of it above the gesture bar, "Delete space" included. */
@Composable
internal fun sheetRows(): SheetRows =
    if (LocalOverlayArea.current == null) SheetRows(SpacesTokens.ICON_ROWS, SpacesTokens.EXPANDED_ROWS)
    else SheetRows(SpacesTokens.WIDE_ROWS, SpacesTokens.WIDE_ROWS)

/** The chip row over both tabs' grids, with its gap. */
internal val ChipBand: Dp get() = SearchTokens.ChipHeight + SpacesTokens.IconGap

/**
 * The space edit sheet (docs/DESIGN_SYSTEM.md "Edit sheet", designs 2B and 6c): the dock's space
 * switcher on top (glide or tap to edit another space here), the name, Icon | Colour, Delete. Two
 * heights, the same for both tabs: compact (2 rows of tiles) and full (pulled up:
 * [SpacesTokens.EXPANDED_ROWS] rows), every item in the grid at both: as the sheet is pulled,
 * each one glides from its compact place to its full one (GlideGrid); Delete stays under the
 * grid. Landscape has one height ([sheetRows]). The keyboard takes the sheet to compact, in step with its slide, and it stays there;
 * pulling the sheet up closes the keyboard. A Zen space only says where it changes. Every change applies at once.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SpaceSheetContent(
    ui: SpaceEditUi,
    page: SheetPageScope,
    sheet: SheetState? = null,
    startOnColour: Boolean = false,
    startLayer: String = ZEN_ICONS,
) {
    val item = ui.item
    val interactive = page.interactive
    val density = LocalDensity.current
    val rows = sheetRows()
    if (sheet != null) {
        // Read by the sheet when it measures this content (see SheetState.expandPx).
        sheet.expandPx = if (item.zen) {
            0f
        } else {
            with(density) { (gridHeight(rows.full) - gridHeight(rows.compact)).toPx() }
        }
        KeyboardHeight(sheet)
    }
    // Where the sheet is between its two heights: 0 compact, 1 full (all of the content showing).
    val hidden: () -> Float = if (sheet == null) NONE_HIDDEN else sheet::hiddenPx
    val progress: () -> Float = remember(sheet) {
        { if (sheet == null || sheet.expandPx <= 0f) 1f else 1f - sheet.hiddenPx / sheet.expandPx }
    }
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = SheetTokens.Padding)
            .padding(bottom = SheetTokens.Padding),
        verticalArrangement = Arrangement.spacedBy(SheetTokens.Gap),
    ) {
        SheetSpaceSwitcher(ui, interactive)
        if (item.zen) {
            Text(
                "From Zen: change its name, icon and colour in Zen on your computer. Its place in the list is the phone's own.",
                color = KoanTheme.colors.TextSecondary,
                fontSize = SheetTokens.RowTrailingSize,
                modifier = Modifier.padding(horizontal = SheetTokens.RowPadding, vertical = SheetTokens.Gap),
            )
            return@Column
        }
        NameField(ui, interactive)
        var tab by rememberSaveable { mutableStateOf(if (startOnColour) SpaceTab.Colour else SpaceTab.Icon) }
        Segmented(SpaceTab.entries.map { it to it.name }, tab, interactive) { tab = it }
        when (tab) {
            SpaceTab.Icon -> IconTab(ui, interactive, startLayer, rows, progress)
            SpaceTab.Colour -> ColourTab(ui, interactive, rows, progress)
        }
        if (ui.canDelete) {
            // Right under the grid's visible part: it follows the sheet's edge as rows are revealed.
            SheetGroup(Modifier.graphicsLayer { translationY = -hidden() }) {
                SheetRow(null, "Delete space", interactive, titleColor = KoanTheme.colors.Destructive, onClick = ui.onDelete)
            }
        }
    }
}

private val NONE_HIDDEN: () -> Float = { 0f }

/**
 * The keyboard: as it slides in over a full sheet, the sheet goes compact frame by frame with it
 * (the IME inset animation), and stays compact when it goes. Pulled up to full while it's up: the
 * keyboard closes.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun KeyboardHeight(sheet: SheetState) {
    val density = LocalDensity.current
    val ime = WindowInsets.ime
    val imeTarget = WindowInsets.imeAnimationTarget
    val navBar = WindowInsets.navigationBars
    LaunchedEffect(sheet) {
        var lastTarget = 0
        var following = false
        snapshotFlow { ime.getBottom(density) to imeTarget.getBottom(density) }.collect { (now, target) ->
            // The keyboard starts coming up over a full sheet: the sheet's height follows its
            // slide (read as it's drawn, in the same frame as the lift), down to compact.
            if (target > 0 && lastTarget == 0 && sheet.detent == Detent.Full) {
                following = true
                // Above the navigation bar, as the lift counts it (KoanSheet): both start together.
                sheet.follow(Detent.Compact) {
                    val bar = navBar.getBottom(density)
                    val to = imeTarget.getBottom(density) - bar
                    if (to > 0) (ime.getBottom(density) - bar).toFloat() / to else 1f
                }
            }
            lastTarget = target
            // Arrived, or the keyboard went away again: the sheet settles on compact.
            if (following && (now >= target || target == 0)) {
                following = false
                sheet.animateTo(Detent.Compact)
            }
        }
    }
    val up by rememberUpdatedState(WindowInsets.isImeVisible)
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    // Only on a change of detent: the keyboard coming up over a full sheet isn't a pull up.
    LaunchedEffect(sheet.detent) {
        if (sheet.detent == Detent.Full && up) {
            focus.clearFocus()
            keyboard?.hide()
        }
    }
}

/** The name, as Settings' fields (no label: the switcher says which space). An empty name keeps the old one. */
@Composable
private fun NameField(ui: SpaceEditUi, interactive: Boolean) {
    val item = ui.item
    val focus = LocalFocusManager.current
    var name by rememberSaveable(item.uuid) { mutableStateOf(item.name) }
    val original = rememberSaveable(item.uuid) { item.name }
    Column {
        KoanField(
            name,
            {
                if (interactive) {
                    name = it
                    ui.onRename(SpaceIcons.nameToSave(it, original))
                }
            },
            original,
            Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { focus.clearFocus() }),
        )
        if (name.isBlank()) {
            Text(
                "A space needs a name: it stays “$original”.",
                color = KoanTheme.colors.TextSecondary,
                fontSize = SettingsTokens.RowSubtitleSize,
                modifier = Modifier.padding(start = SheetTokens.RowPadding, top = SettingsTokens.FieldLabelGap),
            )
        }
    }
}

/**
 * One choice in the sheet's grids (an icon, an emoji, a colour): a [fill]ed [shape] in a 46dp tile,
 * the chosen one inside the picker ring.
 */
@Composable
internal fun Tile(
    chosen: Boolean,
    interactive: Boolean,
    modifier: Modifier,
    shape: Shape = RoundedCornerShape(SpacesTokens.IconTileRadius),
    fill: Brush = SolidColor(KoanTheme.colors.GroupedRow),
    inset: Dp = 0.dp,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    val palette = KoanTheme.colors
    Box(
        modifier
            .width(SpacesTokens.IconTile)
            .then(if (chosen) Modifier.border(SpacesTokens.Ring, palette.TextPrimary, shape) else Modifier)
            .padding(maxOf(inset, if (chosen) SpacesTokens.Ring + SpacesTokens.RingGap else 0.dp))
            .clip(shape)
            .background(fill)
            .clickable(enabled = interactive, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { content() }
}
