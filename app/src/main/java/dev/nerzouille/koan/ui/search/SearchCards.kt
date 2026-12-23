package dev.nerzouille.koan.ui.search

import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.statusBarsIgnoringVisibility
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.platform.LocalDensity
import dev.nerzouille.koan.search.EssentialsCard
import dev.nerzouille.koan.search.Hit
import dev.nerzouille.koan.search.StackCard
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import dev.nerzouille.koan.search.QueryKind
import dev.nerzouille.koan.search.Scope
import dev.nerzouille.koan.search.SearchEngine
import dev.nerzouille.koan.search.Shortcut
import dev.nerzouille.koan.search.StackInput
import dev.nerzouille.koan.search.StackSection
import dev.nerzouille.koan.search.TopHit
import dev.nerzouille.koan.search.buildStack
import dev.nerzouille.koan.search.parseQuery
import dev.nerzouille.koan.search.queryKind
import dev.nerzouille.koan.ui.bar.EssentialsGrid
import dev.nerzouille.koan.ui.icons.KoanIcons
import dev.nerzouille.koan.ui.overview.CardModel
import dev.nerzouille.koan.ui.privacy.PrivateSearchNotice
import dev.nerzouille.koan.ui.theme.DrawerTokens
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.SearchCardTokens
import dev.nerzouille.koan.ui.theme.SearchTokens

/**
 * The New sheet (Claude Design "refined cards"): cards stacked upward from the field, the one on
 * the field always the best result (what Enter does), the less relevant further up ([buildStack]).
 * Bottom-anchored; past the status bar it scrolls inside. Cards come and go with a fade and the
 * others slide into place (layer only). "@": the cards shown fade out ([pick]) before the picker
 * comes in and joins the field's tray ([PickerMorph]), and come back when it closes.
 */
@Composable
internal fun BoxScope.CardStack(
    field: SearchField,
    search: SearchState,
    engine: SearchEngine,
    shortcuts: List<Shortcut>,
    currentSpace: Int,
    actions: SearchActions,
    private: Boolean,
    copied: CopiedLink?,
    /** 0 … 1: the cards fade out before the "@" picker comes in ([PickerMorph.cardsOut]). Read in a layer. */
    pick: () -> Float,
    /** The start page: the space's essentials, shown furthest up while nothing is typed. */
    essentials: List<CardModel> = emptyList(),
    /** The start page: the tab it covers (Continue). */
    continueTab: Hit? = null,
) {
    val typed = field.typed
    val parsed = parseQuery(typed, shortcuts)
    val kind = queryKind(typed, field.edited, parsed)
    // "@" typed, or the field's chip tapped: the picker is on the tray, the cards shown last fade out.
    val picking = pickerTyped(field, shortcuts) != null
    val results = search.results
    val suggestions = search.suggestions
    val recent = search.recent
    // field.text = typed + the completion shown: the card on the field follows it on every key.
    val fieldText = field.text
    val hasEssentials = essentials.isNotEmpty()
    val live = remember(kind, typed, fieldText, results, suggestions, recent, copied, engine, continueTab, hasEssentials) {
        buildStack(
            StackInput(
                kind, typed, parsed, results, suggestions, recent, copied?.url, copied?.host.orEmpty(), engine, fieldText,
                continueTab = continueTab, essentials = hasEssentials,
            ),
        )
    }
    val held = remember { arrayOf<List<StackCard>>(emptyList()) }
    if (!picking) held[0] = live
    val stack = if (picking) held[0] else live
    if (stack.isEmpty() && !private) return
    val shortcut = parsed.shortcut
    val suggestionsLabel = if (shortcut != null) shortcut.label else search.suggestionsFrom.ifEmpty { engine.label }
    val suggestionsHome = if (shortcut != null) shortcut.home else search.suggestionsHome.ifEmpty { engine.home }
    val searchUrl: (String) -> String = { s -> shortcut?.searchUrl(s) ?: engine.searchUrl(s) }
    val fillText: (String) -> String = { s -> if (shortcut != null) "@${shortcut.key} $s " else "$s " }
    val rest = parsed.rest
    // The list reaches under the field row so the card on it keeps its whole shadow.
    val room = SHADOW_ROOM
    // The cards end AboveField over the tray ([FieldLayout]), not over the dock's row.
    val under = FieldLayout.StackBottom - SearchCardTokens.AboveField
    val list = rememberLazyListState()
    // The card on the field stays on the field: when cards come or go, the list stays scrolled to
    // its bottom (applied in the next measure, before that frame is drawn), so a new card shows up
    // above the others instead of pushing them.
    val placement = rememberPlacement(list, stack, private, room, essentials.size)
    val top = SearchCardTokens.StatusGap
    LazyColumn(
        // A fixed viewport, from the field up to the limit, sized from the insets in the same
        // layout pass: the list never grows or shrinks with its cards (they stack from its bottom),
        // so no card is ever laid out past the limit.
        Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime).only(WindowInsetsSides.Bottom))
            // Never under the status bar, even with "Hide status bar" on (it can be swiped in).
            .windowInsetsPadding(statusTop())
            .padding(top = top, bottom = (under - room).coerceAtLeast(0.dp))
            .topFade(list)
            .graphicsLayer { alpha = 1f - pick() }
            // The empty space above the cards (and between them) closes, as the dim does.
            .pointerInput(actions) { detectTapGestures { actions.cancel() } },
        state = list,
        reverseLayout = true,
        verticalArrangement = Arrangement.spacedBy(SearchCardTokens.Gap, Alignment.Bottom),
        contentPadding = PaddingValues(
            start = SearchCardTokens.Side,
            end = SearchCardTokens.Side,
            bottom = SearchCardTokens.AboveField + room,
        ),
    ) {
        items(stack, key = { it.key }) { card ->
            val motion = Modifier.animateItem(
                fadeInSpec = tween(CARD_FADE_IN_MS),
                placementSpec = placement,
                fadeOutSpec = tween(CARD_FADE_OUT_MS),
            )
            when (card) {
                is TopHit -> StackCardBox(top = true, motion) { TopHitRow(card, actions) }
                is StackSection -> StackCardBox(top = false, motion) {
                    Section(card, private, suggestionsLabel, suggestionsHome, rest, currentSpace, actions, searchUrl, fillText)
                }
                EssentialsCard -> StackCardBox(top = false, motion) {
                    SectionHeader("Essentials", KoanIcons.Essentials)
                    // The drawer's and the start page's own grid.
                    Box(Modifier.padding(horizontal = SearchCardTokens.Padding)) {
                        EssentialsGrid(essentials, interactive = true, onOpenTab = actions.openTab)
                    }
                    Spacer(Modifier.height(SearchCardTokens.CardEnd))
                }
            }
        }
        // Private: what Private search keeps, furthest from the field.
        if (private) {
            item(key = "private") {
                PrivateSearchNotice(Modifier.animateItem(placementSpec = placement).pointerInput(Unit) { detectTapGestures { } })
            }
        }
    }
    // While picking, the faded cards can't be tapped: a tap there closes, as the dim does.
    if (picking) Box(Modifier.matchParentSize().pointerInput(actions) { detectTapGestures { actions.cancel() } })
}

