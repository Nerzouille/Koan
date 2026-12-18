package dev.nerzouille.koan.ui.search

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import dev.nerzouille.koan.search.QueryKind
import dev.nerzouille.koan.search.Scope
import dev.nerzouille.koan.search.SearchEngine
import dev.nerzouille.koan.search.Shortcut
import dev.nerzouille.koan.search.TopHit
import dev.nerzouille.koan.search.parseQuery
import dev.nerzouille.koan.search.queryKind
import dev.nerzouille.koan.ui.kit.rememberAnimationsOff
import dev.nerzouille.koan.ui.overview.Favicon
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.SearchCardTokens
import dev.nerzouille.koan.ui.theme.SearchTokens
import kotlinx.coroutines.flow.collectLatest
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * New sheet, "@": the engine picker and the field's tray, one element in motion. [pos]:
 * - 0 → 1 ("@" typed): the cards fade out, the picker comes in as a card of its own as they are
 *   almost gone, and settles onto the tray in one travel, the gap and the corners where they meet
 *   closing as it lands: one surface;
 * - 1 → 2 (an engine picked): it lifts off the tray and becomes the "Search …" top-hit card:
 *   narrower, its height down to the top hit's, its corners the cards', the engine's tile moving
 *   into the top hit's icon, the rest cross-fading into its title. At 2 the stack's own card takes
 *   over (drawn the same).
 * Played backwards to undo. One time curve over the whole way (fast start, settling), every shape
 * a plain function of [pos]: no stop on the way, no slow start back. The dock draws the surfaces
 * (drawSearchTray), [SearchPicker] the content. Positions are px from the tray's resting top
 * edge, up negative. Read in draw, layers and placement only.
 */
@Stable
class PickerMorph internal constructor(
    private val anim: Animatable<Float, AnimationVector1D>,
    internal val height: Animatable<Float, AnimationVector1D>,
) {
    val pos: Float get() = anim.value

    /** The picker's height as shown (px): follows its measured height, animated as it filters. */
    val heightPx: Float get() = height.value
    internal var measuredPx by mutableFloatStateOf(0f)

    internal var gapPx = 0f
    internal var slidePx = 0f
    internal var sidePx = 0f
    internal var trayRadiusPx = 0f
    internal var cardRadiusPx = 0f
    internal var topRowPx = 0f
    internal var aboveFieldPx = 0f

    /** The picker's surface is drawn (between the cards and the stack's own top hit). */
    fun drawn(): Boolean = pos > 0f && pos < 2f && heightPx > 0f

    /** The stack's cards: fading out as the picker comes, hidden while it becomes the top hit. */
    fun cardsAlpha(): Float = when {
        pos >= 2f -> 1f
        pos > 1f -> 0f
        else -> 1f - span(pos, 0f, CARDS_END)
    }

    /** The picker card's surface and its content come in. */
    fun surfaceAlpha(): Float = if (pos > 1f) 1f else span(pos, APPEAR_START, APPEAR_END)

    /** The picker's own content: in with the surface, out as it becomes the top hit. */
    fun pickerAlpha(): Float = if (pos > 1f) 1f - span(b, 0f, PICKER_OUT) else surfaceAlpha()

    /** The top hit's title and subtitle, cross-fading in. */
    fun hitAlpha(): Float = span(b, HIT_IN, 1f)

    /** The engine's tile on its way to the top hit's icon: 0 … 1 (there before the title is in). */
    fun share(): Float = FastOutSlowInEasing.transform(span(b, 0f, SHARE_END))

    /** 1 while card and tray are one (corners square where they meet), 0 apart. */
    fun joined(): Float = if (pos <= 1f) span(travel, JOIN_START, LAND) else 1f - span(b, SPLIT_START, SPLIT_END)

    /** The two edges where card and tray meet: gone while they are one. */
    fun jointEdges(): Float = if (pos <= 1f) 1f - span(travel, JOIN_START, EDGE_END) else span(b, SPLIT_START, SPLIT_END)

    fun cardBottom(): Float = if (pos <= 1f) -(gapPx + slidePx) * (1f - landing) else -aboveFieldPx * b

    fun cardTop(): Float = if (pos <= 1f) {
        cardBottom() - heightPx - gapPx * (1f - landing)
    } else {
        cardBottom() - (heightPx + (topRowPx - heightPx) * b)
    }

    val cardInset: Float get() = if (pos <= 1f) 0f else sidePx * b

    val cardTopRadius: Float get() = if (pos <= 1f) trayRadiusPx else trayRadiusPx + (cardRadiusPx - trayRadiusPx) * b

    val cardBottomRadius: Float get() = if (pos <= 1f) trayRadiusPx * (1f - joined()) else cardRadiusPx * (1f - joined())

    /** The card's shadow: cast upward on the tray, downward as the top hit (−1 … 1). */
    val shadowDir: Float get() = if (pos <= 1f) -1f else -1f + 2f * b

    private val b get() = (pos - 1f).coerceIn(0f, 1f)
    private val travel get() = span(pos.coerceIn(0f, 1f), APPEAR_START, 1f)

    /** The card's way down: it lands on the tray at LAND (still moving, not creeping the last pixels). */
    private val landing get() = span(travel, 0f, LAND)
}

