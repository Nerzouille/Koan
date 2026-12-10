package dev.nerzouille.koan.ui.browser

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PageFitRulesTest {
    private val dock = 282f
    private val status = 144f
    private val hysteresis = 120f

    @Test fun `the range is how far the page scrolls once the dock has gone`() {
        // example.com on a 2420 px view: 2601 px tall, 181 px to scroll with the dock gone.
        assertEquals(181f, PageFitRules.rangeGonePx(contentPx = 2601f, fullViewPx = 2420f)!!, 0f)
        assertEquals(0f, PageFitRules.rangeGonePx(contentPx = 1200f, fullViewPx = 2420f)!!, 0f)
        assertNull(PageFitRules.rangeGonePx(contentPx = null, fullViewPx = 2420f))
    }

    @Test fun `no further than what would hide is short`() {
        assertTrue(PageFitRules.nextShort(false, rangeGonePx = 181f, hidesPx = dock, hysteresisPx = hysteresis))
        assertTrue(PageFitRules.nextShort(false, rangeGonePx = 282f, hidesPx = dock, hysteresisPx = hysteresis))
        assertFalse(PageFitRules.nextShort(false, rangeGonePx = 283f, hidesPx = dock, hysteresisPx = hysteresis))
        assertFalse(PageFitRules.nextShort(false, rangeGonePx = 20000f, hidesPx = dock, hysteresisPx = hysteresis))
    }

    @Test fun `with Hide on scroll the status bar counts too`() {
        assertTrue(PageFitRules.nextShort(false, rangeGonePx = 400f, hidesPx = dock + status, hysteresisPx = hysteresis))
        assertFalse(PageFitRules.nextShort(false, rangeGonePx = 427f, hidesPx = dock + status, hysteresisPx = hysteresis))
    }

    @Test fun `once short, long again only clearly past the threshold`() {
        assertTrue(PageFitRules.nextShort(true, rangeGonePx = 300f, hidesPx = dock, hysteresisPx = hysteresis))
        assertTrue(PageFitRules.nextShort(true, rangeGonePx = 402f, hidesPx = dock, hysteresisPx = hysteresis))
        assertFalse(PageFitRules.nextShort(true, rangeGonePx = 403f, hidesPx = dock, hysteresisPx = hysteresis))
        // A height that wobbles around the threshold never flips.
        var short = PageFitRules.nextShort(false, 250f, dock, hysteresis)
        for (r in listOf(300f, 270f, 330f, 290f, 380f)) {
            short = PageFitRules.nextShort(short, r, dock, hysteresis)
            assertTrue(short)
        }
    }

    @Test fun `an unknown height changes nothing`() {
        assertTrue(PageFitRules.nextShort(true, rangeGonePx = null, hidesPx = dock, hysteresisPx = hysteresis))
        assertFalse(PageFitRules.nextShort(false, rangeGonePx = null, hidesPx = dock, hysteresisPx = hysteresis))
    }

    @Test fun `a new page starts long`() {
        val fit = PageFit()
        fit.forPage("a" to "https://example.com/")
        fit.judge(rangeGonePx = 100f, hidesPx = dock, hysteresisPx = hysteresis)
        assertTrue(fit.short)
        fit.forPage("a" to "https://example.com/")
        assertTrue(fit.short)
        fit.forPage("a" to "https://example.org/")
        assertFalse(fit.short)
    }

    private fun dock(short: Boolean) = DockState(CoroutineScope(Dispatchers.Unconfined)).apply {
        heightPx = dock
        deadZonePx = 30f
        pageShort = { short }
        pageScrolledTo(0f)
        onTouchDown()
    }

    @Test fun `the dock moves by what the page scrolled, never without it`() {
        val d = dock(short = false)
        d.pageScrolledTo(0f) // the finger drags, the page doesn't move: nothing
        assertEquals(0f, d.offset, 0f)
        d.pageScrolledTo(130f) // 30 dead zone, 100 moves the dock
        assertEquals(100f, d.offset, 0f)
        assertEquals(dock, d.settleTarget())
    }

    @Test fun `a short page never moves the dock`() {
        val d = dock(short = true)
        d.pageScrolledTo(300f)
        assertEquals(0f, d.offset, 0f)
        assertNull(d.settleTarget())
    }

    @Test fun `no finger on the page, no move (a jump, a fling after it)`() {
        val d = DockState(CoroutineScope(Dispatchers.Unconfined)).apply { heightPx = dock }
        d.pageScrolledTo(0f)
        d.pageScrolledTo(800f)
        assertEquals(0f, d.offset, 0f)
    }
}
