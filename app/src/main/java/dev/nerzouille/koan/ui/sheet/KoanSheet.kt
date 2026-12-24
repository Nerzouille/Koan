package dev.nerzouille.koan.ui.sheet

import android.view.View
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imeAnimationTarget
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import dev.nerzouille.koan.ui.kit.DragHandle
import dev.nerzouille.koan.ui.kit.KoanHaptics
import dev.nerzouille.koan.ui.kit.awaitSlop
import dev.nerzouille.koan.ui.kit.dragUntilUp
import dev.nerzouille.koan.ui.sideBars
import dev.nerzouille.koan.ui.theme.CardTokens
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.Motion
import dev.nerzouille.koan.ui.theme.SheetTokens
import dev.nerzouille.koan.ui.topSafe
import kotlin.math.abs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * The pages of a sheet: a root and the pages pushed on it. A pushed page slides in from the right
 * at the sheet's height, the one under it trails; Back pops it. [pos] (the page on screen, between
 * two while sliding) is read in layers only.
 */
@Stable
class SheetNav<T : Any>(private val scope: CoroutineScope, private val root: T) {
    val pages = mutableStateListOf(root)

    /** The page that takes input: the last pushed one, even while it is still sliding. */
    var depth by mutableIntStateOf(0)
        private set
    private val slide = Animatable(0f)
    val pos: Float get() = slide.value
    private var job: Job? = null

    fun push(page: T) {
        // A page still sliding out is dropped first.
        while (pages.lastIndex > depth) pages.removeAt(pages.lastIndex)
        pages.add(page)
        depth = pages.lastIndex
        go()
    }

    /** False when already on the root. */
    fun pop(): Boolean {
        if (depth == 0) return false
        depth -= 1
        go()
        return true
    }

    /** [page] and the pages above it go at once, no slide (Passwords locked in the background). */
    fun dropFrom(page: T) {
        val i = pages.indexOf(page)
        if (i <= 0) return
        job?.cancel()
        depth = minOf(depth, i - 1)
        while (pages.lastIndex >= i) pages.removeAt(pages.lastIndex)
        val to = depth.toFloat()
        job = scope.launch { slide.snapTo(to) }
    }

    /** Back to the root at once (the sheet closed). */
    fun reset() {
        job?.cancel()
        depth = 0
        pages.clear()
        pages.add(root)
        job = scope.launch { slide.snapTo(0f) }
    }

    private fun go() {
        job?.cancel()
        val to = depth
        job = scope.launch {
            slide.animateTo(to.toFloat(), Motion.SheetPush)
            while (pages.lastIndex > to) pages.removeAt(pages.lastIndex)
        }
    }
}

/** Page [i] of a [SheetNav] at [pos]: the one on top slides from the right edge, the one it covers trails behind. */
internal fun GraphicsLayerScope.pushed(i: Int, pos: Float) {
    val f = i - pos
    translationX = size.width * if (f >= 0f) f else f * SheetTokens.PUSH_PARALLAX
    alpha = if (abs(f) >= 1f) 0f else 1f
}

/** What a sheet page needs to know: whether it is the one taking input, and how to go back. */
class SheetPageScope(val interactive: Boolean, val onBack: () -> Unit)

/**
 * A sheet over the page (the ⋯ menu): it slides up from the bottom edge to its compact detent,
 * dims the page, and moves with the same detents and gestures as the pins drawer ([SheetState]).
 * Pages pushed through [nav] slide in at the same height. Back pops a page, then closes; a tap
 * above the sheet closes it. Composed only while it shows. In landscape it keeps to the middle of
 * the page ([LocalOverlayArea]).
 */
