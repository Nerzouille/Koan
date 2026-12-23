package dev.nerzouille.koan.ui.landscape

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import dev.nerzouille.koan.data.SidebarSide
import dev.nerzouille.koan.ui.overview.CardModel
import dev.nerzouille.koan.ui.theme.LandscapeTokens
import dev.nerzouille.koan.ui.theme.Motion
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Landscape draft (Design lab `landscape`, docs/design/LANDSCAPE_SPEC.md): the sidebar's state.
 * [open] 0 = collapsed (66dp), 1 = expanded (300dp), on the dock's bar morph spring; read in
 * layers and draw only. [moving] is true for the whole motion, so the page resizes once.
 */
@Stable
class SidebarState(private val scope: CoroutineScope, startExpanded: Boolean = false) {
    var expanded by mutableStateOf(startExpanded)
        private set
    var moving by mutableStateOf(false)
        private set
    private val anim = Animatable(if (startExpanded) 1f else 0f)
    val open: Float get() = anim.value

    /** The tab held and let go (HeldTabCard), and the top of its row on the screen (px). */
    var held by mutableStateOf<CardModel?>(null)
    var heldRowTop = 0f

    /** The panel's colour now, for what continues it: a lifted row, the camera's column during search. */
    var panel: () -> Color = { Color.Unspecified }

    /** Each space's list keeps its scroll while another one shows. */
    private val lists = HashMap<String, LazyListState>()
    fun list(space: String?): LazyListState = lists.getOrPut(space.orEmpty()) { LazyListState() }

    /** On the right side of the screen (Settings › Sidebar side, [place]). */
    var onRight by mutableStateOf(false)
        private set

    /** The camera hole's inset on the sidebar's side (0 when it is on the other one), live. */
    var cutout by mutableStateOf(0.dp)

    /** The side it is on, with the camera hole's insets as they are now: turning the phone over moves the hole. */
    fun place(side: SidebarSide, holeLeft: Dp, holeRight: Dp) {
        onRight = side.onRight(holeLeft.value, holeRight.value)
        cutout = if (onRight) holeRight else holeLeft
    }

    /** What the hole adds to the panel: the content starts past it, the background runs under it. */
    val cutoutExtra: Dp get() =
        if (cutout == 0.dp) 0.dp else (cutout + LandscapeTokens.CutoutGap - LandscapeTokens.EdgeInset).coerceAtLeast(0.dp)

    /** Search, 0 closed … 1 open (LandscapeSearch): the panel is gone while it is open, and the pill is its field. */
    var search: () -> Float = { 0f }

    // The address pill and the collapsed search circle, where they are on the screen.
    internal var expandedPill: LayoutCoordinates? = null
    internal var collapsedPill: LayoutCoordinates? = null

    /** What the search field grows from. */
    fun pill(): LayoutCoordinates? = (if (expanded) expandedPill else collapsedPill)?.takeIf { it.isAttached }

    private var motion: Job? = null

    fun toggle() {
        expanded = !expanded
        // Set here, not in the coroutine: the first frame already has the motion's layout. A second
        // toggle on the way cancels the first motion, which then leaves [moving] alone.
        moving = true
        motion?.cancel()
        motion = scope.launch {
            anim.animateTo(if (expanded) 1f else 0f, Motion.Overview)
            moving = false
        }
    }

    /** Folded for the ⋯ menu's panel ([makeRoom]): it opens again after. */
    private var folded = false

    /** The ⋯ menu's panel is open ([on]) beside it: an expanded sidebar collapses meanwhile. */
    fun makeRoom(on: Boolean) {
        val turn = if (on) expanded else folded && !expanded
        folded = on && (expanded || folded)
        if (turn) toggle()
    }

    /** The panel's width now. */
    fun width(): Dp = lerp(LandscapeTokens.CollapsedWidth, LandscapeTokens.ExpandedWidth, open) + cutoutExtra

    /**
     * How far the tab list sits below its laid-out place: while moving, the tools have their
     * expanded height (one row), and the list slides from under the two stacked buttons. So the
     * layout changes only at the collapsed end, where both places are the same. [laidOutMoving]:
     * [moving] as read by the composition that laid it out; read in the layer, it would change a
     * frame before the layout does, and the list would jump for that frame. [essentials]: what they
     * add above the rows, when they are on screen; they take about the place ⋯ leaves, so the rows
     * hardly move.
     */
    fun listShift(laidOutMoving: Boolean, essentials: Dp = 0.dp): Dp =
        if (laidOutMoving) (LandscapeTokens.StackedToolsExtra - essentials) * (1f - open) else 0.dp

    /** The width the page leaves room for: the narrow one while moving, so it resizes once (at the start or end). */
    val pageInset: Dp get() = (if (expanded && !moving) LandscapeTokens.ExpandedWidth else LandscapeTokens.CollapsedWidth) + cutoutExtra
}

/** Measured [extra] taller than its place, which it keeps: the rest hangs below. */
internal fun Modifier.tallerBy(extra: Dp): Modifier = layout { measurable, constraints ->
    val height = constraints.maxHeight + extra.roundToPx()
    val p = measurable.measure(constraints.copy(minHeight = height, maxHeight = height))
    layout(p.width, constraints.maxHeight) { p.place(0, 0) }
}
