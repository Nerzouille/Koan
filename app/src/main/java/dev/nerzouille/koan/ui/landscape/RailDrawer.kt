package dev.nerzouille.koan.ui.landscape

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import dev.nerzouille.koan.data.SidebarSide
import dev.nerzouille.koan.ui.bar.SpaceScrub
import dev.nerzouille.koan.ui.overview.SpaceModel
import dev.nerzouille.koan.ui.overview.SpacePager
import dev.nerzouille.koan.ui.theme.BarTokens
import dev.nerzouille.koan.ui.theme.CardTokens
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.LandscapeTokens
import dev.nerzouille.koan.ui.theme.StackTokens

/**
 * The tab drawer: today's expanded list in a card over the page, beside the rail; the page keeps its
 * size. It comes from under the rail with the finger and goes back with a swipe to it, a tap on the
 * page, Back, or a tab chosen. A tab closes from its row: its ✕, or a swipe away from the rail.
 */
@Composable
internal fun RailDrawer(
    drawer: RailDrawerState,
    sidebar: SidebarState,
    space: SpaceModel?,
    spaces: List<SpaceModel>,
    pager: SpacePager,
    scrub: SpaceScrub,
    activeId: String?,
    onOpen: (cardId: String) -> Unit,
    onNewTab: () -> Unit,
    onCloseCurrent: () -> Unit,
    tabActions: SidebarTabActions,
    currentOf: (SpaceModel) -> String? = { null },
) {
    DisposableEffect(drawer) { onDispose { drawer.snapClosed() } }
    val scope = rememberCoroutineScope()
    val rows = remember { SidebarState(scope, startExpanded = true, inDrawer = true) }
    val right = sidebar.onRight
    val palette = KoanTheme.colors
    rows.place(if (right) SidebarSide.Right else SidebarSide.Left, holeLeft = 0.dp, holeRight = 0.dp)
    rows.panel = { palette.Dock }
    // A tab held here shows its card where the rail's do, in the drawer's place.
    LaunchedEffect(rows.held) {
        val card = rows.held ?: return@LaunchedEffect
        rows.held = null
        sidebar.heldRowTop = rows.heldRowTop
        sidebar.held = card
        drawer.settle(false)
    }
    BackHandler(enabled = drawer.open) { drawer.settle(false) }
    if (!drawer.shown) return
    val inset = sidebar.pageInset
    val page = Modifier.fillMaxSize().absolutePadding(left = if (right) 0.dp else inset, right = if (right) inset else 0.dp)
    Box(
        page
            .clipToBounds()
            .then(if (drawer.open) Modifier.pointerInput(drawer) { detectTapGestures { drawer.settle(false) } } else Modifier)
            .drawerDrag(drawer, right),
        contentAlignment = if (right) AbsoluteAlignment.TopRight else AbsoluteAlignment.TopLeft,
    ) {
        Box(Modifier.fillMaxSize().graphicsLayer { alpha = drawer.progress }.background(palette.DrawerScrim))
        val shape = RoundedCornerShape(LandscapeTokens.HeldRadius)
        CompositionLocalProvider(LocalSidebarInk provides SidebarInk.of(palette, tinted = false)) {
            Column(
                Modifier
                    .padding(LandscapeTokens.DrawerMargin)
                    .width(LandscapeTokens.ExpandedWidth)
                    .fillMaxHeight()
                    .graphicsLayer {
                        val away = (1f - drawer.progress) * (size.width + LandscapeTokens.DrawerMargin.toPx())
                        translationX = if (right) away else -away
                    }
                    .shadow(StackTokens.LiftShadow, shape, ambientColor = palette.CardShadowColor, spotColor = palette.CardShadowColor)
                    .clip(shape)
                    .background(palette.Dock)
                    .border(CardTokens.Hairline, palette.CardHairline, shape)
                    // Between its rows the drawer is itself, not the page under it.
                    .pointerInput(Unit) { detectTapGestures { } }
                    .absolutePadding(left = LandscapeTokens.EdgeInset, right = BarTokens.RowPadding),
            ) {
                fun chosen(then: () -> Unit) {
                    drawer.settle(false)
                    then()
                }
                Box(Modifier.weight(1f).fillMaxWidth().clipToBounds()) {
                    SpaceStrip(space, spaces, pager, narrow = false) { shown ->
                        TabList(
                            rows, rows.list(shown?.uuid), shown, activeId, shown?.shows(activeId, currentOf),
                            onOpen = { chosen { onOpen(it) } }, onNewTab = { chosen(onNewTab) }, onCloseCurrent, tabActions,
                            Modifier.fillMaxSize(),
                        )
                    }
                    val list = rows.list(space?.uuid)
                    EdgeLine({ list.canScrollBackward }, Modifier.align(Alignment.TopCenter))
                    EdgeLine({ list.canScrollForward }, Modifier.align(Alignment.BottomCenter))
                }
                if (spaces.size > 1) SpacePills(spaces, pager, scrub, Modifier.fillMaxWidth().height(LandscapeTokens.SpaceRowHeight))
            }
        }
    }
}

/** A toast's place while the drawer is open: next to it, so its last tabs and its spaces stay in reach. */
internal fun Modifier.besideDrawer(drawer: RailDrawerState, onRight: Boolean): Modifier {
    if (!drawer.open) return this
    val taken = LandscapeTokens.ExpandedWidth + LandscapeTokens.DrawerMargin
    return absolutePadding(left = if (onRight) 0.dp else taken, right = if (onRight) taken else 0.dp)
}
