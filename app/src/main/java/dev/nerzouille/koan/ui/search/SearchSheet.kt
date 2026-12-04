package dev.nerzouille.koan.ui.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import dev.nerzouille.koan.search.Hit
import dev.nerzouille.koan.search.Scope
import dev.nerzouille.koan.search.SearchEngine
import dev.nerzouille.koan.search.Shortcut
import dev.nerzouille.koan.ui.icons.KoanIcons
import dev.nerzouille.koan.ui.kit.rememberPresence
import dev.nerzouille.koan.ui.overview.Favicon
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.Motion
import dev.nerzouille.koan.ui.theme.SearchTokens
import dev.nerzouille.koan.ui.topSafe

/** An open tab a result switches to: where it lives. */
@Immutable
class TabTarget(val spaceIndex: Int, val tabId: String, val spaceName: String, val spaceIcon: String?)

/** What the sheet does when something is picked. */
@Immutable
class SearchActions(
    /** A page: an open tab is switched to, anything else loads. */
    val open: (Hit) -> Unit,
    /** A search (a suggestion, "Search Wikipedia for…"): the url to load. */
    val search: (String) -> Unit,
    /** The "@" picker chose an engine or a scope: the field's new text ("@wiki "). */
    val pick: (String) -> Unit,
    val cancel: () -> Unit,
    /** A suggestion's arrow: the field's new text (the suggestion, "@yt " kept), to go on typing. */
    val fill: (String) -> Unit = pick,
)

/**
 * The search sheet above the address field while typing (design 7a): the page dims behind it,
 * the results are laid out bottom-up from the field (the best match right above it, less relevant
 * groups further up), capped below the status bar (it scrolls inside). "@" shows the engines and
 * scopes instead (7d). A tap outside the results closes it. [bottom]: the dock's height; the
 * keyboard and navigation bar are added in layout ([keyboardRoom]). [open]: the address field is being edited; the dim fades in and out with it, whether
 * or not there is anything to show yet.
 */
@Composable
fun SearchSheet(
    open: Boolean,
    field: SearchField,
    search: SearchState,
    engine: SearchEngine,
    shortcuts: List<Shortcut>,
    bottom: Dp,
    currentSpace: Int,
    actions: SearchActions,
    modifier: Modifier = Modifier,
    /** Private: the notice first, bookmarks and private tabs only. */
    private: Boolean = false,
    /** A link just copied: offered first (right on the field) until something is typed. */
    copied: CopiedLink? = null,
    /** Old (beta.1's groups) or New (the card stack): see [SearchLab]. */
    style: SearchSheetStyle = SearchSheetStyle.New,
    /** The page's pixels for the blurred backdrop (New); null on the start page. */
    grab: (suspend () -> android.graphics.Bitmap?)? = null,
    /** The page runs under the status bar ("Hide status bar"). */
    toTop: Boolean = false,
    /** New: 0 … 1, the cards fade out before the "@" picker comes in ([PickerMorph]). Read in a layer. */
    pick: () -> Float = { 0f },
) {
    val fade = rememberPresence(open, Motion.SearchScrim)
    if (!fade.composed) return
    val palette = KoanTheme.colors
    val cards = style == SearchSheetStyle.New
    if (cards) SearchBackdrop(open, { fade.progress }, grab, toTop)
    Box(
        modifier
            .fillMaxSize()
            .then(if (cards) Modifier else Modifier.drawBehind { drawRect(palette.SheetScrim, alpha = fade.progress) })
            .then(if (open) Modifier.pointerInput(Unit) { detectTapGestures { actions.cancel() } } else Modifier),
    ) {
        // Closing: what was showing (the "@" picker too) fades out with the dim, untouchable.
        // Opening: nothing from the last editing, until the field has started on this one.
        if (if (open) field.current else fade.composed) {
            Box(
                Modifier
                    .matchParentSize()
                    .graphicsLayer { alpha = if (open) 1f else fade.progress }
                    .then(if (open) Modifier else Modifier.pointerInput(Unit) { swallowTouches() }),
            ) {
                val link = copied?.takeIf { !field.edited }
                if (cards) {
                    CardStack(field, search, engine, shortcuts, currentSpace, actions, private, link, pick)
                } else {
                    OldResults(field, search, engine, shortcuts, bottom, currentSpace, actions, private, link)
                }
            }
        }
        // Dev builds: Old / New, live.
        if (open && SearchLab.available) LabChip(Modifier.align(Alignment.TopEnd))
    }
}

/** Every touch stops here (the results fading out can't be tapped). */
private suspend fun androidx.compose.ui.input.pointer.PointerInputScope.swallowTouches() {
    awaitPointerEventScope {
        while (true) awaitPointerEvent(androidx.compose.ui.input.pointer.PointerEventPass.Initial).changes.forEach { it.consume() }
    }
}

@Composable
internal fun Chip(text: String, icon: ImageVector?, onClick: () -> Unit) {
    val palette = KoanTheme.colors
    Row(
        Modifier
            .height(SearchTokens.ChipHeight)
            .clip(CircleShape)
            .background(palette.GroupedRow)
            .clickable(onClick = onClick)
            .padding(horizontal = SearchTokens.RowPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, null, tint = palette.TextSecondary, modifier = Modifier.size(SearchTokens.ChipIcon))
            Spacer(Modifier.width(SearchTokens.ChipGap / 2))
        }
        Text(text, color = palette.TextPrimary, fontSize = SearchTokens.ChipTextSize, fontWeight = FontWeight.Medium, maxLines = 1)
    }
}

