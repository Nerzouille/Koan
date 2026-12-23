@file:Suppress("CyclomaticComplexMethod", "MaxLineLength", "EmptyElseBlock")

package dev.nerzouille.koan.ui.search

import dev.nerzouille.koan.ui.kit.KoanChip
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import dev.nerzouille.koan.search.Hit
import dev.nerzouille.koan.search.Scope
import dev.nerzouille.koan.search.SearchEngine
import dev.nerzouille.koan.search.Shortcut
import dev.nerzouille.koan.search.Source
import dev.nerzouille.koan.search.bareUrl
import dev.nerzouille.koan.search.displayHost
import dev.nerzouille.koan.search.parseQuery
import dev.nerzouille.koan.ui.icons.KoanIcons
import dev.nerzouille.koan.ui.icons.ZenIcon
import dev.nerzouille.koan.ui.kit.KoanDivider
import dev.nerzouille.koan.ui.overview.Favicon
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.SearchTokens

/** The Old sheet (beta.1's groups, kept to compare in dev builds): the "@" picker, or the result groups. */
@Composable
internal fun BoxScope.OldResults(
    field: SearchField,
    search: SearchState,
    engine: SearchEngine,
    shortcuts: List<Shortcut>,
    bottom: Dp,
    currentSpace: Int,
    actions: SearchActions,
    private: Boolean,
    copied: CopiedLink?,
) {
    val palette = KoanTheme.colors
    val parsed = parseQuery(field.typed, shortcuts)
    val results = search.results
    val suggestions = search.suggestions
    val shortcut = parsed.shortcut
    // The field's chip tapped: every engine, to switch.
    val choosing = field.choosingEngine
    val pickFor = if (choosing) "" else parsed.rest
    val pickable = (parsed.picking || choosing) && (
        shortcuts.any { pickMatch(pickFor, it.key, it.label) } || Scope.entries.any { pickMatch(pickFor, it.key, it.label) }
        )
    if (pickable) {
        Picker(
            pickFor, engine, shortcuts, actions,
            Modifier
                .align(Alignment.BottomCenter)
                .keyboardRoom()
                .padding(top = SearchTokens.StatusGap + SearchTokens.GroupGap, bottom = bottom),
        )
        return
    }
    val showing = !parsed.picking &&
        (private || copied != null || !results.isEmpty || suggestions.isNotEmpty() || (shortcut != null && parsed.rest.isNotEmpty()))
    if (!showing) return
    Column(
        Modifier
            .align(Alignment.BottomCenter)
            .keyboardRoom()
            .padding(top = SearchTokens.StatusGap, bottom = bottom + SearchTokens.GroupGap)
            .padding(horizontal = SearchTokens.Margin)
            // Starts at its bottom (the best results), scrolls up to the rest.
            .verticalScroll(rememberScrollState(), reverseScrolling = true)
            // Taps between groups land here, not on the "close" behind.
            .pointerInput(Unit) { detectTapGestures { } },
        verticalArrangement = Arrangement.spacedBy(SearchTokens.GroupGap, Alignment.Bottom),
    ) {
        // Top to bottom = furthest to closest to the thumb: history and bookmarks, then open
        // tabs, then the engine's suggestions right on the field.
        if (private) dev.nerzouille.koan.ui.privacy.PrivateSearchNotice()
        if (results.pages.isNotEmpty()) {
            val label = when {
                results.pages.all { it.source == Source.Bookmark } -> "Bookmarks"
                results.pages.any { it.source == Source.Bookmark } -> "History & bookmarks"
                else -> "History"
            }
            Group(label, KoanIcons.Reload) { results.pages.forEachIndexed { i, h -> if (i > 0) Divider(); HitRow(h, currentSpace, actions) } }
        }
        if (results.tabs.isNotEmpty()) Group(if (private) "Switch to private tab" else "Switch to tab", KoanIcons.Essentials) { results.tabs.forEachIndexed { i, h -> if (i > 0) Divider(); HitRow(h, currentSpace, actions) } }
        if (suggestions.isNotEmpty()) {
            Group(search.suggestionsFrom, null, favicon = search.suggestionsHome) {
                Row(
                    Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(start = SearchTokens.RowPadding, end = SearchTokens.RowPadding, bottom = SearchTokens.RowPadding),
                    horizontalArrangement = Arrangement.spacedBy(SearchTokens.ChipGap),
                ) {
                    suggestions.forEach { s ->
                        KoanChip(s, KoanIcons.Search) {
                            actions.search(shortcut?.searchUrl(s) ?: engine.searchUrl(s))
                        }
                    }
                }
            }
        }
        if (shortcut != null && parsed.rest.isNotEmpty()) {
            Group(null, null) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(SearchTokens.RowHeight)
                        .clickable { actions.search(shortcut.searchUrl(parsed.rest)) }
                        .padding(horizontal = SearchTokens.RowPadding),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Favicon(shortcut.home, SearchTokens.Favicon)
                    Spacer(Modifier.width(SearchTokens.RowPadding))
                    Text("Search ${shortcut.label} for “${parsed.rest}”", color = palette.TextPrimary, fontSize = SearchTokens.TitleSize, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
        // The first suggestion, right on the field: the link just copied (gone once you type).
        if (copied != null) Group(null, null) { CopiedLinkRow(copied, interactive = true, onOpen = actions.search) }
    }
}

@Composable
private fun Group(label: String?, icon: ImageVector?, favicon: String? = null, content: @Composable ColumnScope.() -> Unit) {
    val palette = KoanTheme.colors
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(SearchTokens.GroupRadius))
            .background(palette.Card),
    ) {
        if (label != null) {
            Row(Modifier.padding(start = SearchTokens.LabelPadding, top = SearchTokens.LabelPadding, bottom = SearchTokens.ChipGap / 2), verticalAlignment = Alignment.CenterVertically) {
                if (icon != null) {
                    Icon(icon, null, tint = palette.TextSecondary, modifier = Modifier.size(SearchTokens.ChipIcon))
                    Spacer(Modifier.width(SearchTokens.ChipGap / 2))
                }
                if (!favicon.isNullOrEmpty()) {
                    Favicon(favicon, SearchTokens.ChipIcon)
                    Spacer(Modifier.width(SearchTokens.ChipGap / 2))
                }
                Text(label, color = palette.TextSecondary, fontSize = SearchTokens.LabelSize, fontWeight = FontWeight.Medium)
            }
        }
        content()
    }
}

