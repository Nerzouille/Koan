package dev.nerzouille.koan.ui.landscape

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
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
import dev.nerzouille.koan.data.LandscapeLayout
import dev.nerzouille.koan.data.SidebarSide
import dev.nerzouille.koan.ui.overview.CardModel
import dev.nerzouille.koan.ui.sheet.SheetState
import dev.nerzouille.koan.ui.theme.BarTokens
import dev.nerzouille.koan.ui.theme.LandscapeTokens
import dev.nerzouille.koan.ui.theme.Motion
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Landscape (docs/design/LANDSCAPE_SPEC.md): the sidebar's state.
 * [open] 0 = collapsed (66dp), 1 = expanded (300dp), on the dock's bar morph spring; read in
 * layers and draw only. [moving] is true for the whole motion, so the page resizes once.
 *
 * Expanded, it folds for the ⋯ [menu]'s panel and unfolds as that goes, on the panel's own motion
 * (a finger's too). Only its looks: the page stays as wide as it is ([pageInset], [pageStart]).
 */
@Stable
class SidebarState(
    private val scope: CoroutineScope,
    startExpanded: Boolean = false,
    /** The rail's tab drawer lists its tabs with it: always open, every tab closes from its row. */
    val inDrawer: Boolean = false,
    /** The user expanded or collapsed it: kept for the next launch. */
    private val onToggle: (expanded: Boolean) -> Unit = {},
) {
    /** What the user chose, and its motion: the page's. */
    private var chosen by mutableStateOf(startExpanded)
    private var choosing by mutableStateOf(false)
    private var toggled = false
    private val anim = Animatable(if (startExpanded) 1f else 0f)

    /** lab/landscape: the design in use ([restore]). */
    var layout by mutableStateOf(LandscapeLayout.Expanded)
        private set

    /** Always narrow, but for find in page, whose field needs the width. */
    val rail: Boolean get() = layout != LandscapeLayout.Expanded

    /** The current tab whose icon is a ✕ for now (rail): the next tap on it closes it. */
    var armed by mutableStateOf<String?>(null)

    /** A tap on the current tab has nothing else to do: its page is what shows. */
    var canArm: () -> Boolean = { false }

    /** Tabs swiped away: their rows are already off, the list only closes the gap. */
    val swiped = mutableSetOf<String>()

    /** The ⋯ menu's panel, which comes out beside it. */
    var menu by mutableStateOf<SheetState?>(null)
    private val folds: Boolean get() = chosen && !choosing
    private val folding by derivedStateOf { menu?.let { it.progress > 0f && it.progress < 1f } == true }

    val expanded: Boolean get() = chosen && menu?.open != true
    val moving: Boolean get() = choosing || (folds && folding)
    val open: Float get() = if (folds) 1f - (menu?.progress ?: 0f) else anim.value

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

    /** What the camera hole or the navigation bar takes on the sidebar's side (0 when it is on the other one), live. */
    var cutout by mutableStateOf(0.dp)

    /**
     * The side it is on, with the camera hole's insets as they are now, and those of a navigation bar
     * on a side (3 buttons): turning the phone over moves both. Only the hole chooses the side.
     */
    fun place(side: SidebarSide, holeLeft: Dp, holeRight: Dp, barLeft: Dp = 0.dp, barRight: Dp = 0.dp) {
        onRight = side.onRight(holeLeft.value, holeRight.value)
        cutout = if (onRight) maxOf(holeRight, barRight) else maxOf(holeLeft, barLeft)
    }

    /** What that adds to the panel: the content starts past it, the background runs under it. */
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

    /** How it was left last time, at launch: there at once, unless it was toggled meanwhile. */
    suspend fun restore(expanded: Boolean, to: LandscapeLayout = layout) {
        // The rail is always narrow, and the released sidebar comes back from it as it was left.
        if (rail || to != layout) toggled = false
        layout = to
        armed = null
        val open = expanded && !rail
        if (toggled || open == chosen) return
        chosen = open
        anim.snapTo(if (open) 1f else 0f)
    }

    fun toggle() {
        toggled = true
        chosen = !chosen
        if (!rail) onToggle(chosen)
        // Set here, not in the coroutine: the first frame already has the motion's layout. A second
        // toggle on the way cancels the first motion, which then leaves [moving] alone.
        choosing = true
        motion?.cancel()
        motion = scope.launch {
            anim.animateTo(if (chosen) 1f else 0f, Motion.Overview)
            choosing = false
        }
    }

    /** Expanded for find in page, whose field is there: collapsed again after. */
    private var lent = false

    fun openForFind(on: Boolean) {
        val turn = if (on) !chosen else lent && chosen
        lent = on && (lent || !chosen)
        if (turn) toggle()
    }

    /** The panel's width now. */
    fun width(): Dp = widthAt(open)

    /**
     * What shows of a row now, from its start: the icon's slot collapsed, the whole row expanded. Rows
     * are always laid out expanded: whatever they draw behind their content (the current tab's
     * highlight, a press, a lifted row) is cut to this, with its corners.
     */
    fun rowWidth(): Dp = width() - cutoutExtra - LandscapeTokens.EdgeInset - BarTokens.RowPadding

    /** Where the page starts now: the panel's edge, except while it is folded for the menu. */
    fun pageStart(): Dp = widthAt(anim.value)

    private fun widthAt(open: Float) = lerp(LandscapeTokens.CollapsedWidth, LandscapeTokens.ExpandedWidth, open) + cutoutExtra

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
    val pageInset: Dp get() = (if (folds) LandscapeTokens.ExpandedWidth else LandscapeTokens.CollapsedWidth) + cutoutExtra
}

/** Measured [extra] taller than its place, which it keeps: the rest hangs below. */
internal fun Modifier.tallerBy(extra: Dp): Modifier = layout { measurable, constraints ->
    val height = constraints.maxHeight + extra.roundToPx()
    val p = measurable.measure(constraints.copy(minHeight = height, maxHeight = height))
    layout(p.width, constraints.maxHeight) { p.place(0, 0) }
}
