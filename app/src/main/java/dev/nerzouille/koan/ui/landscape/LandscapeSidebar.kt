package dev.nerzouille.koan.ui.landscape

import dev.nerzouille.koan.ui.overview.TabCard
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.border
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import dev.nerzouille.koan.ui.bar.SpaceScrub
import dev.nerzouille.koan.ui.bar.WorkspaceSwitcher
import dev.nerzouille.koan.ui.icons.KoanIcons
import dev.nerzouille.koan.ui.kit.FaviconTile
import dev.nerzouille.koan.ui.kit.KoanDivider
import dev.nerzouille.koan.ui.kit.KoanHaptics
import dev.nerzouille.koan.ui.kit.KoanIconButton
import dev.nerzouille.koan.ui.overview.CardModel
import dev.nerzouille.koan.ui.overview.DrawerRow
import dev.nerzouille.koan.ui.overview.Favicon
import dev.nerzouille.koan.ui.overview.SpaceModel
import dev.nerzouille.koan.ui.overview.SpacePager
import dev.nerzouille.koan.ui.settings.glide
import dev.nerzouille.koan.ui.theme.BarTokens
import dev.nerzouille.koan.ui.theme.CardTokens
import dev.nerzouille.koan.ui.theme.StackTokens
import androidx.compose.ui.graphics.drawscope.clipRect
import dev.nerzouille.koan.ui.theme.DrawerTokens
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.LandscapeTokens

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
    onCloseCurrent: () -> Unit,
) {
    val palette = KoanTheme.colors
    val shown = (if (state.expanded || state.moving) LandscapeTokens.ExpandedWidth else LandscapeTokens.CollapsedWidth) + state.cutoutExtra
    Box(
        Modifier
            .fillMaxHeight()
            .width(shown)
            .clipToBounds()
            .drawWithContent {
                val w = state.width().toPx()
                drawRect(palette.Dock, size = size.copy(width = w))
                clipRect(right = w) { this@drawWithContent.drawContent() }
            },
    ) {
        Column(
            Modifier
                .wrapContentWidth(Alignment.Start, unbounded = true)
                .requiredWidth(LandscapeTokens.ExpandedWidth + state.cutoutExtra)
                .fillMaxHeight()
                .padding(start = LandscapeTokens.EdgeInset + state.cutoutExtra, end = BarTokens.RowPadding),
        ) {
            Tools(state, host, onSearch, onMore)
            Box(Modifier.weight(1f).clipToBounds()) {
                val moving = state.moving
                Column(Modifier.graphicsLayer { translationY = state.listShift(moving).toPx() }) {
                    KoanDivider()
                    TabList(state, space, activeId, onOpen, onNewTab, onCloseCurrent, Modifier.weight(1f))
                }
            }
            KoanDivider()
            SpaceRow(state, spaces, pager, scrub)
        }
    }
}

/** Top tools: the address pill and ⋯ in a row when expanded; a search circle over ⋯ when collapsed. */
@Composable
private fun Tools(state: SidebarState, host: String, onSearch: () -> Unit, onMore: () -> Unit) {
    val palette = KoanTheme.colors
    Box(Modifier.padding(vertical = BarTokens.RowPadding)) {
        if (state.expanded || state.moving) {
            Row(
                Modifier.graphicsLayer { alpha = state.open },
                horizontalArrangement = Arrangement.spacedBy(BarTokens.RowGap),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .weight(1f)
                        .height(BarTokens.FieldHeight)
                        .clip(CircleShape)
                        .background(palette.BarField)
                        .combinedClickable(onClick = onSearch)
                        .padding(horizontal = BarTokens.FieldPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        host.ifEmpty { "Search or type URL" },
                        color = if (host.isEmpty()) palette.FieldHint else palette.TextPrimary,
                        fontSize = BarTokens.FieldTextSize, fontWeight = FontWeight.Medium,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                }
                KoanIconButton(KoanIcons.More, onMore, BarTokens.IconTouch, BarTokens.Icon, palette.Icon, contentDescription = "More")
            }
        }
        if (!state.expanded || state.moving) {
            Column(
                // While moving, over the row and the list without taking room (SidebarState.listShift).
                (if (state.moving) OverlayTools else Modifier).graphicsLayer { alpha = 1f - state.open },
                verticalArrangement = Arrangement.spacedBy(BarTokens.RowGap),
            ) {
                Box(
                    Modifier.size(BarTokens.IconTouch).clip(CircleShape).background(palette.BarField).combinedClickable(onClick = onSearch),
                    contentAlignment = Alignment.Center,
                ) { Icon(KoanIcons.Search, "Search", tint = palette.FieldHint, modifier = Modifier.size(LandscapeTokens.SearchGlyph)) }
                KoanIconButton(KoanIcons.More, onMore, BarTokens.IconTouch, BarTokens.Icon, palette.Icon, contentDescription = "More")
            }
        }
    }
}

