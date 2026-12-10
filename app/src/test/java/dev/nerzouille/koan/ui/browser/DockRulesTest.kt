package dev.nerzouille.koan.ui.browser

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DockRulesTest {
    private val dock = 250f
    private val status = 130f

    @Test fun `a page that would fit once the dock has gone keeps it`() {
        assertFalse(DockRules.followsPage(rangePx = 0f, dockPx = dock))
        assertFalse(DockRules.followsPage(rangePx = 200f, dockPx = dock))
        assertFalse(DockRules.followsPage(rangePx = 250f, dockPx = dock))
        assertTrue(DockRules.followsPage(rangePx = 251f, dockPx = dock))
        assertTrue(DockRules.followsPage(rangePx = 5000f, dockPx = dock))
    }

    @Test fun `with Hide on scroll the status bar counts too`() {
        assertFalse(DockRules.followsPage(rangePx = 300f, dockPx = dock, alsoPx = status))
        assertTrue(DockRules.followsPage(rangePx = 381f, dockPx = dock, alsoPx = status))
    }

    @Test fun `an unknown page goes by what it scrolls`() {
        assertTrue(DockRules.followsPage(rangePx = null, dockPx = dock))
    }

    @Test fun `the range is the page's height past what shows with the dock in place`() {
        // A 2400 px view whose bottom 250 px the dock covers shows 2150 px of the page.
        assertEquals(0f, DockRules.rangePx(contentPx = 1200f, viewPx = 2400f, toolbarPx = 250f)!!, 0f)
        assertEquals(350f, DockRules.rangePx(contentPx = 2500f, viewPx = 2400f, toolbarPx = 250f)!!, 0f)
        assertNull(DockRules.rangePx(contentPx = null, viewPx = 2400f, toolbarPx = 250f))
    }

    private fun dock(rangePx: Float?) = DockState(CoroutineScope(Dispatchers.Unconfined)).apply {
        heightPx = dock
        deadZonePx = 30f
        pageRangePx = { rangePx }
        pageScrolledTo(0f)
        onTouchDown()
    }

    @Test fun `the dock moves by what the page scrolled, never without it`() {
        val d = dock(rangePx = 5000f)
        d.pageScrolledTo(0f) // the finger drags, the page doesn't move: nothing
        assertEquals(0f, d.offset, 0f)
        d.pageScrolledTo(130f) // 30 dead zone, 100 moves the dock
        assertEquals(100f, d.offset, 0f)
        assertEquals(dock, d.settleTarget())
    }

    @Test fun `a short page never moves the dock`() {
        val d = dock(rangePx = 120f)
        d.pageScrolledTo(120f)
        assertEquals(0f, d.offset, 0f)
        assertNull(d.settleTarget())
    }

    @Test fun `no finger on the page, no move (a jump, a fling after it)`() {
        val d = DockState(CoroutineScope(Dispatchers.Unconfined)).apply {
            heightPx = dock
            pageRangePx = { 5000f }
        }
        d.pageScrolledTo(0f)
        d.pageScrolledTo(800f)
        assertEquals(0f, d.offset, 0f)
    }
}
