package dev.nerzouille.koan.ui.landscape

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import dev.nerzouille.koan.data.SidebarTint
import dev.nerzouille.koan.ui.bar.FindUi
import dev.nerzouille.koan.ui.bar.SpaceScrub
import dev.nerzouille.koan.ui.bar.WorkspaceSwitcher
import dev.nerzouille.koan.ui.icons.KoanIcons
import dev.nerzouille.koan.ui.kit.KoanHaptics
import dev.nerzouille.koan.ui.kit.KoanIconButton
import dev.nerzouille.koan.ui.overview.DrawerRow
import dev.nerzouille.koan.ui.overview.SpaceModel
import dev.nerzouille.koan.ui.overview.SpacePager
import dev.nerzouille.koan.ui.settings.glide
import dev.nerzouille.koan.ui.theme.BarTokens
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.LandscapeTokens
import dev.nerzouille.koan.ui.theme.LocalPrivateBrowsing
import kotlinx.coroutines.delay

/**
 * The full-height tab sidebar that replaces the dock on a phone in landscape. Laid out at its
 * expanded width once and clipped to [SidebarState.width] in draw: titles are cut by the panel,
 * never relaid out per frame. The parts that exist only expanded (Essentials, the space row, ✕,
 * pin markers) fade with [SidebarState.open].
 */
@Composable
fun LandscapeSidebar(
    state: SidebarState,
    space: SpaceModel?,
    spaces: List<SpaceModel>,
    pager: SpacePager,
    scrub: SpaceScrub,
    activeId: String?,
    host: String,
    onOpen: (cardId: String) -> Unit,
    onNewTab: () -> Unit,
    onSearch: () -> Unit,
    onMore: () -> Unit,
    /** A long press on ⋯, as on the dock. */
    onSettings: () -> Unit,
    /** The overview, there and back: the tab counter, and a long press on the address pill or the search circle. */
    onTabs: () -> Unit,
    onCloseCurrent: () -> Unit,
    /** The space whose colour tints the panel: [space], or null while the saved one isn't back yet. */
    tintSpace: SpaceModel? = space,
    /** Settings › Sidebar colour. */
    tint: SidebarTint = SidebarTint.OnSwitch,
    tabActions: SidebarTabActions = SidebarTabActions.None,
    find: FindUi? = null,
    /** The keyboard is up, or on its way: find then has the panel to itself. */
    keyboard: Boolean = keyboardComing(),
    /** A space's current tab while another space is shown (its card's id). */
    currentOf: (SpaceModel) -> String? = { null },
    /** lab/landscape, "Rail + drawer": a swipe on the rail brings it. */
    drawer: RailDrawerState? = null,
) {
    // Private keeps its own violet panel: it is no space, and shows none's colour.
    val shownTint = tint.takeUnless { LocalPrivateBrowsing.current }
    val ink = SidebarInk.of(KoanTheme.colors, tinted = shownTint != null)
    CompositionLocalProvider(LocalSidebarInk provides ink) {
        val panel = rememberPanelColor(tintSpace, shownTint, spaces, pager)
        state.panel = panel
        if (state.armed != null) {
            LaunchedEffect(state.armed) {
                delay(LandscapeTokens.ARMED_MS)
                state.armed = null
            }
        }
        Panel(state, panel, if (drawer != null) Modifier.drawerDrag(drawer, state.onRight) else Modifier) {
            Tools(state, host, space?.stack?.size ?: 0, onSearch, onMore, onTabs, onSettings, find)
            GoneWhile(find != null && keyboard, Modifier.weight(1f)) {
                val swipe = if (state.expanded && !state.moving && spaces.size > 1) {
                    val view = LocalView.current
                    Modifier.swipeSpaces(pager, LandscapeTokens.SpaceGap) { KoanHaptics.tick(view) }
                } else {
                    Modifier
                }
                Box(Modifier.weight(1f).clipToBounds().then(swipe)) {
                    SpaceStrip(space, spaces, pager, narrow = !state.expanded && !state.moving) { shown ->
                        val list = state.list(shown?.uuid)
                        val current = shown?.shows(activeId, currentOf)
                        TabList(state, list, shown, activeId, current, onOpen, onNewTab, onCloseCurrent, tabActions, Modifier.fillMaxSize())
                    }
                    val list = state.list(space?.uuid)
                    EdgeLine({ list.canScrollBackward }, Modifier.align(Alignment.TopCenter))
                    EdgeLine({ list.canScrollForward }, Modifier.align(Alignment.BottomCenter))
                }
                if (state.rail) RailSpaceButton(space, spaces, pager, onTabs) else SpaceRow(state, spaces, pager, scrub)
            }
        }
    }
}

/**
 * The panel in [color], as wide as [state] says; [content] always laid out at the expanded width.
 * On the right it is the same panel, against the other edge of the screen: the content comes and
 * goes with its inner edge, the room for the thumb's back gesture and the camera hole is after it.
 */