/**
 * Keeps the list on its bottom when the cards change, and says how cards move: at full height (it
 * scrolls) they only fade in and out, nothing slides. Decided before the layout from the new cards'
 * known heights, so the change that fills the stack doesn't slide either.
 */
@Composable
private fun rememberPlacement(
    list: LazyListState,
    stack: List<StackCard>,
    private: Boolean,
    room: Dp,
    essentials: Int,
): FiniteAnimationSpec<IntOffset>? {
    val density = LocalDensity.current
    val fits = remember(stack) {
        list.requestScrollToItem(0)
        // Read once here, not followed (the keyboard's animation changes it every frame).
        val viewport = Snapshot.withoutReadObservation { list.layoutInfo.viewportSize.height }
        val needed = with(density) { (stackHeight(stack, private, essentials) + SearchCardTokens.AboveField + room).roundToPx() }
        viewport > 0 && needed <= viewport
    }
    return if (fits) spring(1f, PLACEMENT_STIFFNESS, IntOffset.VisibilityThreshold) else null
}

/** The stack's height from the cards' token sizes (the Private notice estimated); [essentials]: how many tiles. */
private fun stackHeight(stack: List<StackCard>, private: Boolean, essentials: Int): Dp {
    val t = SearchCardTokens
    var h = if (private) PRIVATE_NOTICE_ESTIMATE + t.Gap else 0.dp
    stack.forEachIndexed { i, card ->
        if (i > 0) h += t.Gap
        h += when (card) {
            is TopHit -> t.TopRow
            is StackSection -> {
                val rows = if (card.kind == StackSection.Kind.Suggestions) card.suggestions.size else card.hits.size
                val row = if (card.kind == StackSection.Kind.Suggestions) t.SuggestionRow else t.ItemRow
                t.Header + row * rows + t.Edge * (rows - 1) + t.CardEnd
            }
            EssentialsCard -> {
                val rows = (essentials + ESSENTIALS_PER_ROW - 1) / ESSENTIALS_PER_ROW
                t.Header + DrawerTokens.EssentialHeight * rows + DrawerTokens.Gap * (rows - 1) + t.CardEnd
            }
        }
    }
    return h
}