private fun span(x: Float, from: Float, to: Float) = ((x - from) / (to - from)).coerceIn(0f, 1f)

/**
 * Plays towards [target] (0 the cards, 1 the picker, 2 an engine chosen); the final state at once
 * if animations are off. Straight from the cards to an engine, or from an engine back to the
 * cards, there is nothing to morph: the stack's own animations show it.
 */
@Composable
fun rememberPickerMorph(target: Int): PickerMorph {
    val anim = remember { Animatable(0f) }
    val height = remember { Animatable(0f) }
    val still = rememberAnimationsOff()
    val morph = remember(anim) { PickerMorph(anim, height) }
    with(LocalDensity.current) {
        morph.gapPx = FieldLayout.Gap.toPx()
        morph.slidePx = SLIDE.toPx()
        morph.sidePx = SearchCardTokens.Side.toPx()
        morph.trayRadiusPx = FieldLayout.TrayRadius.toPx()
        morph.cardRadiusPx = SearchCardTokens.Radius.toPx()
        morph.topRowPx = SearchCardTokens.TopRow.toPx()
        morph.aboveFieldPx = SearchCardTokens.AboveField.toPx()
    }
    LaunchedEffect(target) {
        val to = target.toFloat()
        val now = anim.value
        when {
            still -> anim.snapTo(to)
            target == 2 && now < 0.5f -> anim.snapTo(to)
            target == 0 && now > 1f -> anim.snapTo(to)
            else -> {
                val ms = (PICK_MS * abs(to - now)).roundToInt()
                if (ms > 0) anim.animateTo(to, tween(ms, easing = LinearOutSlowInEasing)) else anim.snapTo(to)
            }
        }
    }
    // The height follows what the picker measures: at once while it isn't shown, else animated.
    LaunchedEffect(morph) {
        snapshotFlow { morph.measuredPx }.collectLatest { m ->
            if (still || morph.pos <= 0f || height.value <= 0f) {
                height.snapTo(m)
            } else {
                height.animateTo(m, tween(HEIGHT_MS, easing = FastOutSlowInEasing))
            }
        }
    }
    return morph
}

/**
 * What the picker filters by ("wi" for "@wi", "" for "@" or the field's chip tapped), or null
 * when it doesn't show: no "@" being typed, or nothing matches.
 */
fun pickerTyped(field: SearchField, shortcuts: List<Shortcut>): String? {
    if (field.choosingEngine) return ""
    val parsed = parseQuery(field.typed, shortcuts)
    val typed = parsed.rest
    val pickable = queryKind(field.typed, field.edited, parsed) == QueryKind.Picking &&
        (shortcuts.any { pickMatch(typed, it.key, it.label) } || Scope.entries.any { pickMatch(typed, it.key, it.label) })
    return typed.takeIf { pickable }
}

