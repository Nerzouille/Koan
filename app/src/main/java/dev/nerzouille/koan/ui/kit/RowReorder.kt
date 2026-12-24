package dev.nerzouille.koan.ui.kit

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animate
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LocalPinnableContainer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.zIndex
import dev.nerzouille.koan.ui.theme.Motion
import dev.nerzouille.koan.ui.theme.SpacesTokens
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Hold a row and drag it, for any list of same-height rows (Settings › Spaces, the landscape
 * sidebar): the drag state. [from] is the lifted row and [dragPx] how far it is; each row has its
 * slide (rows) and landing offset (px); [pending] is the dropped order until Room has it. Kept
 * together so a drop changes them all in one snapshot: no frame with a row at its new place and its
 * old offset. The rows wear [reorderLift] and [reorderDrag]; the arithmetic is [ListReorder]'s.
 */
@Stable
class RowReorder(private val scope: CoroutineScope) {
    private var pending by mutableStateOf<List<String>?>(null)
    var from by mutableIntStateOf(-1)
        private set
    var dragPx by mutableFloatStateOf(0f)
    var rowPx by mutableFloatStateOf(0f)
        internal set
    private val shifts = mutableStateMapOf<String, Float>()
    private val landing = mutableStateMapOf<String, Float>()

    /** Bumped for the dropped row only: its touch state (the pressed highlight held since the long press) starts fresh. */
    val drops = mutableStateMapOf<String, Int>()

    /** The finger has left the place where it lifted the row. */
    var dragging by mutableStateOf(false)
        internal set

    /** [stored] in the order to show now: the dropped one until Room has it ([ListReorder.shown]). */
    fun <T> shown(stored: List<T>, id: (T) -> String): List<T> {
        val (order, still) = ListReorder.shown(stored, pending, id)
        if (still != pending) pending = still
        return order
    }

    fun target(count: Int) = ListReorder.target(from, dragPx, rowPx, count)

    /** Each row's offset while nothing is lifted (sliding aside, or easing into its slot after a drop). */
    internal fun offset(key: String) = (shifts[key] ?: 0f) * rowPx + (landing[key] ?: 0f)

    /** Dropped, and not in its slot yet. */
    internal fun lands(key: String) = (landing[key] ?: 0f) != 0f

    internal fun lift(i: Int) {
        from = i
        dragPx = 0f
        dragging = false
    }

    /** Slides the row at [i] aside for the lifted one; a frame left over from before a drop never undoes its reset. */
    internal suspend fun slide(key: String, i: Int, to: Int) {
        if (from < 0) return
        animate(shifts[key] ?: 0f, ListReorder.shift(i, from, to).toFloat(), animationSpec = Motion.CardSlot) { v, _ ->
            if (from >= 0) shifts[key] = v
        }
    }

    /** All in one snapshot: the new order, no slides, the dropped row where the finger left it, easing in from there. */
    internal fun drop(key: String, order: List<String>, onReorder: (List<String>) -> Unit) {
        val start = from
        val end = target(order.size)
        val residual = dragPx - (end - start) * rowPx
        if (end != start) {
            val moved = ListReorder.moved(order, start, end)
            pending = moved
            onReorder(moved)
        }
        landing[key] = residual
        scope.launch { animate(residual, 0f, animationSpec = Motion.Drop) { v, _ -> landing[key] = v } }
        cancel(key)
    }

    internal fun cancel(key: String) {
        shifts.clear()
        from = -1
        dragPx = 0f
        dragging = false
        drops[key] = (drops[key] ?: 0) + 1
    }
}

@Composable
fun rememberRowReorder(): RowReorder {
    val scope = rememberCoroutineScope()
    return remember { RowReorder(scope) }
}

/**
 * How the row [key] of [keys] (the shown order) moves: lifted under the finger, sliding aside for
 * the lifted one, easing into its slot. Above every other row from the lift to the end of the drop:
 * it goes on the list's own item (or the column's own child), never on something inside it. [surface]: its
 * background while lifted, corners [radius], as wide as the row or [width] of it.
 */
