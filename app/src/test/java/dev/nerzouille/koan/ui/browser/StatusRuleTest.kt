package dev.nerzouille.koan.ui.browser

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import dev.nerzouille.koan.ui.theme.PageTokens
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.TestScope

/** Status bar "Hide on scroll" (StatusRule) and the pull's status bar strip (PullRules). */
class StatusRuleTest {
    private val bar = 80f

    @Test
    fun `hides only past twice the status bar's height`() {
        assertFalse(StatusRule.hidden(now = false, pageY = 2f * bar, statusPx = bar))
        assertTrue(StatusRule.hidden(now = false, pageY = 2f * bar + 1f, statusPx = bar))
    }

    @Test
    fun `comes back only at the very top`() {
        assertTrue(StatusRule.hidden(now = true, pageY = 40f, statusPx = bar))
        assertTrue(StatusRule.hidden(now = true, pageY = 1f, statusPx = bar))
        assertFalse(StatusRule.hidden(now = true, pageY = 0f, statusPx = bar))
    }

    @Test
    fun `between the top and the threshold nothing changes`() {
        assertFalse(StatusRule.hidden(now = false, pageY = 100f, statusPx = bar))
        assertTrue(StatusRule.hidden(now = true, pageY = 100f, statusPx = bar))
    }

    @Test
    fun `a touch in the status bar's strip is never a pull`() {
        assertTrue(PullRules.inStatusStrip(downY = 10f, stripBottom = 40f))
        assertFalse(PullRules.inStatusStrip(downY = 40f, stripBottom = 40f))
        // The page starts below the status bar: the strip ends inside the page's first pixels.
        assertTrue(PullRules.inStatusStrip(downY = 20f, stripBottom = 128f - 80f))
        assertFalse(PullRules.inStatusStrip(downY = 300f, stripBottom = 128f - 80f))
    }