/** Where the picker's tiles are, for the chosen engine's tile to move from (no state: read in draw). */
internal class PickerSlots {
    var root: LayoutCoordinates? = null
    val tiles = HashMap<String, LayoutCoordinates>()

    /** [key]'s tile in the picker's own coordinates. */
    fun tile(key: String): Rect? {
        val r = root?.takeIf { it.isAttached }
        val t = tiles[key]?.takeIf { it.isAttached }
        return if (r != null && t != null) r.localBoundingBoxOf(t, clipBounds = false) else null
    }
}

/**
 * The picker's content above the bar, on the surface the dock draws for it, and (on its way to
 * the top hit) the top hit's title and the engine's tile moving into its icon; all clipped to the
 * card. Built as soon as the sheet opens (off screen until it shows), so "@" only moves things.
 */
@Composable
fun SearchPicker(
    open: Boolean,
    morph: PickerMorph,
    field: SearchField,
    engine: SearchEngine,
    shortcuts: List<Shortcut>,
    actions: SearchActions,
) {
    if (!open) return
    val latestShortcuts by rememberUpdatedState(shortcuts)
    val typed by remember { derivedStateOf { pickerTyped(field, latestShortcuts) } }
    val last = remember { arrayOf("") }
    typed?.let { last[0] = it }
    // The engine the picker becomes (kept while it goes back to the picker).
    val chosenNow by remember { derivedStateOf { parseQuery(field.typed, latestShortcuts).shortcut ?: field.tokenShortcut } }
    val chosenHeld = remember { arrayOfNulls<Shortcut>(1) }
    chosenNow?.let { chosenHeld[0] = it }
    val visible by remember { derivedStateOf { morph.drawn() } }
    val sharing by remember { derivedStateOf { morph.pos > 1f && morph.pos < 2f } }
    val chosen = chosenHeld[0]
    val slots = remember { PickerSlots() }
    val density = LocalDensity.current
    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime).only(WindowInsetsSides.Bottom))
                .padding(bottom = FieldLayout.TrayTop)
                .fillMaxWidth()
                // Off screen while it doesn't show: laid out (measured, its icons loaded), never touched.
                .layout { measurable, constraints ->
                    val p = measurable.measure(constraints)
                    layout(p.width, p.height) { p.place(0, if (visible) 0 else OFFSCREEN_PX) }
                }
                // The card's bounds; the container's bottom is the tray's resting top edge.
                .drawWithContent {
                    val inset = morph.cardInset
                    clipRect(inset, size.height + morph.cardTop(), size.width - inset, size.height + morph.cardBottom()) {
                        this@drawWithContent.drawContent()
                    }
                },
        ) {
            // The chosen engine's tile moving under the picker: the tile's own lines ("YouTube",
            // "@yt") stay laid out in place and fade with the rest, never covered, never popping in.
            if (sharing && chosen != null) SharedTile(morph, slots, chosen, density)
            Picker(
                last[0], engine, shortcuts, actions,
                Modifier
                    .align(Alignment.BottomCenter)
                    .onSizeChanged { morph.measuredPx = it.height.toFloat() }
                    .graphicsLayer {
                        alpha = morph.pickerAlpha()
                        // Its top on the card's top.
                        translationY = size.height + morph.cardTop()
                    }
                    .onPlaced { slots.root = it },
                surface = false,
                hidden = if (sharing) chosen?.key else null,
                slots = slots,
            )
            if (sharing && chosen != null) {
                val hit = remember(chosen) {
                    TopHit(TopHit.Kind.Prompt, "Search ${chosen.label}", "Type to search ${chosen.label}", "", chosen.home)
                }
                Box(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .padding(start = SearchCardTokens.Side, end = SearchCardTokens.Side, bottom = SearchCardTokens.AboveField)
                        .fillMaxWidth()
                        .height(SearchCardTokens.TopRow)
                        .graphicsLayer { alpha = morph.hitAlpha() },
                ) { TopHitRow(hit, actions, hideIcon = true) }
            }
        }
    }
}

