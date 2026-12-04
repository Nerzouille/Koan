package dev.nerzouille.koan.ui.browser

import dev.nerzouille.koan.ui.theme.PullTokens
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** The K always comes to rest upright: after a reload, and when a new pull takes it mid-turn. */
class PullUprightTest {
    private fun PullSpin.run(ms: Float, loading: Boolean, frame: Float = 8f) {
        var t = 0f
        while (t < ms) {
            step(frame, loading)
            t += frame
        }
    }

    /** Steps until it stops; the angle only ever goes forward when [forward]. */
    private fun PullSpin.settle(forward: Boolean) {
        var turned = 0f
        var last = angle
        var frames = 0
        while (moving) {
            step(8f, loading = false)
            val d = ((angle - last) % 360f + 360f) % 360f
            if (forward) assertTrue("went back: $last → $angle", d < 180f || angle == 0f)
            turned += d
            last = angle
            assertTrue("never stops", ++frames < 1000)
        }
    }

    @Test fun `every curve ends exactly on its turn and never goes past it`() {
        listOf(0f to 0f, 10f to 50f, 200f to 130f, 350f to 400f, 90f to 1800f, 5f to 121f).forEach { (a, v) ->
            val plan = PullSpin.plan(a, v)
            var last = 0f
            for (i in 0..100) {
                val at = plan.at(i / 100f)
                if (plan.turn >= 0f) assertTrue("$a,$v back at $i", at >= last - 1e-3f) else assertTrue(at <= last + 1e-3f)
                last = at
            }
            assertEquals(plan.turn, plan.at(1f), 1e-3f)
            assertEquals(0f, (a + plan.turn) % 360f, 1e-3f)
            assertTrue(plan.ms <= PullTokens.K_UPRIGHT_MAX_MS)
        }
    }

    @Test fun `turning fast, it goes on forward from the speed it had, no jolt`() {
        val plan = PullSpin.plan(37f, 600f)
        assertTrue(plan.turn > 0f)
        val startSpeed = plan.at(0.001f) / (plan.ms * 0.001f) * 1000f
        assertEquals(600f, startSpeed, 20f)
    }

    @Test fun `ten quick pulls in a row, each one ends upright`() {
        val random = Random(42)
        val spin = PullSpin(Random(3))
        repeat(10) { i ->
            // A new pull takes it wherever it is: upright first, quickly.
            spin.upright(quick = true)
            spin.run(random.nextFloat() * 150f, loading = false)
            // Let go: the flick, a short load, then upright while the page goes back up.
            spin.flick()
            spin.run(100f + random.nextFloat() * 500f, loading = true)
            spin.upright()
            if (i % 3 == 0) {
                spin.settle(forward = true)
                assertEquals("pull $i", 0f, spin.angle)
                assertTrue(spin.atRest)
            }
        }
        spin.settle(forward = true)
        assertEquals(0f, spin.angle)
        assertFalse(spin.moving)
    }

    @Test fun `a new pull gets it upright quickly, whatever its speed, forward, never past the turn`() {
        listOf(0f to 0f, 30f to 90f, 200f to 550f, 359f to 1800f, 10f to 420f).forEach { (a, v) ->
            val plan = PullSpin.planQuick(a, v)
            assertTrue(plan.ms <= PullTokens.K_UPRIGHT_MS)
            assertEquals(0f, (a + plan.turn) % 360f, 1e-3f)
            var last = 0f
            for (i in 0..100) {
                val at = plan.at(i / 100f)
                if (plan.turn >= 0f) assertTrue("$a,$v back at $i", at >= last - 1e-3f)
                last = at
            }
        }
        // Grabbed while it still spins fast after a reload: upright again in time.
        val spin = PullSpin(Random(5))
        spin.flick()
        spin.run(500f, loading = true)
        spin.upright()
        spin.run(300f, loading = false)
        assertTrue(spin.moving)
        spin.upright(quick = true)
        spin.run(PullTokens.K_UPRIGHT_MS + 16f, loading = false)
        assertEquals(0f, spin.angle)
        assertFalse(spin.moving)
    }

    @Test fun `still, a new pull leaves it as it is`() {
        val spin = PullSpin(Random(1))
        spin.upright()
        assertFalse(spin.moving)
        assertEquals(0f, spin.angle)
    }
}