/** One engine in the picker: its icon, name and @key. [hidden]: only its text shows (on its way to the top hit). */
@Composable
private fun EngineTile(s: Shortcut, engine: SearchEngine, hidden: Boolean, slots: PickerSlots?, modifier: Modifier, onPick: () -> Unit) {
    val palette = KoanTheme.colors
    Row(
        modifier
            .height(SearchTokens.TileHeight)
            .then(if (slots != null) Modifier.onPlaced { slots.tiles[s.key] = it } else Modifier)
            .clip(RoundedCornerShape(SearchTokens.GroupRadius))
            .background(if (hidden) androidx.compose.ui.graphics.Color.Transparent else palette.GroupedRow)
            .clickable(onClick = onPick)
            .padding(horizontal = SearchTokens.RowPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Favicon(s.home, SearchTokens.Favicon, modifier = Modifier.graphicsLayer { alpha = if (hidden) 0f else 1f })
        Spacer(Modifier.width(SearchTokens.RowPadding))
        Column {
            Text(s.label, color = palette.TextPrimary, fontSize = SearchTokens.TitleSize, fontWeight = FontWeight.Medium, maxLines = 1)
            Text(
                "@${s.key}" + if (s.isDefault(engine)) " · default" else "",
                color = palette.TextSecondary, fontSize = SearchTokens.UrlSize, maxLines = 1,
            )
        }
    }
}

/**
 * "@" typed (design 7d): the engines to search once, and where to search in Koan. [surface]: its
 * own rounded panel (Old); without, only the content, FieldGap from the edges, on the New sheet's
 * grown tray ([SearchPicker]), the labels further in, clear of the tray's corners.
 */
@Composable
internal fun Picker(
    typed: String,
    engine: SearchEngine,
    shortcuts: List<Shortcut>,
    actions: SearchActions,
    modifier: Modifier,
    surface: Boolean = true,
    /** This engine's tile shows only its text: its background and icon are on their way to the top hit. */
    hidden: String? = null,
    /** Where the engine tiles are ([SearchPicker]'s tile on its way to the top hit). */
    slots: PickerSlots? = null,
) {
    val palette = KoanTheme.colors
    val engines = shortcuts.filter { pickMatch(typed, it.key, it.label) }
    val scopes = Scope.entries.filter { pickMatch(typed, it.key, it.label) }
    val labelInset = if (surface) Modifier else Modifier.padding(horizontal = SearchTokens.PickerPadding - FieldLayout.Gap)
    Column(
        modifier
            .fillMaxWidth()
            .then(
                if (surface) {
                    Modifier
                        .clip(RoundedCornerShape(topStart = SearchTokens.PickerRadius, topEnd = SearchTokens.PickerRadius))
                        .background(palette.Dock)
                } else {
                    Modifier
                },
            )
            // Taps inside the picker never reach the dim area's "close".
            .pointerInput(Unit) { detectTapGestures { } }
            .then(
                if (surface) {
                    Modifier.padding(SearchTokens.PickerPadding)
                } else {
                    Modifier.padding(start = FieldLayout.Gap, end = FieldLayout.Gap, top = FieldLayout.Gap)
                },
            ),
        verticalArrangement = Arrangement.spacedBy(if (surface) SearchTokens.ChipGap else FieldLayout.Gap),
    ) {
        if (engines.isNotEmpty()) {
            Text(
                "Search with",
                color = palette.TextSecondary,
                fontSize = SearchTokens.LabelSize,
                fontWeight = FontWeight.Medium,
                modifier = labelInset,
            )
            engines.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(SearchTokens.ChipGap)) {
                    pair.forEach { s ->
                        EngineTile(s, engine, hidden == s.key, slots, Modifier.weight(1f)) { actions.pick("@${s.key} ") }
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
        if (scopes.isNotEmpty()) {
            Text(
                "Search in",
                color = palette.TextSecondary,
                fontSize = SearchTokens.LabelSize,
                fontWeight = FontWeight.Medium,
                modifier = labelInset.padding(top = SearchTokens.ChipGap),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(SearchTokens.ChipGap)) {
                scopes.forEach { scope ->
                    Chip(scope.label, when (scope) { Scope.Tabs -> KoanIcons.Essentials; Scope.History -> KoanIcons.Reload; Scope.Bookmarks -> KoanIcons.Star }) {
                        actions.pick("@${scope.key} ")
                    }
                }
            }
        }
    }
}

/** "@wi" picks Wikipedia: what's typed after "@" starts its key or its name. */
internal fun pickMatch(typed: String, key: String, label: String) =
    typed.isEmpty() || key.startsWith(typed, ignoreCase = true) || label.startsWith(typed, ignoreCase = true)

/**
 * Keeps clear of the keyboard and navigation bar (bottom) and the status bar or camera (top), in
 * layout: the keyboard's inset animates every frame and is never read in composition.
 */
@Composable
internal fun Modifier.keyboardRoom(): Modifier = this
    .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime).only(WindowInsetsSides.Bottom))
    .windowInsetsPadding(WindowInsets.topSafe)