@Composable
fun <T : Any> KoanSheet(
    state: SheetState,
    nav: SheetNav<T>,
    modifier: Modifier = Modifier,
    /** A sheet with a text field: the whole sheet rides up on the keyboard (read in layout/draw only). */
    liftWithKeyboard: Boolean = false,
    page: @Composable ColumnScope.(T, SheetPageScope) -> Unit,
) {
    val density = LocalDensity.current
    val windowPx = LocalWindowInfo.current.containerSize.height.toFloat()
    val area = LocalOverlayArea.current
    with(density) {
        state.fullCapPx = windowPx - WindowInsets.topSafe.getTop(density) - SheetTokens.FullTopGap.toPx()
        // Landscape is too short for a sheet half its height.
        state.compactCapPx = if (area == null) windowPx * SheetTokens.COMPACT_MAX_FRACTION else state.fullCapPx
        state.minStepPx = SheetTokens.MinDetentStep.toPx()
    }
    val shown by remember(state) { derivedStateOf { state.open || state.height > 0f } }
    // Closed: the next opening starts on the root page.
    LaunchedEffect(shown) { if (!shown) nav.reset() }
    if (!shown) return

    BackHandler { if (!nav.pop()) state.animateTo(Detent.Closed) }
    val view = LocalView.current
    val palette = KoanTheme.colors
    // In landscape [area] keeps the whole sheet clear of a bar on a side; else only its content is.
    val bars = if (area == null) WindowInsets.navigationBars else WindowInsets.navigationBars.only(WindowInsetsSides.Bottom)
    var heights by remember { mutableStateOf(IntArray(0)) }
    val liftPx = keyboardLift(liftWithKeyboard)
    LaunchedEffect(state, nav) {
        // Only once the page on screen has been measured: refitting to an unmeasured (0 px) page
        // would start settling the sheet to nothing.
        snapshotFlow { heights to nav.depth }.collect { (h, depth) -> if (depth < h.size) state.refit(h, depth) }
    }
    Box(
        modifier
            .fillMaxSize()
            .drawBehind { drawRect(palette.SheetScrim, alpha = state.progress) }
            .sheetGestures(state, view, area) { at ->
                at.y < size.height - state.height - liftPx() || area.beside(at, size.width, SheetTokens.SideMaxWidth, this)
            },
    ) {
        Layout(
            content = {
                nav.pages.forEachIndexed { i, p ->
                    key(i, p) {
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .background(palette.Dock)
                                .padding(top = SheetTokens.HandleZone)
                                .windowInsetsPadding(bars),
                        ) {
                            val back = remember(nav) { { nav.pop(); Unit } }
                            page(p, SheetPageScope(interactive = state.open && i == nav.depth, onBack = back))
                        }
                    }
                }
                DragHandle()
            },
            modifier = Modifier
                .fillMaxSize()
                .across(area, SheetTokens.SideMaxWidth)
                .graphicsLayer {
                    translationY = size.height - state.height - liftPx()
                    clip = true
                    shape = RoundedCornerShape(topStart = SheetTokens.TopRadius, topEnd = SheetTokens.TopRadius)
                }
                .background(palette.Dock),
        ) { measurables, constraints ->
            val loose = constraints.copy(minHeight = 0, maxHeight = Constraints.Infinity)
            // A pushed page is at least as tall as the root: the sheet keeps its height.
            val handle = measurables.last().measure(Constraints())
            val pageMeasurables = measurables.dropLast(1)
            val root = pageMeasurables.firstOrNull()?.measure(loose)
            val rest = pageMeasurables.drop(1).map { it.measure(loose.copy(minHeight = root?.height ?: 0)) }
            val placeables = listOfNotNull(root) + rest
            val measured = IntArray(placeables.size) { placeables[it].height }
            if (!measured.contentEquals(heights)) heights = measured
            layout(constraints.maxWidth, constraints.maxHeight) {
                placeables.forEachIndexed { i, p ->
                    p.placeWithLayer(0, 0, zIndex = i.toFloat()) {
                        pushed(i, nav.pos)
                        translationY = -if (i == nav.depth) state.scroll else 0f
                    }
                }
                handle.place((constraints.maxWidth - handle.width) / 2, 0, zIndex = placeables.size.toFloat())
            }
        }
    }
}

