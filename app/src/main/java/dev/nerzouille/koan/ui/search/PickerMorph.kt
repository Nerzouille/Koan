package dev.nerzouille.koan.ui.search

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import dev.nerzouille.koan.search.QueryKind
import dev.nerzouille.koan.search.Scope
import dev.nerzouille.koan.search.SearchEngine
import dev.nerzouille.koan.search.Shortcut
import dev.nerzouille.koan.search.parseQuery
import dev.nerzouille.koan.search.queryKind
import dev.nerzouille.koan.ui.kit.rememberAnimationsOff
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * New sheet, "@": the engine picker joins the field's tray. One timeline, [progress] 0 … 1
 * ([PICK_MS] for the whole way, played backwards to undo):
 * 1. the cards shown fade out ([cardsOut]), all gone before the picker shows;
 * 2. the picker comes in as a card of its own, all corners round, [FieldLayout.Gap] above the
 *    tray: it fades in and settles down from [SLIDE] higher ([appear]);
 * 3. it merges with the tray ([merge]): the gap closes, the corners where they meet go square,
 *    one surface with one edge and one shadow.
 * The dock draws both surfaces (drawSearchTray), [SearchPicker] the content. Read in draw and
 * layers only.
 */
@Stable
class PickerMorph internal constructor(private val anim: Animatable<Float, AnimationVector1D>) {
    val progress: Float get() = anim.value

    /** The picker's content height (px), measured: its top gap, the engines and the scopes. */
    var heightPx by mutableFloatStateOf(0f)
        internal set
    internal var gapPx = 0f
    internal var slidePx = 0f

    /** 0 … 1: the cards fade out (linear, quick). */
    fun cardsOut(): Float = phase(0f, CARDS_END)

    /** 0 … 1: the picker card fades in and settles. */
    fun appear(): Float = FastOutSlowInEasing.transform(phase(CARDS_END, APPEAR_END))

    /** 0 … 1: the picker card and the tray become one surface. */
    fun merge(): Float = FastOutSlowInEasing.transform(phase(APPEAR_END, 1f))

    /**
     * Where the content sits (px) from its place on the merged surface (its bottom on the tray's
     * resting top edge): as a card, a gap above the tray plus the card's own bottom gap.
     */
    fun contentOffset(): Float = -2f * gapPx * (1f - merge()) - slidePx * (1f - appear())

    /** The picker card's bottom edge (px) from the tray's resting top edge. */
    fun cardBottomOffset(): Float = -gapPx * (1f - merge()) - slidePx * (1f - appear())

    private fun phase(from: Float, to: Float) = ((progress - from) / (to - from)).coerceIn(0f, 1f)
}

/** Plays the timeline towards [picking]; the final state at once if animations are off. */
@Composable
fun rememberPickerMorph(picking: Boolean): PickerMorph {
    val anim = remember { Animatable(0f) }
    val still = rememberAnimationsOff()
    val morph = remember(anim) { PickerMorph(anim) }
    with(LocalDensity.current) {
        morph.gapPx = FieldLayout.Gap.toPx()
        morph.slidePx = SLIDE.toPx()
    }
    LaunchedEffect(picking) {
        val to = if (picking) 1f else 0f
        if (still) {
            anim.snapTo(to)
        } else {
            // From wherever it is (a reversal mid-way): the time left for the distance left.
            val ms = (PICK_MS * abs(to - anim.value)).roundToInt()
            if (ms > 0) anim.animateTo(to, tween(ms, easing = LinearEasing)) else anim.snapTo(to)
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
    if (queryKind(field.typed, field.edited, parsed) != QueryKind.Picking) return null
    val typed = parsed.rest
    val pickable = shortcuts.any { pickMatch(typed, it.key, it.label) } || Scope.entries.any { pickMatch(typed, it.key, it.label) }
    return typed.takeIf { pickable }
}

/**
 * The picker's content (engines, scopes) above the bar, on the surface the dock draws for it:
 * placed where it ends on the merged surface (its bottom on the tray's resting top edge), moved
 * from there while it is a card ([PickerMorph.contentOffset]). While it leaves it keeps what it
 * last showed.
 */
@Composable
fun SearchPicker(open: Boolean, morph: PickerMorph, field: SearchField, engine: SearchEngine, shortcuts: List<Shortcut>, actions: SearchActions) {
    val latestShortcuts by rememberUpdatedState(shortcuts)
    val latestOpen by rememberUpdatedState(open)
    val typed by remember { derivedStateOf { if (latestOpen) pickerTyped(field, latestShortcuts) else null } }
    val shown by remember { derivedStateOf { typed != null || morph.progress > 0f } }
    val last = remember { arrayOf("") }
    typed?.let { last[0] = it }
    if (!shown) return
    Box(Modifier.fillMaxSize()) {
        Picker(
            last[0], engine, shortcuts, actions,
            Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime).only(WindowInsetsSides.Bottom))
                .padding(bottom = FieldLayout.TrayTop)
                .onSizeChanged { morph.heightPx = it.height.toFloat() }
                .graphicsLayer {
                    alpha = morph.appear()
                    translationY = morph.contentOffset()
                },
            surface = false,
        )
    }
}

/** The whole timeline (owner: 300–400 ms, no cut). */
private const val PICK_MS = 360

/** Its phases: the cards are gone by [CARDS_END], the picker card in by [APPEAR_END], then the merge. */
private const val CARDS_END = 0.25f
private const val APPEAR_END = 0.6f

/** How far above its place the picker card starts as it fades in. */
private val SLIDE = 16.dp
