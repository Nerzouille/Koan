package dev.nerzouille.koan.ui.browser

import androidx.compose.animation.core.animate
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.nerzouille.koan.ui.theme.Motion
import dev.nerzouille.koan.ui.theme.PageTokens
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sign

/**
 * The page view's dock hiding while the page scrolls (GeckoView dynamic toolbar). [offset] is how
 * far it has slid down: 0 = shown, [heightPx] = hidden. Once past a dead zone it follows what the
 * page actually scrolls while a finger is on it ([pageScrolledTo]), then finishes the way it was
 * going: it never comes back up unless the page went up. Read [offset] only in layer/draw lambdas.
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

    /** The page is short (PageFit): its dock never moves. */
    var pageShort: () -> Boolean = { false }

    /** The page's last scroll position (px); NaN before the first. */
    private var lastPageY = Float.NaN

    private var job: Job? = null

    /**
     * Status bar "Hide on scroll": hidden while the dock is away after a scroll down, back as soon
     * as the dock comes back (a real scroll up, past its dead zone; the top of the page). With
     * [StatusLab.followDock] off (Debug): past twice the status bar's height ([statusPx]), back only
     * at the very top. It only changes with no finger on the page: the page view's top moves by the
     * status bar's height, and under a finger the engine would take that for a drag. Readable in
     * composition.
     */
    var statusHidden by mutableStateOf(false)
        private set

    /** The status bar's height while "Hide on scroll" applies; 0 = it doesn't (other mode, fullscreen). */
    private var statusPx = 0f

    /** How much taller the page view is right now because Hide on scroll has the status bar away (px). */
    val hiddenStatusPx: Float get() = if (statusHidden) statusPx else 0f

    /** The status bar's height when Hide on scroll applies (it hides with the dock), else 0 (px). */
    val statusHidesPx: Float get() = statusPx

    /**
     * As [statusHidden] changes, the page view's top moves by the status bar's height at once, but
     * the engine draws at the new size a few frames later: until then ([statusSettled]) the page is
     * held where it was, by this much (px), then glides to its new place with the dock's motion.
     * Read only in layer and draw lambdas.
     */
    var statusShift by mutableFloatStateOf(0f)
        private set
    private var statusGlide: Job? = null

    private var pageY = 0f

    /** When the page last moved (ms, [clock]): a fling still going holds the status bar's change. */
    private var pageMovedAt = Long.MIN_VALUE / 2

    /** The pending status bar decision's timer (see [statusSoon]). */
    private var statusWait: Job? = null

    /** When the change now pending first became due (ms, [clock]); null = none pending. */
    private var statusDueSince: Long? = null

    /** How many times the status bar was shown or hidden (tests: no hide-then-show flicker). */
    internal var statusChanges = 0
        private set

    /**
     * Near the top of the page (px, PageTokens.DockNearTop): the dock always shows once the finger
     * is off, and the status bar changes even mid-fling.
     */
    var nearTopPx = 0f

    /** Milliseconds, monotonic; tests set their own. */
    internal var clock: () -> Long = { android.os.SystemClock.uptimeMillis() }

    /** Where the dock is going: slid away (or sliding away), not coming back. For [StatusLab.followDock]. */
    private var dockAway = false

    private fun dockGoing(away: Boolean) {
        if (away == dockAway) return
        dockAway = away
        if (!touching) statusSoon()
    }

    /** "Hide on scroll" applies with this status bar height, or not at all (0): back to shown. */
    fun statusScroll(px: Float) {
        if (px == statusPx) return
        statusPx = px
        if (px <= 0f) {
            statusHidden = false
            statusGlide?.cancel()
            statusShift = 0f
        } else if (!touching) {
            statusSoon()
        }
    }

    /** The page is scrolled to [y] px (the engine's scroll position). */
    fun pageAt(y: Float) {
        // Less than a pixel is the tail of a fling settling, not movement.
        if (abs(y - pageY) >= StatusRule.MOVE_MIN_PX) pageMovedAt = clock()
        pageY = y
        if (touching) return
        // Near the top the dock always shows (a fling, a jump), before the status bar decides.
        if (y < nearTopPx) show()
        statusSoon()
    }

    /**
     * The status bar may need to change (no finger down). From the state now ([wantsStatusHidden]):
     * nothing to change, nothing pending. Else the change waits for the page to be still for
     * [PageTokens.STATUS_STILL_MS] (a fling still going would make the page view glide while the
     * engine scrolls on its own clock: a speed bump), but never longer than
     * [PageTokens.STATUS_MAX_WAIT_MS] after it first became due, so chained flicks still get it.
     * Near the top of the page, at once. The timer is restarted by every scroll step and decides
     * afresh when it fires. A finger down holds it ([onTouchDown]): the wait goes on, and if it is
     * over by then, the change happens at the next finger up.
     */
    private fun statusSoon() {
        statusWait?.cancel()
        if (statusPx <= 0f || wantsStatusHidden() == statusHidden) {
            statusDueSince = null
            return
        }
        val now = clock()
        val dueSince = statusDueSince ?: now.also { statusDueSince = it }
        val wait = StatusRule.waitMs(now - pageMovedAt, now - dueSince, pageY, nearTopPx)
        if (wait <= 0L) {
            applyStatus()
        } else {
            statusWait = scope.launch {
                delay(wait)
                if (!touching) statusSoon()
            }
        }
    }

    /** What the status bar should be now: hidden while the dock is away (or the Debug rule). */
    private fun wantsStatusHidden(): Boolean =
        if (StatusLab.followDock) StatusRule.followsDock(dockAway) else StatusRule.hidden(statusHidden, pageY, statusPx)

    /** Shows or hides the status bar as [wantsStatusHidden] says, now. */
    private fun applyStatus() {
        statusDueSince = null
        val hide = wantsStatusHidden()
        if (hide == statusHidden) return
        statusHidden = hide
        statusChanges++
        // Changed again mid-glide: held from where it is now.
        statusGlide?.cancel()
        statusShift += if (hide) statusPx else -statusPx
    }

    /** The engine drew the page at its new size: it glides to its new place (no jump). */
    fun statusSettled() {
        if (statusShift == 0f || statusGlide?.isActive == true) return
        statusGlide = scope.launch { animate(statusShift, 0f, animationSpec = Motion.DockSettle) { v, _ -> statusShift = v } }
    }

    /** A finger is on the page: only the finger moves the dock. */
    var touching = false
        private set

    /** Page content scrolled by [dy] px (> 0 = towards the end of the page). */
    fun scrollBy(dy: Float) {
        if (locked || keyboard || heightPx <= 0f) return
        job?.cancel()
        val before = offset
        offset = (offset + deadZone(dy)).coerceIn(0f, heightPx)
        if (offset >= heightPx) dockGoing(true) else if (offset <= 0f) dockGoing(false)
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
        // A new gesture holds a pending change: its wait goes on, the next finger up decides.
        statusWait?.cancel()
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
        // Near the top the dock comes back; deciding that first keeps the status bar from hiding
        // and coming back a moment later.
        if (pageY < nearTopPx) show() else settleTarget()?.let(::animateTo)
        statusSoon()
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
        dockGoing(false)
    }

    private fun animateTo(target: Float) {
        // Not by its height: beside the sidebar the dock has none.
        dockGoing(target > 0f)
        job?.cancel()
        job = scope.launch { animate(offset, target, animationSpec = Motion.DockSettle) { v, _ -> offset = v } }
    }

    /**
     * The page's scroll position is now [y] px. While a finger scrolls the page, what the page
     * actually moved moves the dock, never the finger's drag: a page that can't scroll keeps it
     * still. Never on a short page ([pageShort], PageFit): it keeps its dock.
     */
    fun pageScrolledTo(y: Float) {
        val dy = if (lastPageY.isNaN()) 0f else y - lastPageY
        lastPageY = y
        if (dy == 0f || !touching) return
        if (pageShort()) return
        scrollBy(dy)
    }
}