/**
 * A small floating card (confirmations, permission prompts, the link menu): sized to its content,
 * side margins, the page dimmed behind it. It rises from the bottom edge with the sheets' spring
 * and closes with a drag down (its [DragHandle] says so), a tap outside or Back. Never the brand
 * gradient. In landscape it keeps to the middle of the page ([LocalOverlayArea]), and one taller
 * than the screen scrolls.
 *
 * [still]: the link card. It stands out more (scrim, surface, edge), is half way up the screen in
 * landscape, and no finger moves it (no handle), unless the keyboard leaves it too little room.
 * [maxWidth]: there.
 */
@Composable
fun KoanCard(
    state: SheetState,
    modifier: Modifier = Modifier,
    still: Boolean = false,
    maxWidth: Dp = SheetTokens.SideMaxWidth,
    content: @Composable ColumnScope.(interactive: Boolean) -> Unit,
) {
    val density = LocalDensity.current
    val windowPx = LocalWindowInfo.current.containerSize.height.toFloat()
    val area = LocalOverlayArea.current
    val marginPx = with(density) { SheetTokens.CardMargin.toPx() }
    val imeInsets = WindowInsets.ime
    val navInsets = WindowInsets.navigationBars
    // Above the keyboard when a field on the card has it up. Read where it is used (layout,
    // gestures), so the keyboard's slide moves the card without recomposing it.
    fun bottomPx() = marginPx + maxOf(imeInsets.getBottom(density), navInsets.getBottom(density))
    // One open detent: the card's own height, or in landscape all the room there is for it.
    val capPx = if (area == null) windowPx else windowPx - marginPx * 2 - keyboardOrBarPx()
    state.compactCapPx = capPx
    state.fullCapPx = capPx
    state.minStepPx = windowPx
    val shown by remember(state) { derivedStateOf { state.open || state.height > 0f } }
    if (!shown) return

    BackHandler { state.animateTo(Detent.Closed) }
    val view = LocalView.current
    val look = cardLook(still)
    var contentPx by remember { mutableIntStateOf(0) }
    LaunchedEffect(state, capPx) { snapshotFlow { contentPx }.collect { state.refit(intArrayOf(it), 0) } }
    /** What is left under a card [height] px tall at rest. */
    fun underPx(boxHeight: Int, height: Float) =
        if (still && area != null) maxOf(bottomPx(), (boxHeight - height) / 2f) else bottomPx()
    val cap = maxWidth + SheetTokens.CardMargin * 2
    Box(
        modifier
            .fillMaxSize()
            .drawBehind { drawRect(look.scrim, alpha = state.progress) }
            .sheetGestures(state, view, area, moves = { !still || contentPx > capPx }) { at ->
                val top = size.height - underPx(size.height, minOf(contentPx.toFloat(), capPx)) - state.height
                at.y < top || area.beside(at, size.width, maxWidth, this)
            },
    ) {
        Layout(
            content = {
                // The handle sits in the card's top padding: it says "drag me down" without moving the content.
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(CardShape)
                        .then(look.surface)
                        .cardContent(state, scrolls = area != null) { contentPx = it },
                ) {
                    Column(Modifier.fillMaxWidth().padding(SheetTokens.CardPadding)) { content(state.open) }
                    if (!still) DragHandle(Modifier.align(Alignment.TopCenter))
                }
            },
            modifier = Modifier.fillMaxSize().besideBars(area).across(area, cap),
        ) { measurables, constraints ->
            val side = marginPx.toInt()
            val tallest = if (area == null) constraints.maxHeight else capPx.toInt()
            val p = measurables.first().measure(Constraints(maxWidth = constraints.maxWidth - 2 * side, maxHeight = tallest))
            val under = underPx(constraints.maxHeight, p.height.toFloat())
            layout(constraints.maxWidth, constraints.maxHeight) {
                p.placeWithLayer(side, (constraints.maxHeight - under - p.height).toInt()) {
                    // Fully below the screen edge when closed, at rest at its height.
                    val shownFraction = if (p.height > 0) (state.height / p.height).coerceIn(0f, 1f) else 0f
                    translationY = (1f - shownFraction) * (p.height + under)
                }
            }
        }
    }
}

/** Clear of a navigation bar on a side; in landscape [area] already is. */
@Composable
private fun Modifier.besideBars(area: OverlayArea?): Modifier =
    if (area == null) windowInsetsPadding(WindowInsets.sideBars) else this