@Composable
private fun Divider() = KoanDivider(inset = SearchTokens.RowPadding * 2 + SearchTokens.Favicon, thickness = SearchTokens.ChipGap / 8)

/** A page: favicon, title and address; an open tab shows its space. */
@Composable
private fun HitRow(hit: Hit, currentSpace: Int, actions: SearchActions) {
    val palette = KoanTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .height(SearchTokens.RowHeight)
            .clickable { actions.open(hit) }
            .padding(horizontal = SearchTokens.RowPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Favicon(hit.url, SearchTokens.Favicon)
        Spacer(Modifier.width(SearchTokens.RowPadding))
        Column(Modifier.weight(1f)) {
            Text(hit.title.ifBlank { displayHost(hit.url) }, color = palette.TextPrimary, fontSize = SearchTokens.TitleSize, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(bareUrl(hit.url), color = palette.TextSecondary, fontSize = SearchTokens.UrlSize, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        // Its space only when it's another one than the space on screen.
        (hit.payload as? TabTarget)?.takeIf { it.spaceIndex != currentSpace }?.let { target ->
            Spacer(Modifier.width(SearchTokens.ChipGap))
            Row(
                Modifier
                    .clip(CircleShape)
                    .background(palette.GroupedRow)
                    .padding(horizontal = SearchTokens.ChipGap, vertical = SearchTokens.ChipGap / 2),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (!target.spaceIcon.isNullOrBlank()) {
                    ZenIcon(target.spaceIcon, SearchTokens.SpaceIcon, tint = palette.TextPrimary)
                    Spacer(Modifier.width(SearchTokens.ChipGap / 2))
                }
                Text(target.spaceName, color = palette.TextPrimary, fontSize = SearchTokens.UrlSize, maxLines = 1)
            }
        }
    }
}

