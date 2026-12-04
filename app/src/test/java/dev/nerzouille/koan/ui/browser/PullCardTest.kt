package dev.nerzouille.koan.ui.browser

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Arc: the page becomes a card as it's pulled, and the K is all uncovered at the trigger. */
class PullCardTest {
    @Test fun `no corners or shadow at rest, all of them a little way down`() {
        assertEquals(0f, cardIn(0f, 300f))
        assertTrue(cardIn(60f, 300f) in 0.01f..0.99f)
        assertEquals(1f, cardIn(300f, 300f))
        assertEquals(1f, cardIn(900f, 300f))
    }

    @Test fun `the K is fixed just above the trigger line, all uncovered there`() {
        val side = 40f
        val y = kCenterY(triggerPx = 100f, side = side, gap = 10f)
        assertEquals(90f, y + side / 2f, 1e-3f)
        assertEquals(50f, y - side / 2f, 1e-3f)
    }

    @Test fun `the page card scales down to 0_98 at the trigger, 1 at rest`() {
        assertEquals(1f, cardScale(0f, 300f))
        assertEquals(0.99f, cardScale(150f, 300f), 1e-4f)
        assertEquals(0.98f, cardScale(300f, 300f), 1e-4f)
        assertEquals(0.98f, cardScale(900f, 300f), 1e-4f)
    }

    @Test fun `covered again, the K is upright for the next pull`() {
        val spin = PullSpin(kotlin.random.Random(1))
        spin.flick()
        spin.step(123f, loading = true)
        assertTrue(spin.angle != 0f)
        spin.reset()
        assertEquals(0f, spin.angle)
        assertEquals(0f, spin.speed)
    }
}
