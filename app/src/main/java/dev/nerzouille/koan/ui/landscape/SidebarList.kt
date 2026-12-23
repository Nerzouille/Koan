package dev.nerzouille.koan.ui.landscape

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.lerp
import dev.nerzouille.koan.ui.icons.KoanIcons
import dev.nerzouille.koan.ui.kit.KoanHaptics
import dev.nerzouille.koan.ui.kit.KoanIconButton
import dev.nerzouille.koan.ui.overview.CardModel
import dev.nerzouille.koan.ui.overview.DrawerRow
import dev.nerzouille.koan.ui.overview.SpaceModel
import dev.nerzouille.koan.ui.overview.rememberIcon
import dev.nerzouille.koan.ui.theme.BarTokens
import dev.nerzouille.koan.ui.theme.CardTokens
import dev.nerzouille.koan.ui.theme.DrawerTokens
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.LandscapeTokens
import dev.nerzouille.koan.ui.theme.Motion

/** The sidebar's scrolling list: Essentials (expanded), pinned tabs, tabs, New tab. */
@Composable
internal fun TabList(
    state: SidebarState,
    list: LazyListState,
    space: SpaceModel?,
    activeId: String?,
    onOpen: (String) -> Unit,
    onNewTab: () -> Unit,
    onCloseCurrent: () -> Unit,
    modifier: Modifier,
) {
    val pinned = space?.pinned.orEmpty().filterIsInstance<DrawerRow.Tab>().map { it.card }
    val tabs = space?.stack.orEmpty()
    val essentials = space?.essentials.orEmpty()
    val moving = state.moving
    // Scrolled past them, they come and go above the screen: the rows don't move for them.
    val above = remember(moving, essentials.size) {
        if (Snapshot.withoutReadObservation { list.firstVisibleItemIndex } == 0) essentialsHeight(essentials.size) else 0.dp
    }
    // While it sits higher than laid out, the list is that much taller: its last row reaches the edge.
    val shifted = modifier
        .graphicsLayer { translationY = state.listShift(moving, above).toPx() }
        .tallerBy(if (moving) (above - LandscapeTokens.StackedToolsExtra).coerceAtLeast(0.dp) else 0.dp)
    LazyColumn(shifted, list, contentPadding = PaddingValues(vertical = LandscapeTokens.ListGap)) {
        // Always an item, empty when collapsed: the list holds on to its first one, so Essentials
        // added before it would open above the screen.
        item(key = "essentials") {
            if (essentials.isNotEmpty() && (state.expanded || moving)) {
                Essentials(essentials, onOpen, Modifier.graphicsLayer { alpha = state.open })
            }
        }
        items(pinned, key = { "p:" + it.id }) { TabRow(state, it, it.id == activeId, onOpen, onCloseCurrent) }
        if (pinned.isNotEmpty()) {
            item(key = "pinned-line") { Box(Modifier.padding(vertical = LandscapeTokens.LineGap)) { Hairline() } }
        }
        items(tabs, key = { it.id }) { TabRow(state, it, it.active || it.id == activeId, onOpen, onCloseCurrent) }
        item(key = "new") { NewTabRow(state, onNewTab) }
    }
}

