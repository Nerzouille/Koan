package dev.nerzouille.koan.ui.landscape

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.semantics
import dev.nerzouille.koan.ui.kit.ReorderAutoScroll
import dev.nerzouille.koan.ui.kit.RowReorder
import dev.nerzouille.koan.ui.kit.rememberRowReorder
import dev.nerzouille.koan.ui.kit.reorderDrag
import dev.nerzouille.koan.ui.kit.reorderLift
import androidx.compose.ui.unit.lerp
import dev.nerzouille.koan.ui.icons.KoanIcons
import dev.nerzouille.koan.ui.kit.KoanIconButton
import dev.nerzouille.koan.ui.overview.CardModel
import dev.nerzouille.koan.ui.overview.DrawerRow
import dev.nerzouille.koan.ui.overview.SpaceModel
import dev.nerzouille.koan.ui.theme.BarTokens
import dev.nerzouille.koan.ui.theme.CardTokens
import dev.nerzouille.koan.ui.theme.DrawerTokens
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.LandscapeTokens
import dev.nerzouille.koan.ui.theme.Motion

/** One space's scrolling list: Essentials (expanded), pinned tabs, tabs, New tab. */
@Composable
internal fun TabList(
    state: SidebarState,
    list: LazyListState,
    space: SpaceModel?,
    activeId: String?,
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
    // While it sits higher than laid out, the list is that much taller: its last row reaches the edge.
    val shifted = modifier
        .graphicsLayer { translationY = state.listShift(moving, above).toPx() }
        .tallerBy(if (moving) (above - LandscapeTokens.StackedToolsExtra).coerceAtLeast(0.dp) else 0.dp)
    // A pin opened on the phone has a card in the stack too: here its pinned row is enough.
    val tabs = space?.stack.orEmpty().filter { tab -> pinned.none { it.id == tab.id } }
    // Folders keep the pins where they are.
    val folders = space?.pinned.orEmpty().any { it is DrawerRow.Folder }
    val pins = rememberTabGroup(list, pinned, "p:", tabActions.onReorderPins.takeUnless { folders })
    val stack = rememberTabGroup(list, tabs, "", tabActions.onReorderTabs)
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
        items(stack.cards, key = { stack.prefix + it.id }) {
            TabRow(state, stack, it, it.active || it.id == activeId, onOpen, onCloseCurrent, tabActions)
        }
        item(key = "new") { NewTabRow(state, onNewTab) }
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
) {
    val ink = LocalSidebarInk.current
    var top by remember { mutableStateOf(0f) }
    // 1 = the current tab: a larger icon collapsed, the highlight expanded. Read in the layers.
    val selected = animateFloatAsState(if (current) 1f else 0f, Motion.Overview, label = "current tab")
    val hold = {
        state.heldRowTop = top
        state.held = card
    }
    Row(
        Modifier
            .onGloballyPositioned { top = it.boundsInRoot().top }
            .reorderLift(group.drag, group.ids, card.id, LandscapeTokens.RowRadius, state.panel)
            .fillMaxWidth()
            .height(DrawerTokens.PinnedRowHeight)
            .clip(RoundedCornerShape(LandscapeTokens.RowRadius))
            .drawBehind { drawRect(ink.field, alpha = selected.value * state.open) }
            .clickable { onOpen(card.id) }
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
        Box(Modifier.size(LandscapeTokens.IconSlot), contentAlignment = Alignment.Center) {
            SidebarIcon(card, LandscapeTokens.IconCurrent, { iconSize(state.open, selected.value) })
        }
        Text(
            card.title.ifBlank { card.url },
            color = KoanTheme.colors.TextPrimary,
            fontSize = LandscapeTokens.TitleSize, fontWeight = if (current) FontWeight.Medium else FontWeight.Normal,
            maxLines = 1, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).clearOfPanel(state),
        )
        Box(Modifier.graphicsLayer { alpha = state.open }) {
            when {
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

/** A title starts at the end of the icon's slot, inside the collapsed panel's edge: collapsed, it waits past it. */
private fun Modifier.clearOfPanel(state: SidebarState) =
    graphicsLayer { translationX = BarTokens.RowPadding.toPx() * (1f - state.open) }

/** A row's icon now: 36dp, 44 the current tab when collapsed; [selected] 0..1, [open] 0..1. */
internal fun iconSize(open: Float, selected: Float): Dp =
    lerp(LandscapeTokens.TabIcon, LandscapeTokens.IconCurrent, selected * (1f - open))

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