@Composable
fun Modifier.reorderLift(
    drag: RowReorder,
    keys: List<String>,
    key: String,
    radius: Dp,
    surface: () -> Color,
    width: (() -> Dp)? = null,
): Modifier {
    val i = keys.indexOf(key)
    val from = drag.from
    val to = if (from >= 0) drag.target(keys.size) else -1
    val lifted = i == from
    val lift = remember { Animatable(0f) }
    // Above the others until it is in its slot. Derived: read once per change, not per frame.
    val above by remember(drag, key) { derivedStateOf { lift.value > 0f || drag.lands(key) } }
    LaunchedEffect(from, to) { drag.slide(key, i, to) }
    LaunchedEffect(lifted) { lift.animateTo(if (lifted) 1f else 0f, if (lifted) Motion.Lift else Motion.Drop) }
    // In a lazy list, the lifted row stays composed (its gesture with it) once its own place scrolls away.
    val pinnable = LocalPinnableContainer.current
    if (lifted) {
        DisposableEffect(pinnable) {
            val held = pinnable?.pin()
            onDispose { held?.release() }
        }
    }
    return this
        .zIndex(if (lifted || above) 1f else 0f)
        .onSizeChanged { drag.rowPx = it.height.toFloat() }
        .graphicsLayer {
            translationY = if (lifted) drag.dragPx else drag.offset(key)
            val s = 1f + SpacesTokens.LIFT_SCALE * lift.value
            scaleX = s
            scaleY = s
            shadowElevation = SpacesTokens.LiftShadow.toPx() * shadowPart(lift.value)
            shape = if (width == null) RoundedCornerShape(radius) else RowPart(width().toPx(), radius.toPx())
        }
        // Opaque while it has a shadow (a see-through row shows its shadow through it as a grey
        // ring), then fading out: nothing stays behind the row once it lands.
        .drawBehind {
            if (lift.value > 0f) {
                val shown = if (width == null) size else size.copy(width = width().toPx())
                drawRoundRect(surface(), size = shown, cornerRadius = CornerRadius(radius.toPx()), alpha = backgroundPart(lift.value))
            }
        }
}

/**
 * The gesture: hold, then drag; [onReorder] gets every key in the new order. [onHold]: held and let
 * go without moving past the touch slop; the row then only starts to move past it. After a
 * `clickable` in the chain, so a hold is never a tap too.
 */
@Composable
fun Modifier.reorderDrag(
    drag: RowReorder,
    keys: List<String>,
    key: String,
    enabled: Boolean,
    onHold: (() -> Unit)? = null,
    /** The rows keep their places: only [onHold]. */
    fixed: Boolean = false,
    onReorder: (List<String>) -> Unit,
): Modifier {
    val view = LocalView.current
    // A row's gesture starts at its first touch and outlives recompositions: it reads the order
    // through this, never the one from when it started (a later drag would lift the wrong row).
    val current by rememberUpdatedState(keys)
    val reorder by rememberUpdatedState(onReorder)
    val hold by rememberUpdatedState(onHold)
    return pointerInput(key, enabled, fixed) {
        if (!enabled) return@pointerInput
        var moved = Offset.Zero
        detectDragGesturesAfterLongPress(
            onDragStart = {
                moved = Offset.Zero
                drag.lift(current.indexOf(key))
                drag.dragging = hold == null
                KoanHaptics.hold(view)
            },
            onDrag = { change, amount ->
                change.consume()
                moved += amount
                if (fixed) return@detectDragGesturesAfterLongPress
                if (drag.dragging) {
                    val before = drag.target(current.size)
                    drag.dragPx += amount.y
                    if (drag.target(current.size) != before) KoanHaptics.tick(view)
                } else if (moved.getDistance() > viewConfiguration.touchSlop) {
                    drag.dragging = true
                    // Only what is past the slop: the row starts from its place, no jump.
                    drag.dragPx = moved.y * (1f - viewConfiguration.touchSlop / moved.getDistance())
                }
            },
            onDragEnd = {
                if (drag.dragging) drag.drop(key, current, reorder) else drag.cancel(key)
                if (moved.getDistance() <= viewConfiguration.touchSlop) hold?.invoke()
            },
            onDragCancel = { drag.cancel(key) },
        )
    }
}

/**
 * Scrolls [list] while the lifted row is held against its top or bottom edge, the row staying under
 * the finger. [top]: the lifted row's place in the list's viewport when it was lifted (px).
 */
@Composable
fun ReorderAutoScroll(drag: RowReorder, list: LazyListState, top: () -> Float?) {
    val step = with(LocalDensity.current) { SpacesTokens.LiftScrollStep.toPx() }
    LaunchedEffect(drag.from >= 0) {
        if (drag.from < 0) return@LaunchedEffect
        val start = top() ?: return@LaunchedEffect
        var scrolled = 0f
        while (true) {
            withFrameNanos { }
            val y = start + drag.dragPx - scrolled
            val bottom = list.layoutInfo.viewportSize.height - drag.rowPx
            val by = when {
                !drag.dragging -> 0f
                y < 0f -> -step
                y > bottom -> step
                else -> 0f
            }
            if (by == 0f) continue
            val done = list.scrollBy(by)
            scrolled += done
            drag.dragPx += done
        }
    }
}

/** A lifted row's shadow, by lift: all gone by half-way down, while its background is still opaque. */
internal fun shadowPart(lift: Float) = ((lift - HALF) / HALF).coerceIn(0f, 1f)

/** A lifted row's background, by lift: opaque until its shadow is gone ([shadowPart]), then fading out. */
internal fun backgroundPart(lift: Float) = (lift / HALF).coerceIn(0f, 1f)

private const val HALF = 0.5f