@Composable
private fun Section(
    card: StackSection,
    private: Boolean,
    suggestionsLabel: String,
    suggestionsHome: String,
    typed: String,
    currentSpace: Int,
    actions: SearchActions,
    searchUrl: (String) -> String,
    fillText: (String) -> String,
) {
    when (card.kind) {
        StackSection.Kind.Suggestions -> {
            SectionHeader("$suggestionsLabel suggestions", glyph = null, favicon = suggestionsHome)
            card.suggestions.forEachIndexed { i, s ->
                if (i > 0) RowDivider()
                SuggestionRow(s, typed, onSearch = { actions.search(searchUrl(s)) }, onFill = { actions.fill(fillText(s)) })
            }
        }
        else -> {
            val (label, glyph) = when (card.kind) {
                StackSection.Kind.Tabs -> (if (private) "Private tabs" else "Open tabs") to KoanIcons.Essentials
                StackSection.Kind.History -> "History" to KoanIcons.History
                StackSection.Kind.Bookmarks -> "Bookmarks" to KoanIcons.Star
                StackSection.Kind.Recent -> "Recent tabs" to KoanIcons.Essentials
                StackSection.Kind.Continue -> "Continue" to KoanIcons.Forward
                else -> "Results" to KoanIcons.Search
            }
            SectionHeader(label, glyph)
            card.hits.forEachIndexed { i, h ->
                if (i > 0) RowDivider()
                ItemRow(h, currentSpace, actions)
            }
        }
    }
    Spacer(Modifier.height(SearchCardTokens.CardEnd))
}

/** One card: rounded, its 1 dp edge, a shadow (stronger for the card on the field). */
@Composable
private fun StackCardBox(top: Boolean, modifier: Modifier, content: @Composable ColumnScope.() -> Unit) {
    val colors = KoanTheme.colors.SearchCards
    val shape = RoundedCornerShape(SearchCardTokens.Radius)
    val color = if (top) colors.topShadow else colors.shadow
    val shadow = remember(top, color) {
        if (color.alpha <= 0f) {
            null
        } else {
            Shadow(
                radius = if (top) SearchCardTokens.TopShadowBlur else SearchCardTokens.ShadowBlur,
                color = color,
                offset = DpOffset(0.dp, if (top) SearchCardTokens.TopShadowY else SearchCardTokens.ShadowY),
            )
        }
    }
    Column(
        modifier
            .fillMaxWidth()
            // A tap on a card's header or edge does nothing (the space around cards closes).
            .pointerInput(Unit) { detectTapGestures { } }
            .then(if (shadow != null) Modifier.dropShadow(shape, shadow) else Modifier)
            .clip(shape)
            .background(colors.card)
            .border(SearchCardTokens.Edge, colors.edge, shape),
        content = content,
    )
}

/**
 * More cards than fit: the stack scrolls inside, and its top edge fades out over [FADE] (only
 * then). Once everything fits again the fade stays until a card fading out up there is gone
 * ([CARD_FADE_OUT_MS]), or it would show whole for its last frames. Read while drawing only.
 */
@Composable
private fun Modifier.topFade(list: LazyListState): Modifier {
    var masked by remember { mutableStateOf(false) }
    LaunchedEffect(list) {
        snapshotFlow { list.canScrollForward }.collectLatest { over ->
            if (!over) delay(CARD_FADE_OUT_MS.toLong())
            masked = over
        }
    }
    return this
        // Offscreen only while it fades (the mask needs it); read while drawing the layer.
        .graphicsLayer {
            compositingStrategy = if (list.canScrollForward || masked) CompositingStrategy.Offscreen else CompositingStrategy.Auto
        }
        .drawWithContent {
            drawContent()
            // Reverse layout: "forward" is up, towards the less relevant cards.
            // Read directly too: the frame it starts overflowing is already faded.
            if (list.canScrollForward || masked) {
                val h = FADE.toPx()
                drawRect(
                    Brush.verticalGradient(0f to Color.Transparent, 1f to Color.Black, endY = h),
                    size = Size(size.width, h),
                    blendMode = BlendMode.DstIn,
                )
            }
        }
}

/** The status bar's height even while it is hidden, or the camera cutout if taller. */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun statusTop(): WindowInsets =
    WindowInsets.statusBarsIgnoringVisibility.union(WindowInsets.displayCutout).only(WindowInsetsSides.Top)

private val SHADOW_ROOM = 20.dp
private val FADE = 24.dp
private val PRIVATE_NOTICE_ESTIMATE = 72.dp
private const val CARD_FADE_IN_MS = 160
private const val CARD_FADE_OUT_MS = 120
private const val PLACEMENT_STIFFNESS = 500f
private const val ESSENTIALS_PER_ROW = 4
