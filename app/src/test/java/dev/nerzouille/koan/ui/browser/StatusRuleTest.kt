package dev.nerzouille.koan.ui.browser

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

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

    @Test
    fun `a fling still going holds the change until the page stops`() {
        var now = 0L
        val dock = page().apply { clock = { now } }
        dock.onTouchDown()
        dock.scrollBy(150f) // the dock slides away under the finger
        dock.pageAt(2000f)
        now = 10
        dock.settle(slopPx = 8f) // finger up, the page still flinging
        assertFalse(dock.statusHidden)
        now = 60
        dock.pageAt(2100f)
        assertFalse(dock.statusHidden)
        now = 2000 // the page stopped long ago
        Thread.sleep(PageTokensStill * 3)
        assertTrue(dock.statusHidden)
    }

    @Test
    fun `near the top it changes at once, even moving`() {
        var now = 0L
        val dock = page().apply { clock = { now }; nearTopPx = 100f }
        dock.onTouchDown()
        dock.scrollBy(150f)
        dock.pageAt(50f)
        now = 5
        dock.settle(slopPx = 8f)
        assertTrue(dock.statusHidden)
        assertTrue(StatusRule.waitForStill(sinceMoveMs = 20, pageY = 500f, nearTopPx = 100f))
        assertFalse(StatusRule.waitForStill(sinceMoveMs = 20, pageY = 50f, nearTopPx = 100f))
        assertFalse(StatusRule.waitForStill(sinceMoveMs = 400, pageY = 500f, nearTopPx = 100f))
    }

    private val PageTokensStill = dev.nerzouille.koan.ui.theme.PageTokens.STATUS_STILL_MS
}
