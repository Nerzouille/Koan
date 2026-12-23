package dev.nerzouille.koan.ui.sheet

import androidx.compose.animation.core.exponentialDecay
import kotlinx.coroutines.test.TestScope
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Where a sheet lands on release. Settle animations are launched on a test scope that never runs
 * them, so [SheetState.height] only moves with the drags.
 */
class SheetStateTest {
    private val fling = 1000f

    private fun sheet(content: Int, compactCap: Float = 500f, fullCap: Float = 1500f) =
        SheetState(TestScope(), exponentialDecay()).apply {
            compactCapPx = compactCap
            fullCapPx = fullCap
            minStepPx = 48f
            refit(intArrayOf(content), 0)
        }

    private fun SheetState.drag(dy: Float, velocity: Float = 0f): Boolean {
        grab()
        dragBy(dy)
        return release(velocity, fling)
    }

    @Test
    fun `a drag past a quarter of the gap opens to compact`() {
        val s = sheet(800)
        assertTrue(s.drag(-200f))
        assertEquals(Detent.Compact, s.detent)
    }

    @Test
    fun `a short drag falls back closed`() {
        val s = sheet(800)
        assertFalse(s.drag(-100f))
        assertEquals(Detent.Closed, s.detent)
    }

    @Test
    fun `leaving a detent commits early, coming back commits late`() {
        val s = sheet(2000)
        s.drag(-500f)
        assertEquals(Detent.Compact, s.detent)
        // Down 100 of 500: 80% of the way, still above the 75% needed to stay.
        assertFalse(s.drag(100f))
        assertEquals(Detent.Compact, s.detent)
        // Down 250 from the compact height: 50%, closes.
        val t = sheet(2000)
        t.drag(-500f)
        assertTrue(t.drag(250f))
        assertEquals(Detent.Closed, t.detent)
    }

    @Test
    fun `a fling up goes to full only when full is a real step`() {
        val tall = sheet(2000)
        tall.drag(-500f)
        assertTrue(tall.drag(-10f, velocity = -2000f))
        assertEquals(Detent.Full, tall.detent)

        val short = sheet(520)
        short.drag(-500f)
        assertFalse(short.drag(-10f, velocity = -2000f))
        assertEquals(Detent.Compact, short.detent)
    }

    @Test
    fun `in full the list scrolls after the sheet and scrolls back before it shrinks`() {
        val s = sheet(2000)
        s.grab()
        s.dragBy(-1700f)
        assertEquals(1500f, s.height, 0.01f)
        assertEquals(200f, s.scroll, 0.01f)
        s.dragBy(300f)
        assertEquals(0f, s.scroll, 0.01f)
        assertEquals(1400f, s.height, 0.01f)
    }

    @Test
    fun `a fling down from compact closes`() {
        val s = sheet(800)
        s.drag(-500f)
        assertTrue(s.drag(5f, velocity = 2000f))
        assertEquals(Detent.Closed, s.detent)
    }

    @Test
    fun `the drawer keeps the tallest space's height on every space (#11, A)`() {
        val s = SheetState(TestScope(), exponentialDecay()).apply {
            compactCapPx = 500f
            fullCapPx = 1500f
            minStepPx = 48f
            pageHeight = PageHeight.Tallest
            refit(intArrayOf(200, 400), 0)
        }
        s.drag(-400f)
        assertEquals(Detent.Compact, s.detent)
        assertEquals(400f, s.height)
        // The small space on screen: the sheet doesn't move (no animation launched).
        s.refit(intArrayOf(200, 400), 1)
        s.refit(intArrayOf(200, 400), 0)
        assertEquals(400f, s.height)
    }

    @Test
    fun `a space taller than the cap scrolls inside the capped drawer (#11)`() {
        val s = SheetState(TestScope(), exponentialDecay()).apply {
            compactCapPx = 500f
            fullCapPx = 900f
            minStepPx = 48f
            pageHeight = PageHeight.Tallest
            refit(intArrayOf(200, 1400), 1)
        }
        s.drag(-2000f)
        assertEquals(900f, s.height)
    }

    @Test
    fun `a two-size sheet hides its extra rows until it is pulled up`() {
        // Content 900 laid out at full size, 300 of it shown only at full: compact 600, full 900.
        val s = sheet(900, compactCap = 1000f).apply { expandPx = 300f }
        s.refit(intArrayOf(901), 0)
        s.refit(intArrayOf(900), 0)
        s.drag(-600f)
        assertEquals(Detent.Compact, s.detent)
        assertEquals(300f, s.hiddenPx)
        s.drag(-150f)
        assertEquals(150f, s.hiddenPx)
        s.grab()
        s.dragBy(-150f)
        assertEquals(0f, s.hiddenPx)
    }

    @Test
    fun `following the keyboard moves the height with it, frame by frame, no lag`() {
        val s = sheet(900, compactCap = 1000f).apply { expandPx = 300f }
        s.refit(intArrayOf(901), 0)
        s.refit(intArrayOf(900), 0)
        s.drag(-900f)
        assertEquals(Detent.Full, s.detent)
        var keyboard = 0f
        s.follow(Detent.Compact) { keyboard }
        assertEquals(Detent.Compact, s.detent)
        assertEquals(900f, s.height)
        // Read straight from the keyboard's progress: nothing has to run in between.
        keyboard = 0.5f
        assertEquals(750f, s.height)
        keyboard = 1f
        assertEquals(600f, s.height)
        // A finger on the sheet stops following where it is.
        keyboard = 0.5f
        s.follow(Detent.Compact) { keyboard }
        val held = s.height
        s.grab()
        keyboard = 1f
        assertEquals(held, s.height)
    }
}