    /** A dock on the page, "Hide on scroll" on with a 80 px status bar, following the dock (the default). */
    private fun page() = DockState(kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined)).apply {
        heightPx = 100f
        deadZonePx = 30f
        statusScroll(bar)
    }

    @Test
    fun `follows the dock, switching only once the finger is up`() {
        val dock = page()
        dock.onTouchDown()
        dock.scrollBy(150f) // the dock slides away under the finger
        assertFalse(dock.statusHidden)
        dock.settle(slopPx = 8f)
        assertTrue(dock.statusHidden)
    }

    @Test
    fun `a real scroll up brings it back with the dock, a small one doesn't`() {
        val dock = page()
        dock.onTouchDown()
        dock.scrollBy(150f)
        dock.settle(slopPx = 8f)
        dock.onTouchDown()
        dock.scrollBy(-20f) // inside the dock's dead zone: the dock stays away
        dock.settle(slopPx = 8f)
        assertTrue(dock.statusHidden)
        dock.onTouchDown()
        dock.scrollBy(-200f) // the dock is all the way back
        dock.settle(slopPx = 8f)
        assertFalse(dock.statusHidden)
    }

    @Test
    fun `off, nothing is hidden and nothing is held`() {
        val dock = page()
        dock.onTouchDown()
        dock.scrollBy(150f)
        dock.settle(slopPx = 8f)
        dock.statusScroll(0f)
        assertFalse(dock.statusHidden)
        assertTrue(dock.statusShift == 0f)
    }

    /** A dock with Hide on scroll on, on virtual time: the scheduler's clock and delays. */
    private fun TestScope.timed() = DockState(backgroundScope).apply {
        heightPx = 100f
        deadZonePx = 30f
        clock = { testScheduler.currentTime }
        nearTopPx = 100f
        statusScroll(bar)
    }

    /** The finger scrolls the page down past the dock (it slides away), from [from] to [to]. */
    private fun DockState.scrollDown(from: Float, to: Float) {
        onTouchDown()
        pageAt(from)
        scrollBy(150f)
        pageAt(to)
    }

    @Test
    fun `hides 150 ms after a fling stops mid-page`() = runTest {
        val dock = timed()
        dock.pageAt(1000f)
        dock.scrollDown(1000f, 1200f)
        dock.settle(slopPx = 8f) // finger up, the fling goes on
        for (y in listOf(1300f, 1380f, 1440f, 1480f)) {
            advanceTimeBy(16)
            dock.pageAt(y)
        }
        // A fling's tail: sub-pixel steps are not movement.
        advanceTimeBy(16)
        dock.pageAt(1480.4f)
        advanceTimeBy(PageTokens.STATUS_STILL_MS - 40)
        runCurrent()
        assertFalse(dock.statusHidden)
        advanceTimeBy(60)
        runCurrent()
        assertTrue(dock.statusHidden)
    }

    @Test
    fun `scrolling up fast never hides it`() = runTest {
        val dock = timed()
        dock.pageAt(1000f)
        dock.scrollDown(1000f, 1200f)
        dock.settle(slopPx = 8f) // a hide is pending while the page still moves
        advanceTimeBy(16)
        dock.pageAt(1250f)
        // Before it is due, a fast scroll back up: the dock comes back.
        advanceTimeBy(40)
        dock.onTouchDown()
        dock.scrollBy(-200f)
        dock.pageAt(900f)
        dock.settle(slopPx = 8f)
        for (y in listOf(700f, 560f, 480f)) {
            advanceTimeBy(16)
            dock.pageAt(y)
            assertFalse(dock.statusHidden)
        }
        advanceTimeBy(1000)
        runCurrent()
        assertFalse(dock.statusHidden)
    }

    @Test
    fun `a finger down holds the change until the next finger up`() = runTest {
        val dock = timed()
        dock.pageAt(1000f)
        dock.scrollDown(1000f, 1200f)
        dock.settle(slopPx = 8f)
        advanceTimeBy(16)
        dock.pageAt(1260f)
        advanceTimeBy(50)
        dock.onTouchDown() // a new gesture before it was due: held, not dropped
        advanceTimeBy(1000)
        runCurrent()
        assertFalse(dock.statusHidden) // never under a finger
        dock.settle(slopPx = 8f) // the wait is long over: at once
        assertTrue(dock.statusHidden)
    }

    /** One flick: fast steps every 11 ms from [y], [steps] of them, [px] each. Returns the last y. */
    private fun TestScope.fling(dock: DockState, y: Float, steps: Int, px: Float): Float {
        var at = y
        repeat(steps) {
            advanceTimeBy(11)
            at += px
            dock.pageAt(at)
        }
        return at
    }

    @Test
    fun `chained flicks hide it at most 400 ms after the first lift, then it stays hidden`() = runTest {
        val dock = timed()
        dock.pageAt(1000f)
        dock.scrollDown(1000f, 1200f)
        dock.settle(slopPx = 8f) // t = 0: the change is due
        var y = fling(dock, 1200f, 27, 90f) // ~300 ms of a fast fling
        advanceTimeBy(10)
        dock.onTouchDown() // the next flick lands 10 ms after a fast step
        y = fling(dock, y, 6, 80f)
        dock.settle(slopPx = 8f) // t ≈ 376: not 400 yet
        assertFalse(dock.statusHidden)
        fling(dock, y, 2, 120f) // t ≈ 398
        assertFalse(dock.statusHidden)
        advanceTimeBy(5)
        runCurrent() // t ≈ 403: past 400, mid-fling
        assertTrue(dock.statusHidden)
        // More flicks down: it stays hidden.
        repeat(3) {
            advanceTimeBy(10)
            dock.onTouchDown()
            y = fling(dock, y, 6, 80f)
            dock.settle(slopPx = 8f)
            y = fling(dock, y, 20, 90f)
            assertTrue(dock.statusHidden)
        }
    }

    @Test
    fun `a long fling with no finger hides it at 400 ms, still moving`() = runTest {
        val dock = timed()
        dock.pageAt(1000f)
        dock.scrollDown(1000f, 1200f)
        dock.settle(slopPx = 8f)
        val y = fling(dock, 1200f, 35, 90f) // ~385 ms
        assertFalse(dock.statusHidden)
        fling(dock, y, 2, 90f) // ~407 ms
        assertTrue(dock.statusHidden)
        assertEquals(0L, StatusRule.waitMs(sinceMoveMs = 11, sinceDueMs = 400, pageY = 5000f, nearTopPx = 100f))
        assertEquals(139L, StatusRule.waitMs(sinceMoveMs = 11, sinceDueMs = 0, pageY = 5000f, nearTopPx = 100f))
        assertEquals(50L, StatusRule.waitMs(sinceMoveMs = 11, sinceDueMs = 350, pageY = 5000f, nearTopPx = 100f))
    }

    @Test
    fun `near the top it changes at once`() = runTest {
        val dock = timed()
        dock.pageAt(20f)
        dock.scrollDown(20f, 60f)
        dock.settle(slopPx = 8f)
        assertTrue(dock.statusHidden)
        assertTrue(StatusRule.waitForStill(sinceMoveMs = 20, pageY = 500f, nearTopPx = 100f))
        assertFalse(StatusRule.waitForStill(sinceMoveMs = 20, pageY = 50f, nearTopPx = 100f))
        assertFalse(StatusRule.waitForStill(sinceMoveMs = 400, pageY = 500f, nearTopPx = 100f))
    }
}
