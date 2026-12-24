package dev.nerzouille.koan.ui.landscape

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.nerzouille.koan.ui.icons.KoanIcons
import dev.nerzouille.koan.ui.kit.KoanHaptics
import dev.nerzouille.koan.ui.kit.KoanIconButton
import dev.nerzouille.koan.ui.kit.ReorderAutoScroll
import dev.nerzouille.koan.ui.kit.RowPart
import dev.nerzouille.koan.ui.kit.RowReorder
import dev.nerzouille.koan.ui.kit.rememberRowReorder
import dev.nerzouille.koan.ui.kit.reorderDrag
import dev.nerzouille.koan.ui.kit.reorderLift
import dev.nerzouille.koan.ui.overview.CardModel
import dev.nerzouille.koan.ui.overview.DrawerRow
import dev.nerzouille.koan.ui.overview.SpaceModel
import dev.nerzouille.koan.ui.theme.BarTokens
import dev.nerzouille.koan.ui.theme.CardTokens
import dev.nerzouille.koan.ui.theme.DrawerTokens
import dev.nerzouille.koan.ui.theme.LandscapeTokens
import dev.nerzouille.koan.ui.theme.Motion

/**
 * One space's scrolling list, as in Zen: Essentials (expanded), pinned tabs, New tab, then the tabs,
 * newest first. The stack (stored, and the overview's) is oldest first: it is turned over here, for
 * the eye only, and back for [SidebarTabActions.onReorderTabs].
 */
@Composable
internal fun TabList(
    state: SidebarState,
    list: LazyListState,
    space: SpaceModel?,
    activeId: String?,
    /** The tab the space shows once it is the current one: its list starts there. */
    current: String?,
    onOpen: (String) -> Unit,
    onNewTab: () -> Unit,
    onCloseCurrent: () -> Unit,
    tabActions: SidebarTabActions,
    modifier: Modifier,
) {
    val pinned = space?.pinned.orEmpty().filterIsInstance<DrawerRow.Tab>().map { it.card }
    val essentials = space?.essentials.orEmpty()
    val moving = state.moving
    // Scrolled past them, they come and go above the screen: the rows don't move for them.
    val above = remember(moving, essentials.size) {
        if (Snapshot.withoutReadObservation { list.firstVisibleItemIndex } == 0) essentialsHeight(essentials.size) else 0.dp
    }
    // A pin opened on the phone has a card in the stack too: here its pinned row is enough.
    val tabs = space?.stack.orEmpty().filter { tab -> pinned.none { it.id == tab.id } }.asReversed()
    // Folders keep the pins where they are.
    val folders = space?.pinned.orEmpty().any { it is DrawerRow.Folder }
    val pins = rememberTabGroup(list, pinned, "p:", tabActions.onReorderPins.takeUnless { folders })
    val stack = rememberTabGroup(list, tabs, "", tabActions.onReorderTabs?.let { store -> { shown -> store(shown.reversed()) } })
    val leaving = rememberLeavingRows(list)
    val rows = leaving.shown(list, stack.cards, stack.prefix) { it.active || it.id == activeId }
    // While it sits higher than laid out, the list is that much taller: its last row reaches the edge.
    val higher = if (moving) (above - LandscapeTokens.StackedToolsExtra).coerceAtLeast(0.dp) else 0.dp
    // As the items below: the Essentials', the pins and their line, New tab, the tabs.
    val line = if (pinned.isEmpty()) emptyList() else listOf("line")
    // The rail has no New tab: its tabs get the height.
    val new = listOf("new").filterNot { state.rail }
    val items = listOf("essentials") + pins.cards.map { it.id } + line + new + rows.map { it.id }
    val shifted = modifier
        .startAtCurrent(list, ready = pinned.isNotEmpty() || rows.isNotEmpty(), row = items.indexOf(current))
        .graphicsLayer { translationY = state.listShift(moving, above).toPx() }
        .tallerBy(higher + leaving.underDp())
    LazyColumn(shifted, list, contentPadding = PaddingValues(vertical = LandscapeTokens.ListGap)) {
        // Always an item, empty when collapsed: the list holds on to its first one, so Essentials
        // added before it would open above the screen.
        item(key = "essentials") {
            if (essentials.isNotEmpty() && (state.expanded || moving)) {
                Essentials(essentials, onOpen, Modifier.graphicsLayer { alpha = state.open })
            }
        }
        items(pins.cards, key = { pins.prefix + it.id }) {
            TabRow(state, pins, it, it.id == activeId, onOpen, onCloseCurrent, tabActions)
        }
        if (pinned.isNotEmpty()) {
            item(key = "pinned-line") { Box(Modifier.padding(vertical = LandscapeTokens.LineGap)) { Hairline() } }
        }
        items(new, key = { it }) { NewTabRow(state, onNewTab) }
        itemsIndexed(rows, key = { _, card -> stack.prefix + card.id }) { i, card ->
            val gone = leaving.rows.firstOrNull { it.card.id == card.id }
            val follow = Modifier.followUp(leaving.above(rows, i))
            if (gone != null) {
                Box(follow) { ClosedRow(state, gone) }
            } else {
                // Not in a box: the lifted row's zIndex only counts among the list's own items.
                TabRow(state, stack, card, card.active || card.id == activeId, onOpen, onCloseCurrent, tabActions, follow)
            }
        }
    }
}