@Composable
private fun Essentials(cards: List<CardModel>, onOpen: (String) -> Unit, modifier: Modifier) {
    Column(
        modifier.padding(bottom = LandscapeTokens.EssentialsBottom),
        verticalArrangement = Arrangement.spacedBy(LandscapeTokens.EssentialRowGap),
    ) {
        cards.chunked(LandscapeTokens.ESSENTIAL_COLUMNS).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(DrawerTokens.EssentialGap)) {
                row.forEach { card -> Essential(card, Modifier.weight(1f)) { onOpen(card.id) } }
                repeat(LandscapeTokens.ESSENTIAL_COLUMNS - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/** [Essentials]' height for [count] of them. */
internal fun essentialsHeight(count: Int): Dp {
    if (count == 0) return 0.dp
    val rows = (count + LandscapeTokens.ESSENTIAL_COLUMNS - 1) / LandscapeTokens.ESSENTIAL_COLUMNS
    return LandscapeTokens.EssentialHeight * rows + LandscapeTokens.EssentialRowGap * (rows - 1) + LandscapeTokens.EssentialsBottom
}

/** An Essential's tile, the sidebar's only one. A dark icon in dark theme turns the tile itself light. */
@Composable
private fun Essential(card: CardModel, modifier: Modifier, onOpen: () -> Unit) {
    val palette = KoanTheme.colors
    val loaded = rememberIcon(card.url, card.icon.takeUnless { card.staticIcon })
    val light = !card.staticIcon && loaded.icon?.dark == true && palette.IconBacking.isSpecified
    Box(
        modifier
            .height(LandscapeTokens.EssentialHeight)
            .clip(RoundedCornerShape(LandscapeTokens.EssentialRadius))
            .background(LocalSidebarInk.current.tile)
            .then(if (light) Modifier.drawBehind { drawRect(palette.IconBacking, alpha = loaded.reveal.value) } else Modifier)
            .combinedClickable(onClick = onOpen),
        contentAlignment = Alignment.Center,
    ) { SidebarIcon(card, LandscapeTokens.EssentialIcon, { LandscapeTokens.EssentialIcon }, loaded, backing = false, exact = true) }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TabRow(state: SidebarState, card: CardModel, current: Boolean, onOpen: (String) -> Unit, onCloseCurrent: () -> Unit) {
    val palette = KoanTheme.colors
    val ink = LocalSidebarInk.current
    val view = LocalView.current
    var top by remember { mutableStateOf(0f) }
    // 1 = the current tab: a larger icon collapsed, the highlight expanded. Read in the layers.
    val selected = animateFloatAsState(if (current) 1f else 0f, Motion.Overview, label = "current tab")
    val shape = RoundedCornerShape(LandscapeTokens.RowRadius)
    Row(
        Modifier
            .fillMaxWidth()
            .height(DrawerTokens.PinnedRowHeight)
            .onGloballyPositioned { top = it.boundsInRoot().top }
            .clip(shape)
            .drawBehind { drawRect(ink.field, alpha = selected.value * state.open) }
            .combinedClickable(
                onClick = { onOpen(card.id) },
                onLongClick = {
                    KoanHaptics.hold(view)
                    state.previewRowTop = top
                    state.preview = card
                },
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(LandscapeTokens.IconSlot), contentAlignment = Alignment.Center) {
            SidebarIcon(card, LandscapeTokens.IconCurrent, { iconSize(state.open, selected.value) })
        }
        Text(
            card.title.ifBlank { card.url },
            color = palette.TextPrimary,
            fontSize = LandscapeTokens.TitleSize, fontWeight = if (current) FontWeight.Medium else FontWeight.Normal,
            maxLines = 1, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).clearOfPanel(state),
        )
        Box(Modifier.graphicsLayer { alpha = state.open }) {
            when {
                current && state.expanded -> KoanIconButton(
                    KoanIcons.Close, onCloseCurrent, BarTokens.IconTouch, CardTokens.CloseIcon, ink.close,
                    contentDescription = "Close tab",
                )
                card.pinned -> Icon(
                    KoanIcons.Pin, null, tint = ink.secondary,
                    modifier = Modifier.padding(end = DrawerTokens.PinnedPadding).size(DrawerTokens.PinnedGlyph),
                )
            }
        }
    }
}

/** A title starts at the end of the icon's slot, inside the collapsed panel's edge: collapsed, it waits past it. */
private fun Modifier.clearOfPanel(state: SidebarState) =
    graphicsLayer { translationX = BarTokens.RowPadding.toPx() * (1f - state.open) }

/** A row's icon now: 36dp collapsed (44 the current tab), 32 expanded; [selected] 0..1, [open] 0..1. */
internal fun iconSize(open: Float, selected: Float): Dp =
    lerp(lerp(LandscapeTokens.IconCollapsed, LandscapeTokens.IconCurrent, selected), LandscapeTokens.IconExpanded, open)

@Composable
private fun NewTabRow(state: SidebarState, onNewTab: () -> Unit) {
    val ink = LocalSidebarInk.current
    Row(
        Modifier
            .fillMaxWidth()
            .height(DrawerTokens.PinnedRowHeight)
            .clip(RoundedCornerShape(LandscapeTokens.RowRadius))
            .combinedClickable(onClick = onNewTab),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(LandscapeTokens.IconSlot), contentAlignment = Alignment.Center) {
            Icon(
                KoanIcons.Plus, "New tab", tint = ink.glyph,
                modifier = Modifier.size(LandscapeTokens.PlusGlyph),
            )
        }
        Text(
            "New tab",
            color = ink.secondary, fontSize = LandscapeTokens.TitleSize, maxLines = 1,
            modifier = Modifier.clearOfPanel(state),
        )
    }
}

/** A hairline at the list's edge, only while the list has something under it. */
@Composable
internal fun EdgeLine(shown: () -> Boolean, modifier: Modifier) {
    val alpha = animateFloatAsState(if (shown()) 1f else 0f, tween(LandscapeTokens.EDGE_LINE_MS), label = "edge line")
    Box(modifier.graphicsLayer { this.alpha = alpha.value }) { Hairline() }
}

@Composable
private fun Hairline() {
    Box(Modifier.fillMaxWidth().height(CardTokens.Hairline).background(LocalSidebarInk.current.line))
}