@Composable
private fun TabList(
    state: SidebarState,
    space: SpaceModel?,
    activeId: String?,
    onOpen: (String) -> Unit,
    onNewTab: () -> Unit,
    onCloseCurrent: () -> Unit,
    modifier: Modifier,
) {
    val pinned = space?.pinned.orEmpty().filterIsInstance<DrawerRow.Tab>().map { it.card }
    val tabs = space?.stack.orEmpty()
    LazyColumn(modifier.fillMaxWidth(), contentPadding = PaddingValues(vertical = BarTokens.RowPadding)) {
        if (state.expanded && space != null && space.essentials.isNotEmpty()) {
            item(key = "essentials") { Essentials(space.essentials, onOpen) }
        }
        items(pinned, key = { "p:" + it.id }) { TabRow(state, it, it.id == activeId, onOpen, onCloseCurrent) }
        if (pinned.isNotEmpty()) {
            item(key = "pinned-line") { Box(Modifier.padding(vertical = LandscapeTokens.LineGap)) { KoanDivider() } }
        }
        items(tabs, key = { it.id }) { TabRow(state, it, it.active || it.id == activeId, onOpen, onCloseCurrent) }
        item(key = "new") { NewTabRow(onNewTab) }
    }
}

@Composable
private fun Essentials(cards: List<CardModel>, onOpen: (String) -> Unit) {
    val palette = KoanTheme.colors
    Column(
        Modifier.padding(bottom = LandscapeTokens.EssentialsBottom),
        verticalArrangement = Arrangement.spacedBy(LandscapeTokens.EssentialRowGap),
    ) {
        cards.chunked(LandscapeTokens.ESSENTIAL_COLUMNS).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(DrawerTokens.EssentialGap)) {
                row.forEach { card ->
                    Box(
                        Modifier
                            .weight(1f)
                            .height(DrawerTokens.EssentialHeight)
                            .clip(RoundedCornerShape(DrawerTokens.EssentialRadius))
                            .background(palette.Glass)
                            .combinedClickable { onOpen(card.id) },
                        contentAlignment = Alignment.Center,
                    ) { Favicon(card.url, DrawerTokens.EssentialFavicon, icon = card.icon, staticIcon = card.staticIcon) }
                }
                repeat(LandscapeTokens.ESSENTIAL_COLUMNS - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TabRow(state: SidebarState, card: CardModel, current: Boolean, onOpen: (String) -> Unit, onCloseCurrent: () -> Unit) {
    val palette = KoanTheme.colors
    val view = LocalView.current
    var top by remember { mutableStateOf(0f) }
    Row(
        Modifier
            .padding(vertical = BarTokens.RowGap / 2)
            .fillMaxWidth()
            .height(DrawerTokens.PinnedRowHeight)
            .onGloballyPositioned { top = it.boundsInRoot().top }
            .clip(CircleShape)
            .then(if (current) Modifier.background(palette.BarField) else Modifier)
            .combinedClickable(
                onClick = { onOpen(card.id) },
                onLongClick = {
                    KoanHaptics.hold(view)
                    state.previewRowTop = top
                    state.preview = card
                },
            )
            .padding(start = LandscapeTokens.TileStart),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(LandscapeTokens.TileWidth), contentAlignment = Alignment.Center) { FaviconTile(card.url) }
        Spacer(Modifier.width(DrawerTokens.PinnedPadding))
        Text(
            card.title.ifBlank { card.url },
            color = palette.TextPrimary,
            fontSize = DrawerTokens.PinnedTitleSize, fontWeight = if (current) FontWeight.Medium else FontWeight.Normal,
            maxLines = 1, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Box(Modifier.graphicsLayer { alpha = state.open }) {
            when {
                current && state.expanded -> KoanIconButton(
                    KoanIcons.Close, onCloseCurrent, CardTokens.CloseTouch, CardTokens.CloseIcon, palette.CloseIcon,
                    contentDescription = "Close tab",
                )
                card.pinned -> Icon(
                    KoanIcons.Pin, null, tint = palette.TextSecondary,
                    modifier = Modifier.padding(end = DrawerTokens.PinnedPadding).size(DrawerTokens.PinnedGlyph),
                )
            }
        }
    }
}

@Composable
private fun NewTabRow(onNewTab: () -> Unit) {
    val palette = KoanTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .height(DrawerTokens.PinnedRowHeight)
            .clip(CircleShape)
            .combinedClickable(onClick = onNewTab)
            .padding(start = LandscapeTokens.TileStart),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(LandscapeTokens.TileWidth), contentAlignment = Alignment.Center) {
            Icon(KoanIcons.Plus, "New tab", tint = palette.Icon, modifier = Modifier.size(LandscapeTokens.PlusGlyph))
        }
        Spacer(Modifier.width(DrawerTokens.PinnedPadding))
        Text("New tab", color = palette.TextSecondary, fontSize = DrawerTokens.PinnedTitleSize, maxLines = 1)
    }
}

/** The dock's space row (taps and the scrub), with the collapse button at its end; the button alone when collapsed. */
@Composable
private fun SpaceRow(state: SidebarState, spaces: List<SpaceModel>, pager: SpacePager, scrub: SpaceScrub) {
    val palette = KoanTheme.colors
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
                KoanIcons.Back, state::toggle, BarTokens.IconTouch, BarTokens.Icon, palette.Icon,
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
            .graphicsLayer { translationX = state.width().toPx() }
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