/**
 * When "Hide on scroll" hides the status bar: with the dock ([followsDock]), or (Debug) past twice
 * its height and back only at the very top ([hidden]).
 */
internal object StatusRule {
    /**
     * [StatusLab.followDock]: hidden while the dock is away after a scroll down, back with it. The
     * keyboard taking the dock's place changes nothing.
     */
    fun followsDock(dockAway: Boolean): Boolean = dockAway

    /**
     * The page moved less than [PageTokens.STATUS_STILL_MS] ago ([sinceMoveMs]) and isn't near the
     * top ([pageY] at or past [nearTopPx]): the status bar waits for it to stop.
     */
    /** A scroll event moving the page less than this (px) doesn't count as movement. */
    const val MOVE_MIN_PX = 1f

    fun waitForStill(sinceMoveMs: Long, pageY: Float, nearTopPx: Float): Boolean =
        sinceMoveMs < PageTokens.STATUS_STILL_MS && pageY >= nearTopPx

    /**
     * How long a due change still waits (ms, ≤ 0 = now): until the page has been still for
     * [PageTokens.STATUS_STILL_MS] ([sinceMoveMs]), at most [PageTokens.STATUS_MAX_WAIT_MS] after it
     * became due ([sinceDueMs]); near the top, none.
     */
    fun waitMs(sinceMoveMs: Long, sinceDueMs: Long, pageY: Float, nearTopPx: Float): Long =
        if (!waitForStill(sinceMoveMs, pageY, nearTopPx)) {
            0L
        } else {
            minOf(PageTokens.STATUS_STILL_MS - sinceMoveMs, PageTokens.STATUS_MAX_WAIT_MS - sinceDueMs)
        }

    fun hidden(now: Boolean, pageY: Float, statusPx: Float): Boolean = when {
        pageY > 2f * statusPx -> true
        pageY < 1f -> false
        else -> now
    }
}
