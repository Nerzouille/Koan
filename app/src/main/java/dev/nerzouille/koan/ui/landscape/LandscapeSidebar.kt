package dev.nerzouille.koan.ui.landscape

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import dev.nerzouille.koan.ui.bar.SpaceScrub
import dev.nerzouille.koan.ui.bar.TabsButton
import dev.nerzouille.koan.ui.bar.WorkspaceSwitcher
import dev.nerzouille.koan.ui.bar.holdPress
import dev.nerzouille.koan.ui.icons.KoanIcons
import dev.nerzouille.koan.ui.kit.KoanHaptics
import dev.nerzouille.koan.ui.kit.KoanIconButton
import dev.nerzouille.koan.ui.overview.CardModel
import dev.nerzouille.koan.ui.overview.SpaceModel
import dev.nerzouille.koan.ui.overview.SpacePager
import dev.nerzouille.koan.ui.overview.TabCard
import dev.nerzouille.koan.ui.settings.glide
import dev.nerzouille.koan.ui.theme.BarTokens
import dev.nerzouille.koan.ui.theme.CardTokens
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.LandscapeTokens
import dev.nerzouille.koan.ui.theme.LocalPrivateBrowsing
import dev.nerzouille.koan.ui.theme.StackTokens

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
) {
    // Private keeps its own violet panel: it is no space, and shows none's colour.
    val shownTint = if (LocalPrivateBrowsing.current) SpaceTint.Off else tint
    val ink = SidebarInk.of(KoanTheme.colors, tinted = shownTint != SpaceTint.Off)
    CompositionLocalProvider(LocalSidebarInk provides ink) {
        Panel(state, rememberPanelColor(tintSpace, shownTint)) {
            Tools(state, host, space?.stack?.size ?: 0, onSearch, onTabs) { MoreButton(onMore, onTabs) }
            Box(Modifier.weight(1f).clipToBounds()) {
                val list = rememberLazyListState()
                TabList(state, list, space, activeId, onOpen, onNewTab, onCloseCurrent, Modifier.fillMaxSize())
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
 * [content] on a pill [height] tall, in the middle of a 48dp target. Its shape is drawn by the search
 * field from the first frame it moves ([SidebarState.search]), never twice; [placed]: where it is.
 */
@Composable
private fun Pill(
    state: SidebarState,
    placed: (LayoutCoordinates) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier,
    padding: Dp,
    height: Dp,
    width: Dp = Dp.Unspecified,
    content: @Composable () -> Unit,
) {
    val touch = remember { MutableInteractionSource() }
    val field = LocalSidebarInk.current.field
    Box(modifier.height(BarTokens.IconTouch).clickable(touch, indication = null, onClick = onClick), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .then(if (width.isSpecified) Modifier.width(width) else Modifier.fillMaxWidth())
                .height(height)
                .onPlaced(placed)
                .clip(CircleShape)
                .drawBehind { if (state.search() == 0f) drawRect(field) }
                .indication(touch, LocalIndication.current)
                .padding(horizontal = padding),
            contentAlignment = Alignment.Center,
        ) { content() }
    }
}

/** ⋯: the menu; a long press goes straight to the overview, as "Tabs overview" in it does. */
@Composable
private fun MoreButton(onMore: () -> Unit, onTabs: () -> Unit) {
    val view = LocalView.current
    val hold = Modifier.holdPress(enabled = true) {
        KoanHaptics.hold(view)
        onTabs()
    }
    KoanIconButton(
        KoanIcons.More, onMore, BarTokens.IconTouch, LandscapeTokens.Glyph, LocalSidebarInk.current.glyph, hold,
        contentDescription = "More",
    )
}

/**
 * Top tools: the address pill (182dp), the tab counter and ⋯ ([more]) in a row when expanded; a
 * search circle over ⋯ when collapsed.
 */
@Composable
private fun Tools(
    state: SidebarState,
    host: String,
    tabCount: Int,
    onSearch: () -> Unit,
    onTabs: () -> Unit,
    more: @Composable () -> Unit,
) {
    val palette = KoanTheme.colors
    val ink = LocalSidebarInk.current
    Box(Modifier.padding(top = LandscapeTokens.TopGap)) {
        if (state.expanded || state.moving) {
            Row(
                Modifier.graphicsLayer { alpha = state.open },
                horizontalArrangement = Arrangement.spacedBy(BarTokens.RowGap),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Pill(
                    state, { state.expandedPill = it }, onSearch, Modifier.weight(1f), BarTokens.FieldPadding,
                    LandscapeTokens.PillHeight,
                ) {
                    Text(
                        host.ifEmpty { "Search or type URL" },
                        color = if (host.isEmpty()) ink.hint else palette.TextPrimary,
                        fontSize = LandscapeTokens.PillTextSize, fontWeight = FontWeight.Medium,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                }
                TabsButton(tabCount, onTabs, onHold = null, tint = ink.glyph)
                more()
            }
        }
        if (!state.expanded || state.moving) {
            Column(
                // While moving, over the row and the list without taking room (SidebarState.listShift).
                (if (state.moving) OverlayTools else Modifier).graphicsLayer { alpha = 1f - state.open },
            ) {
                Pill(
                    state, { state.collapsedPill = it }, onSearch, Modifier.width(BarTokens.IconTouch), 0.dp,
                    LandscapeTokens.SearchCircle, LandscapeTokens.SearchCircle,
                ) {
                    Icon(
                        KoanIcons.Search, "Search", tint = ink.hint,
                        modifier = Modifier.size(LandscapeTokens.SearchGlyph),
                    )
                }
                more()
            }
        }
    }
}

/** The dock's space row (taps and the scrub), with the collapse button at its end; the button alone when collapsed. */
@Composable
private fun SpaceRow(state: SidebarState, spaces: List<SpaceModel>, pager: SpacePager, scrub: SpaceScrub) {
    val ink = LocalSidebarInk.current
    val view = LocalView.current
    Row(Modifier.fillMaxWidth().height(LandscapeTokens.SpaceRowHeight), verticalAlignment = Alignment.CenterVertically) {
        val many = spaces.size > 1
        if (state.expanded && many) {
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
        } else if (state.expanded) {
            Spacer(Modifier.weight(1f))
        }
        // Back glyph, mirrored when it points out (collapsed: expand).
        Box(Modifier.scale(scaleX = if (state.expanded) 1f else -1f, scaleY = 1f)) {
            KoanIconButton(
                KoanIcons.Back, state::toggle, BarTokens.IconTouch, LandscapeTokens.Glyph, ink.glyph,
                contentDescription = if (state.expanded) "Collapse sidebar" else "Expand sidebar",
            )
        }
    }
}

/** The space row fades out at its start and towards the collapse button (NEW mask, 10 / 32dp). */
private fun Modifier.edgeFade() = graphicsLayer { compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()
        val start = LandscapeTokens.FadeStart.toPx() / size.width
        val end = 1f - LandscapeTokens.FadeEnd.toPx() / size.width
        drawRect(
            Brush.horizontalGradient(0f to Color.Transparent, start to Color.Black, end to Color.Black, 1f to Color.Transparent),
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

/** Where the long-press preview card's top goes: 70dp above the row, kept 12dp inside the screen. */
internal fun previewTop(rowTop: Float, cardHeight: Float, screenHeight: Float, above: Float, margin: Float): Float =
    (rowTop - above).coerceIn(margin, (screenHeight - cardHeight - margin).coerceAtLeast(margin))

/**
 * The long-press preview: the tab's card (TabCard: screenshot or placeholder, header, tint) on the
 * page side, the page dimmed and the sidebar not. Any tap or Back dismisses it; no actions yet.
 */
@Composable
fun SidebarPreview(state: SidebarState, card: CardModel) {
    val palette = KoanTheme.colors
    val density = androidx.compose.ui.platform.LocalDensity.current
    val screenHeight = androidx.compose.ui.platform.LocalWindowInfo.current.containerSize.height.toFloat()
    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .padding(start = state.pageInset)
                .background(palette.DrawerScrim)
                .pointerInput(Unit) { detectTapGestures { state.preview = null } },
        )
        val top = with(density) {
            previewTop(
                state.previewRowTop, LandscapeTokens.PreviewHeight.toPx(), screenHeight,
                LandscapeTokens.PreviewAbove.toPx(), LandscapeTokens.PreviewMargin.toPx(),
            )
        }
        val shape = RoundedCornerShape(LandscapeTokens.PreviewRadius)
        TabCard(
            card.copy(active = false), depth = { 0f }, blurFor = { null }, dimColor = palette.Base,
            modifier = Modifier
                .offset { IntOffset((state.width() + LandscapeTokens.PreviewGap).roundToPx(), top.toInt()) }
                .size(LandscapeTokens.PreviewWidth, LandscapeTokens.PreviewHeight)
                .shadow(StackTokens.LiftShadow, shape, ambientColor = palette.CardShadowColor, spotColor = palette.CardShadowColor)
                .clip(shape)
                .border(CardTokens.Hairline, palette.CardHairline, shape),
        )
    }
}