/** Rows that can trade places (Settings › Spaces' reorder): the pins, or the tabs. [onReorder] null: they can't. */
private class TabGroup(
    val cards: List<CardModel>,
    /** Of its rows' keys in the list. */
    val prefix: String,
    val drag: RowReorder,
    val onReorder: ((List<String>) -> Unit)?,
) {
    val ids = cards.map { it.id }
}

@Composable
private fun rememberTabGroup(list: LazyListState, cards: List<CardModel>, prefix: String, onReorder: ((List<String>) -> Unit)?): TabGroup {
    val drag = rememberRowReorder()
    val group = TabGroup(drag.shown(cards) { it.id }, prefix, drag) { ids ->
        // Where it is: the list would follow its first row to that row's new place.
        list.requestScrollToItem(list.firstVisibleItemIndex, list.firstVisibleItemScrollOffset)
        onReorder?.invoke(ids)
    }.takeIf { onReorder != null } ?: TabGroup(cards, prefix, drag, null)
    ReorderAutoScroll(drag, list) {
        val key = group.ids.getOrNull(drag.from)?.let { prefix + it }
        list.layoutInfo.visibleItemsInfo.firstOrNull { it.key == key }?.offset?.toFloat()
    }
    return group
}

/** The row's shape: as wide as the panel has room for now, never cut by its edge. */
internal fun Modifier.clipToPanel(state: SidebarState) = graphicsLayer {
    clip = true
    shape = RowPart(state.rowWidth().toPx(), LandscapeTokens.RowRadius.toPx())
}

/** A tab: tap opens it, hold and drag moves it, hold and let go shows its card (HeldTabCard). */
@Composable
private fun TabRow(
    state: SidebarState,
    group: TabGroup,
    card: CardModel,
    current: Boolean,
    onOpen: (String) -> Unit,
    onCloseCurrent: () -> Unit,
    tabActions: SidebarTabActions,
    modifier: Modifier = Modifier,
) {
    val ink = LocalSidebarInk.current
    var top by remember { mutableStateOf(0f) }
    // 1 = the current tab: a larger icon collapsed, the highlight expanded. Read in the layers.
    val selected = animateFloatAsState(if (current) 1f else 0f, Motion.Overview, label = "current tab")
    val hold = {
        state.heldRowTop = top
        state.held = card
    }
    val view = LocalView.current
    val close = { if (current) onCloseCurrent() else tabActions.run(card, TabAction.Close) }
    val tap = { if (!state.tapCloses(card, current, view, close)) onOpen(card.id) }
    val armed = animateFloatAsState(if (current && state.armed == card.id) 1f else 0f, Motion.Fade, label = "close")
    val closes = state.inDrawer && !card.pinned
    // Back with Undo: a row like the others.
    LaunchedEffect(Unit) { state.swiped -= card.id }
    Row(
        modifier
            .swipeToClose(closes, toRight = !state.onRight) {
                state.swiped += card.id
                close()
            }
            .onGloballyPositioned { top = it.boundsInRoot().top }
            .reorderLift(group.drag, group.ids, card.id, LandscapeTokens.RowRadius, state.panel, state::rowWidth)
            .fillMaxWidth()
            .height(DrawerTokens.PinnedRowHeight)
            .clipToPanel(state)
            .drawBehind { drawRect(ink.field, alpha = selected.value * state.open) }
            .clickable(onClick = tap)
            .semantics {
                onLongClick("Tab options") {
                    hold()
                    true
                }
            }
            .reorderDrag(group.drag, group.ids, card.id, enabled = true, onHold = hold, fixed = group.onReorder == null) {
                group.onReorder?.invoke(it)
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RowContent(state, card, current, { selected.value }, armed = { armed.value }) {
            when {
                closes -> RowButton(KoanIcons.Close, "Close tab", ink.close, close)
                current && state.expanded -> RowButton(KoanIcons.Close, "Close tab", ink.close, onCloseCurrent)
                card.pinned -> PinMark(card, tabActions)
            }
        }
    }
}

@Composable
private fun RowButton(icon: ImageVector, label: String, tint: Color, onClick: () -> Unit) =
    KoanIconButton(icon, onClick, BarTokens.IconTouch, LandscapeTokens.RowGlyph, tint, contentDescription = label)

/** A phone's pin: tap to unpin. Zen's are Zen's to unpin: a mark only, in the same place. */
@Composable
private fun PinMark(card: CardModel, tabActions: SidebarTabActions) {
    val tint = LocalSidebarInk.current.secondary
    if (TabAction.Unpin in tabActions.of(card)) {
        RowButton(KoanIcons.Pin, "Unpin", tint) { tabActions.run(card, TabAction.Unpin) }
    } else {
        Box(Modifier.size(BarTokens.IconTouch), contentAlignment = Alignment.Center) {
            Icon(KoanIcons.Pin, null, tint = tint, modifier = Modifier.size(LandscapeTokens.RowGlyph))
        }
    }
}

@Composable
private fun NewTabRow(state: SidebarState, onNewTab: () -> Unit) {
    val ink = LocalSidebarInk.current
    Row(
        Modifier
            .fillMaxWidth()
            .height(DrawerTokens.PinnedRowHeight)
            .clipToPanel(state)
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