/**
 * The chosen engine's tile on its way into the top hit's icon: its background (drawn) from the
 * tile's bounds to the icon's, its favicon moved and scaled (layer). Laid out where the icon ends.
 */
@Composable
private fun androidx.compose.foundation.layout.BoxScope.SharedTile(
    morph: PickerMorph,
    slots: PickerSlots,
    chosen: Shortcut,
    density: androidx.compose.ui.unit.Density,
) {
    val palette = KoanTheme.colors
    val t = SearchCardTokens
    // The icon's place in the container, from its bottom-left (the tray's resting top edge).
    val (iconLeft, iconFromRest) = with(density) {
        (t.Side + t.Padding).toPx() to (t.AboveField + (t.TopRow + t.TopIcon) / 2).toPx()
    }
    val tileRadius = with(density) { SearchTokens.GroupRadius.toPx() }
    val iconRadius = with(density) { SearchCardTokens.TopIconRadius.toPx() }
    val fromFav = with(density) { SearchTokens.Favicon.toPx() }
    val toFav = with(density) { SearchCardTokens.TopGlyph.toPx() }
    val rowPad = with(density) { SearchTokens.RowPadding.toPx() }
    // The tile in this box's coordinates: picker coordinates moved by the picker's place (its top on
    // the card's top) and this box's (the icon's).
    fun start(): Rect? = slots.tile(chosen.key)?.translate(Offset(-iconLeft, morph.cardTop() + iconFromRest))
    Box(
        Modifier
            .align(Alignment.BottomStart)
            .padding(start = t.Side + t.Padding, bottom = t.AboveField + (t.TopRow - t.TopIcon) / 2)
            .size(t.TopIcon)
            .drawBehind {
                val s = morph.share()
                val from = start() ?: return@drawBehind
                val r = lerp(from, Rect(Offset.Zero, size), s)
                val corner = CornerRadius(tileRadius + (iconRadius - tileRadius) * s)
                drawRoundRect(palette.GroupedRow, r.topLeft, Size(r.width, r.height), corner)
            },
        contentAlignment = Alignment.Center,
    ) {
        Favicon(
            chosen.home, SearchCardTokens.TopGlyph,
            modifier = Modifier.graphicsLayer {
                val s = morph.share()
                val from = start()
                if (from != null) {
                    // Its centre from the tile's favicon (RowPadding in, centred) to the icon's.
                    val fromCenter = Offset(from.left + rowPad + fromFav / 2f, from.center.y)
                    val toCenter = Offset(size.width / 2f, size.height / 2f)
                    translationX = (fromCenter.x - toCenter.x) * (1f - s)
                    translationY = (fromCenter.y - toCenter.y) * (1f - s)
                    val scale = fromFav / toFav + (1f - fromFav / toFav) * s
                    scaleX = scale
                    scaleY = scale
                }
            },
        )
    }
}

private const val PICK_MS = SearchTokens.PICK_MS
private const val HEIGHT_MS = SearchTokens.PICK_HEIGHT_MS

// 0 → 1: the cards are gone by CARDS_END; the picker comes in from APPEAR_START (the cards nearly
// gone) to APPEAR_END and travels down from APPEAR_START to 1, joining the tray from JOIN_START
// (its two edges there gone by EDGE_END).
private const val CARDS_END = 0.3f
private const val APPEAR_START = 0.22f
private const val APPEAR_END = 0.5f
private const val JOIN_START = 0.55f
private const val EDGE_END = 0.8f
private const val LAND = 0.95f

// 1 → 2: it parts from the tray (SPLIT_START … SPLIT_END), its content gone by PICKER_OUT, the top
// hit's title in from HIT_IN.
private const val SPLIT_START = 0.02f
private const val SPLIT_END = 0.35f
private const val PICKER_OUT = 0.5f
private const val HIT_IN = 0.35f
private const val SHARE_END = 0.6f

/** How far above its place the picker card starts as it comes in. */
private val SLIDE = 16.dp

private const val OFFSCREEN_PX = 100_000
