package dev.nerzouille.koan.ui.landscape

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import dev.nerzouille.koan.search.displayHost
import dev.nerzouille.koan.ui.bar.BarIcon
import dev.nerzouille.koan.ui.bar.FindUi
import dev.nerzouille.koan.ui.bar.TabsButton
import dev.nerzouille.koan.ui.bar.holdPress
import dev.nerzouille.koan.ui.icons.KoanIcons
import dev.nerzouille.koan.ui.kit.KoanHaptics
import dev.nerzouille.koan.ui.theme.BarTokens
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.LandscapeTokens

/**
 * What the address pill shows of [url]: nothing on the [startPage], and nothing in a space with
 * [noTabs] open: the page is still another space's then.
 */
internal fun pillHost(url: String, startPage: Boolean, noTabs: Boolean): String =
    if (startPage || noTabs) "" else displayHost(url)

/**
 * Top tools: the address pill (182dp), the tab counter and ⋯ in a row when expanded; a search circle
 * over ⋯ when collapsed. One pill and one ⋯ for both: they change shape and place with
 * [SidebarState.open], in their layers.
 */
@Composable
internal fun Tools(
    state: SidebarState,
    host: String,
    tabCount: Int,
    onSearch: () -> Unit,
    onMore: () -> Unit,
    onTabs: () -> Unit,
    onSettings: () -> Unit,
    /** Find in page: it takes the tools' place. */
    find: FindUi? = null,
) {
    // The expanded height while moving: ⋯ then hangs over the list, which slides (SidebarState.listShift).
    val row = state.expanded || state.moving
    val height = if (row) BarTokens.IconTouch + LandscapeTokens.PillGap else BarTokens.IconTouch * 2
    Box(Modifier.padding(top = LandscapeTokens.TopGap).fillMaxWidth().height(height)) {
        PillPlaces(state)
        if (find != null && row) {
            FindTools(state, find)
            return@Box
        }
        SearchPill(state, host, onSearch, onTabs)
        if (row) {
            Box(
                Modifier.graphicsLayer {
                    // Once there is room for it.
                    val shown = part(state.open, LandscapeTokens.TABS_FROM, 1f)
                    alpha = shown
                    translationX = ToolsPlace.tabsX(state.open).toPx()
                },
            ) { TabsButton(tabCount, onTabs, onHold = null, tint = LocalSidebarInk.current.glyph) }
        }
        Box(
            Modifier.graphicsLayer {
                translationX = ToolsPlace.moreX(state.open).toPx()
                translationY = ToolsPlace.moreY(state.open).toPx()
            },
        ) {
            // The dock's own ⋯: a tap opens the menu, a long press Settings.
            BarIcon(
                KoanIcons.More, onClick = onMore, onHold = onSettings,
                tint = LocalSidebarInk.current.glyph, glyph = LandscapeTokens.Glyph, contentDescription = "More",
            )
        }
    }
}

/** Where the pill and the circle are at rest, for the search field growing out of them. */
@Composable
private fun PillPlaces(state: SidebarState) {
    fun place(open: Float) = Modifier
        .absoluteOffset(ToolsPlace.pillStart(open), (BarTokens.IconTouch - ToolsPlace.pillHeight(open)) / 2)
        .size(ToolsPlace.pillEnd(open) - ToolsPlace.pillStart(open), ToolsPlace.pillHeight(open))
    Spacer(place(1f).onPlaced { state.expandedPill = it })
    Spacer(place(0f).onPlaced { state.collapsedPill = it })
}

/**
 * The search circle that is also the address pill. Its shape is drawn by the search field from the
 * first frame that one moves ([SidebarState.search]), never twice. A long press opens the overview.
 */
@Composable
private fun SearchPill(state: SidebarState, host: String, onClick: () -> Unit, onHold: () -> Unit) {
    val view = LocalView.current
    val ink = LocalSidebarInk.current
    val touch = remember { MutableInteractionSource() }
    val row = state.expanded || state.moving
    val width = if (row) ToolsPlace.pillWidth else BarTokens.IconTouch
    Box(
        Modifier
            .size(width, BarTokens.IconTouch)
            .holdPress(enabled = true) {
                KoanHaptics.hold(view)
                onHold()
            }
            .clickable(touch, indication = null, onClick = onClick)
            .graphicsLayer {
                shape = PillShape(state.open)
                clip = true
            }
            .drawBehind { if (state.search() == 0f) drawRect(ink.field) }
            .indication(touch, LocalIndication.current),
        contentAlignment = Alignment.CenterStart,
    ) {
        if (!state.expanded || state.moving) {
            Box(
                Modifier.size(LandscapeTokens.IconSlot).graphicsLayer { alpha = 1f - part(state.open, 0f, LandscapeTokens.GLYPH_GONE) },
                contentAlignment = Alignment.Center,
            ) { Icon(KoanIcons.Search, "Search", tint = ink.hint, modifier = Modifier.size(LandscapeTokens.SearchGlyph)) }
        }
        if (row) {
            Box(
                Modifier.fillMaxWidth().padding(horizontal = BarTokens.FieldPadding).graphicsLayer {
                    alpha = part(state.open, LandscapeTokens.GLYPH_GONE, 1f)
                    // Centred in the pill as it is now.
                    val middle = (ToolsPlace.pillStart(state.open) + ToolsPlace.pillEnd(state.open)) / 2
                    translationX = (middle - ToolsPlace.pillWidth / 2).toPx()
                },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    host.ifEmpty { "Search or type URL" },
                    color = if (host.isEmpty()) ink.hint else KoanTheme.colors.TextPrimary,
                    fontSize = LandscapeTokens.PillTextSize, fontWeight = FontWeight.Medium,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
