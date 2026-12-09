package dev.nerzouille.koan.ui.overview

import dev.nerzouille.koan.ui.theme.StackTokens
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.sqrt

/**
 * The stack's release spring, on its exact solution: a critically damped spring from −D (relative
 * to the target) at speed v is x(t) = (A + B·t)·e^(−ωt), A = −D, B = v + ω·A.
 */
class SettleSpringTest {
    private val snapOmega = sqrt(dev.nerzouille.koan.ui.theme.Motion.StackSettle.stiffness)

    private fun path(distance: Float, velocity: Float, fling: Boolean): (Float) -> Float {
        val (omega, v) = settleSpring(distance, velocity, fling)
        val a = -distance
        val b = v + omega * a
        return { t -> (a + b * t) * exp(-omega * t) }
    }

    @Test fun `never passes the target`() {
        for (d in listOf(-12f, -3f, -1f, -0.3f, 0.2f, 1f, 4f, 15f)) {
            for (v in listOf(-40f, -8f, -1f, 0f, 1f, 8f, 40f)) {
                for (fling in listOf(false, true)) {
                    val x = path(d, v, fling)
                    var t = 0f
                    while (t < 3f) {
                        // Relative to the target: starts on the −D side and never reaches the other.
                        assertTrue("d=$d v=$v fling=$fling t=$t", x(t) * -d >= -1e-4f)
                        t += 0.005f
                    }
                }
            }
        }
    }

    @Test fun `a fling leaves at the finger's speed, lands in time, pushes only to reach a card`() {
        var speed = 1f
        while (speed <= 30f) {
            val d = flingTarget(0f, speed, last = 200)
            val (omega, v) = settleSpring(d, speed, fling = true)
            assertEquals("v=$speed", speed, v, 1e-4f)
            assertTrue("v=$speed", omega >= StackTokens.FLING_MIN_OMEGA)
            // Acceleration at t = 0 of the solution: ω²·D − 2ω·v. It speeds up only when the card
            // it lands on is further than the speed carries (2v / ω), never otherwise.
            val push = omega * omega * d - 2f * omega * v
            if (d <= 2f * speed / omega + 1e-4f) assertTrue("v=$speed d=$d", push <= 1e-3f)
            speed += 0.25f
        }
    }

    @Test fun `a slow release uses the stack's spring, a fling stays within its bounds`() {
        assertEquals(snapOmega, settleSpring(0.4f, 0.5f, fling = false).first, 1e-5f)
        assertEquals(StackTokens.FLING_MIN_OMEGA, settleSpring(20f, 0.5f, fling = true).first, 1e-5f)
        assertEquals(snapOmega, settleSpring(1f, 100f, fling = true).first, 1e-5f)
        assertTrue(abs(settleSpring(1f, 100f, fling = true).second) <= snapOmega + 1e-4f)
    }
}