@Composable
private fun Panel(state: SidebarState, color: () -> Color, modifier: Modifier, content: @Composable ColumnScope.() -> Unit) {
    val shown = (if (state.expanded || state.moving) LandscapeTokens.ExpandedWidth else LandscapeTokens.CollapsedWidth) + state.cutoutExtra
    val right = state.onRight
    val outer = LandscapeTokens.EdgeInset + state.cutoutExtra
    Box(Modifier.fillMaxSize(), contentAlignment = if (right) AbsoluteAlignment.TopRight else AbsoluteAlignment.TopLeft) {
        Box(
            modifier
                .fillMaxHeight()
                .width(shown)
                .graphicsLayer { alpha = 1f - state.search() }
                .clipToBounds()
                .drawWithContent {
                    val w = state.width().toPx()
                    val left = if (right) size.width - w else 0f
                    drawRect(color(), Offset(left, 0f), size.copy(width = w))
                    // On the right the content is cut before the hole: it would run on under it.
                    val end = if (right) size.width - outer.toPx() else w
                    clipRect(left = left, right = end) { this@drawWithContent.drawContent() }
                },
        ) {
            Column(
                Modifier
                    .wrapContentWidth(Alignment.Start, unbounded = true)
                    .requiredWidth(LandscapeTokens.ExpandedWidth + state.cutoutExtra)
                    .fillMaxHeight()
                    .graphicsLayer { translationX = if (right) (shown - state.width()).toPx() else 0f }
                    .absolutePadding(
                        left = if (right) BarTokens.RowPadding else outer,
                        right = if (right) outer else BarTokens.RowPadding,
                    ),
                content = content,
            )
        }
    }
}

/** The active tab when it is one of its own, else the tab it comes back to. */
internal fun SpaceModel.shows(activeId: String?, currentOf: (SpaceModel) -> String?): String? =
    (stack + pinned.filterIsInstance<DrawerRow.Tab>().map { it.card }).firstOrNull { it.active || it.id == activeId }?.id ?: currentOf(this)

/**
 * The collapse button, then the dock's space row (taps and the scrub) when expanded. The button is
 * under the icons' column in both states: it never moves, the spaces are laid out beside it.
 */
@Composable
private fun SpaceRow(state: SidebarState, spaces: List<SpaceModel>, pager: SpacePager, scrub: SpaceScrub) {
    val ink = LocalSidebarInk.current
    Row(Modifier.fillMaxWidth().height(LandscapeTokens.SpaceRowHeight), verticalAlignment = Alignment.CenterVertically) {
        // Back glyph: towards its own edge of the screen to collapse, away from it to expand.
        Box(Modifier.scale(scaleX = if (state.expanded != state.onRight) 1f else -1f, scaleY = 1f)) {
            KoanIconButton(
                KoanIcons.Back, state::toggle, BarTokens.IconTouch, LandscapeTokens.Glyph, ink.glyph,
                contentDescription = if (state.expanded) "Collapse sidebar" else "Expand sidebar",
            )
        }
        if (state.expanded && spaces.size > 1) {
            SpacePills(spaces, pager, scrub, Modifier.weight(1f).fillMaxHeight().graphicsLayer { alpha = state.open })
        }
    }
}

/** The dock's space switcher: taps and the scrub. */
@Composable
internal fun SpacePills(spaces: List<SpaceModel>, pager: SpacePager, scrub: SpaceScrub, modifier: Modifier) {
    val view = LocalView.current
    Box(modifier.edgeFade().glide(pager, scrub) { KoanHaptics.tick(view) }) {
        WorkspaceSwitcher(
            spaces, pager, enabled = true, modifier = Modifier.fillMaxSize().padding(bottom = LandscapeTokens.SwitcherLift),
            pos = { if (scrub.shown > 0f) scrub.pos else pager.pos },
            from = { if (scrub.shown > 0f) scrub.index else pager.settled },
            to = { if (scrub.shown > 0f) scrub.index else pager.target },
        )
    }
}

/** The space row fades out at both ends, where it scrolls away. */
private fun Modifier.edgeFade() = graphicsLayer { compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()
        val edge = LandscapeTokens.FadeStart.toPx() / size.width
        drawRect(
            Brush.horizontalGradient(0f to Color.Transparent, edge to Color.Black, 1f - edge to Color.Black, 1f to Color.Transparent),
            blendMode = androidx.compose.ui.graphics.BlendMode.DstIn,
        )
    }

/** The sidebar's shadow onto the page: the dock's shadow colour, cast sideways. */
@Composable
fun SidebarShadow(state: SidebarState) {
    val palette = KoanTheme.colors
    val right = state.onRight
    val fade = listOf(palette.DockShadow, Color.Transparent)
    Box(Modifier.fillMaxSize(), contentAlignment = if (right) AbsoluteAlignment.TopRight else AbsoluteAlignment.TopLeft) {
        Box(
            Modifier
                .fillMaxHeight()
                .width(BarTokens.DockShadowHeight)
                .graphicsLayer {
                    translationX = state.width().toPx() * if (right) -1f else 1f
                    alpha = 1f - state.search()
                }
                .background(Brush.horizontalGradient(if (right) fade.reversed() else fade)),
        )
    }
}
