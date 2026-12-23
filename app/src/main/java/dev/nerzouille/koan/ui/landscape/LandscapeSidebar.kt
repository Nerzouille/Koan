package dev.nerzouille.koan.ui.landscape

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import dev.nerzouille.koan.ui.bar.SpaceScrub
import dev.nerzouille.koan.ui.bar.WorkspaceSwitcher
import dev.nerzouille.koan.ui.icons.KoanIcons
import dev.nerzouille.koan.ui.kit.KoanHaptics
import dev.nerzouille.koan.ui.kit.KoanIconButton
import dev.nerzouille.koan.ui.overview.SpaceModel
import dev.nerzouille.koan.ui.overview.SpacePager
import dev.nerzouille.koan.ui.settings.glide
import dev.nerzouille.koan.ui.theme.BarTokens
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.LandscapeTokens
import dev.nerzouille.koan.ui.theme.LocalPrivateBrowsing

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
    /** The overview, there and back: the tab counter, and a long press on ⋯. */
    onTabs: () -> Unit,
    onCloseCurrent: () -> Unit,
    /** The space whose colour tints the panel: [space], or null while the saved one isn't back yet. */
    tintSpace: SpaceModel? = space,
    tint: SpaceTint = labTint(),
    tabActions: SidebarTabActions = SidebarTabActions.None,
) {
    // Private keeps its own violet panel: it is no space, and shows none's colour.
    val shownTint = if (LocalPrivateBrowsing.current) SpaceTint.Off else tint
    val ink = SidebarInk.of(KoanTheme.colors, tinted = shownTint != SpaceTint.Off)
    CompositionLocalProvider(LocalSidebarInk provides ink) {
        val panel = rememberPanelColor(tintSpace, shownTint, spaces, pager)
        state.panel = panel
        Panel(state, panel) {
            Tools(state, host, space?.stack?.size ?: 0, onSearch, onMore, onTabs)
            val swipe = if (state.expanded && !state.moving && spaces.size > 1) {
                val view = LocalView.current
                Modifier.swipeSpaces(pager) { KoanHaptics.tick(view) }
            } else {
                Modifier
            }
            Box(Modifier.weight(1f).clipToBounds().then(swipe)) {
                SpaceStrip(space, spaces, pager) { shown ->
                    val list = state.list(shown?.uuid)
                    TabList(state, list, shown, activeId, onOpen, onNewTab, onCloseCurrent, tabActions, Modifier.fillMaxSize())
                }
                val list = state.list(space?.uuid)
                EdgeLine({ list.canScrollBackward }, Modifier.align(Alignment.TopCenter))
                EdgeLine({ list.canScrollForward }, Modifier.align(Alignment.BottomCenter))
            }
            SpaceRow(state, if (shownTint == SpaceTint.Off) spaces else spaces.onTint(), pager, scrub)
        }
    }
}

/** The panel in [color], as wide as [state] says; [content] always laid out at the expanded width. */
@Composable
private fun Panel(state: SidebarState, color: () -> Color, content: @Composable ColumnScope.() -> Unit) {
    val shown = (if (state.expanded || state.moving) LandscapeTokens.ExpandedWidth else LandscapeTokens.CollapsedWidth) + state.cutoutExtra
    Box(
        Modifier
            .fillMaxHeight()
            .width(shown)
            .graphicsLayer { alpha = 1f - state.search() }
            .clipToBounds()
            .drawWithContent {
                val w = state.width().toPx()
                drawRect(color(), size = size.copy(width = w))
                clipRect(right = w) { this@drawWithContent.drawContent() }
            },
    ) {
        Column(
            Modifier
                .wrapContentWidth(Alignment.Start, unbounded = true)
                .requiredWidth(LandscapeTokens.ExpandedWidth + state.cutoutExtra)
                .fillMaxHeight()
                .padding(start = LandscapeTokens.EdgeInset + state.cutoutExtra, end = BarTokens.RowPadding),
            content = content,
        )
    }
}

/** On a tint, the current space's name takes the text colour: its own ink is too close to the pill. */
@Composable
private fun List<SpaceModel>.onTint(): List<SpaceModel> {
    val text = KoanTheme.colors.TextPrimary
    return remember(this, text) { map { it.copy(colors = it.colors.copy(ink = text)) } }
}

/**
 * The collapse button, then the dock's space row (taps and the scrub) when expanded. The button is
 * under the icons' column in both states: it never moves, the spaces are laid out beside it.
 */
@Composable
private fun SpaceRow(state: SidebarState, spaces: List<SpaceModel>, pager: SpacePager, scrub: SpaceScrub) {
    val ink = LocalSidebarInk.current
    val view = LocalView.current
    Row(Modifier.fillMaxWidth().height(LandscapeTokens.SpaceRowHeight), verticalAlignment = Alignment.CenterVertically) {
        // Back glyph, mirrored when it points out (collapsed: expand).
        Box(Modifier.scale(scaleX = if (state.expanded) 1f else -1f, scaleY = 1f)) {
            KoanIconButton(
                KoanIcons.Back, state::toggle, BarTokens.IconTouch, LandscapeTokens.Glyph, ink.glyph,
                contentDescription = if (state.expanded) "Collapse sidebar" else "Expand sidebar",
            )
        }
        if (state.expanded && spaces.size > 1) {
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .graphicsLayer { alpha = state.open }
                    .edgeFade()
                    .glide(pager, scrub) { KoanHaptics.tick(view) },
            ) {
                WorkspaceSwitcher(
                    spaces, pager, enabled = true, modifier = Modifier.fillMaxSize().padding(bottom = LandscapeTokens.SwitcherLift),
                    pos = { if (scrub.shown > 0f) scrub.pos else pager.pos },
                    from = { if (scrub.shown > 0f) scrub.index else pager.settled },
                    to = { if (scrub.shown > 0f) scrub.index else pager.target },
                )
            }
        }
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
    Box(
        Modifier
            .fillMaxHeight()
            .width(BarTokens.DockShadowHeight)
            .graphicsLayer {
                translationX = state.width().toPx()
                alpha = 1f - state.search()
            }
            .background(Brush.horizontalGradient(listOf(palette.DockShadow, Color.Transparent))),
    )
}