private val CardShape = RoundedCornerShape(SheetTokens.CardRadius)

private class CardLook(val scrim: Color, val surface: Modifier)

@Composable
private fun cardLook(still: Boolean): CardLook {
    val palette = KoanTheme.colors
    if (!still) return CardLook(palette.SheetScrim, Modifier.background(palette.Dock))
    val scrim = palette.SheetScrim.let { it.copy(alpha = it.alpha * SheetTokens.STILL_SCRIM) }
    return CardLook(scrim, Modifier.background(palette.Card).border(CardTokens.Hairline, palette.CardHairline, CardShape))
}

/** The keyboard's height once it is up or gone (never along its slide), or the navigation bar's. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun keyboardOrBarPx(): Int {
    val density = LocalDensity.current
    return maxOf(WindowInsets.imeAnimationTarget.getBottom(density), WindowInsets.navigationBars.getBottom(density))
}

/**
 * A card's content, its whole height told to [onHeight]. [scrolls]: laid out at that height even
 * when the card has less room, and moved by the sheet's own scroll ([SheetState.scroll]).
 */
private fun Modifier.cardContent(
    state: SheetState,
    scrolls: Boolean,
    onHeight: (Int) -> Unit,
): Modifier = layout { measurable, constraints ->
    val p = measurable.measure(if (scrolls) constraints.copy(maxHeight = Constraints.Infinity) else constraints)
    onHeight(p.height)
    layout(p.width, minOf(p.height, constraints.maxHeight)) {
        p.placeWithLayer(0, 0) { translationY = -state.scroll }
    }
}

/**
 * A sheet's vertical drags (the over-page sheet and the floating card; the drawer has its own in
 * BarGestures, with the same engine): up = toward full, down = toward compact then closed, a list
 * scrolls only in full. Sideways drags are left to the content. A tap [outside] the sheet closes it.
 * [moves] false: no drag, only that tap.
 *
 * Only while the sheet is open: once dismissed, as it slides out, it takes no touch, and they go
 * to the page under it. Caught mid-exit, a scroll of the page used to grab it and bring it back.
 */
private fun Modifier.sheetGestures(
    state: SheetState,
    view: View,
    area: OverlayArea?,
    moves: () -> Boolean = { true },
    outside: PointerInputScope.(Offset) -> Boolean,
): Modifier = if (state.open) sheetDrags(state, view, area, moves, outside) else this

private fun Modifier.sheetDrags(
    state: SheetState,
    view: View,
    area: OverlayArea?,
    moves: () -> Boolean = { true },
    outside: PointerInputScope.(Offset) -> Boolean,
): Modifier = pointerInput(state, area) {
    val fling = SheetTokens.FlingVelocity.toPx()
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        val tracker = VelocityTracker()
        tracker.addPosition(down.uptimeMillis, down.position)
        val beside = outside(down.position)
        val start = awaitSlop(down.id, tracker)
        if (start == null) {
            if (beside) state.animateTo(Detent.Closed)
            return@awaitEachGesture
        }
        if (start.horizontal || !moves()) return@awaitEachGesture

        state.grab()
        state.dragBy(start.change.positionChange().y)
        start.change.consume()
        var released = false
        try {
            val v = dragUntilUp(down.id, tracker) { state.dragBy(it.y) }.y
            released = true
            if (state.release(v, fling)) KoanHaptics.tick(view)
        } finally {
            if (!released) state.release(0f, fling)
        }
    }
}

/**
 * How far a sheet with a text field rides up: the keyboard's height above the navigation bar (the
 * page already pads for that bar), 0 when [enabled] is off. Read it in layout or draw only.
 */
@Composable
private fun keyboardLift(enabled: Boolean): () -> Float {
    val density = LocalDensity.current
    val ime = WindowInsets.ime
    val nav = WindowInsets.navigationBars
    return { if (enabled) (ime.getBottom(density) - nav.getBottom(density)).coerceAtLeast(0).toFloat() else 0f }
}
