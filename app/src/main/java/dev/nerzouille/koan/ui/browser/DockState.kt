package dev.nerzouille.koan.ui.browser

import androidx.compose.animation.core.animate
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import dev.nerzouille.koan.ui.theme.Motion
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sign

/**
 * The page view's dock hiding while the page scrolls (GeckoView dynamic toolbar). [offset] is how
 * far it has slid down: 0 = shown, [heightPx] = hidden. Once past a dead zone it follows the page
 * 1:1 while the finger scrolls it, then finishes the way it was going: it never comes back up
 * unless the page went up. Read [offset] only in layer/draw lambdas.
 */
@Stable
class DockState(private val scope: CoroutineScope) {
    var offset by mutableFloatStateOf(0f)
        private set

    /** The dock's visible height in the page view; the engine reserves this much for it. */
    var heightPx = 0f

    /**
     * A dock at rest waits for this much scroll before it starts to follow (PageTokens.DockDeadZone):
     * a shown dock for scroll down, a hidden one for scroll up (GitHub #9). A small scroll leaves it
     * where it is.
     */
    var deadZonePx = 0f

    /** Scroll the dead zone has swallowed since the finger went down, in the direction it holds. */
    private var held = 0f

    /** Which way the dock last moved: 1 = down (hiding), -1 = up (showing), 0 = not this touch. */
    private var lastMove = 0

    /** Overview open, address being edited…: the dock stays put. Readable in composition. */
    private var lockedState by mutableStateOf(false)
    var locked: Boolean
        get() = lockedState
        set(value) {
            lockedState = value
            if (value) show()
        }

    /**
     * A field in the page has the keyboard: the dock steps aside (behind the keyboard, not drawn)
     * until the keyboard goes, then comes back. Scrolling doesn't move it meanwhile.
     */
    var keyboard by mutableStateOf(false)
        private set

    /** Whether the page under the finger can scroll at all: a page that can't keeps its dock. */
    var pageCanScroll: () -> Boolean = { true }

    private var job: Job? = null

    /** A finger is on the page: only the finger moves the dock. */
    var touching = false
        private set

    /** Page content scrolled by [dy] px (> 0 = towards the end of the page). */
    fun scrollBy(dy: Float) {
        if (locked || keyboard || heightPx <= 0f) return
        // Nothing to scroll (a short page): the dock stays, but it never stays half hidden.
        if (!pageCanScroll() && offset == 0f) return
        job?.cancel()
        val before = offset
        offset = (offset + deadZone(dy)).coerceIn(0f, heightPx)
        if (offset != before) lastMove = if (offset > before) 1 else -1
    }

    /**
     * The part of [dy] that moves the dock. At rest, it first swallows [deadZonePx] of scroll in
     * the direction that would move it (down when shown, up when hidden); scroll back the other
     * way gives that back. Part way, everything moves it.
     */
    private fun deadZone(dy: Float): Float {
        val away = (offset <= 0f && dy > 0f) || (offset >= heightPx && dy < 0f)
        val towardRest = (offset <= 0f && dy < 0f) || (offset >= heightPx && dy > 0f)
        return when {
            away -> {
                val take = minOf(deadZonePx - held, abs(dy)).coerceAtLeast(0f)
                held += take
                dy - sign(dy) * take
            }
            towardRest -> {
                held = (held - abs(dy)).coerceAtLeast(0f)
                dy
            }
            else -> dy
        }
    }

    fun onTouchDown() {
        touching = true
        held = 0f
        lastMove = 0
    }

    /**
     * Finger up: a dock part way finishes the way it last moved, so it never pops back up after a
     * small scroll down. (It can only be part way after moving this touch, or mid-settle.)
     */
    fun settle() {
        touching = false
        settleTarget()?.let(::animateTo)
    }

    /** Where [settle] sends the dock: null = it stays (at rest, or the keyboard has it). */
    internal fun settleTarget(): Float? {
        if (keyboard || offset <= 0f || offset >= heightPx) return null
        val hide = if (lastMove != 0) lastMove > 0 else offset > heightPx / 2f
        return if (hide) heightPx else 0f
    }

    fun show() {
        if (!keyboard && offset > 0f) animateTo(0f)
    }

    /** The keyboard came up for a field in the page ([up]), or went: see [keyboard]. */
    fun keyboardFor(up: Boolean) {
        if (up == keyboard) return
        keyboard = up
        job?.cancel()
        if (up) offset = heightPx else animateTo(0f)
    }

    fun snapShown() {
        if (keyboard) return
        job?.cancel()
        offset = 0f
    }

    private fun animateTo(target: Float) {
        job?.cancel()
        job = scope.launch { animate(offset, target, animationSpec = Motion.DockSettle) { v, _ -> offset = v } }
    }

    /** Page scrolls arrive from GeckoView's nested scrolling; the dock moves, the page keeps all of it. */
    val nestedScroll = object : NestedScrollConnection {
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            if (source == NestedScrollSource.UserInput) scrollBy(-available.y)
            return Offset.Zero
        }
    }
}
