package dev.nerzouille.koan.ui.overview

import org.junit.Assert.assertEquals
import org.junit.Test

class StackMotionTest {
    private val slot = 300f

    @Test fun `at rest nothing moves`() {
        for (d in listOf(-1f, 0f, 0.5f, 1f, 3f)) {
            assertEquals(0f, StackMotion.lag(d, 0f, slot), 0f)
        }
    }

    @Test fun `only the cards behind lag, fully from one card back, capped`() {
        assertEquals(0f, StackMotion.lag(0f, 3000f, slot), 0f)
        assertEquals(0f, StackMotion.lag(-0.5f, 3000f, slot), 0f)
        val one = StackMotion.lag(1f, 3000f, slot)
        assertEquals(one, StackMotion.lag(4f, 3000f, slot), 0f)
        assertEquals(one / 2f, StackMotion.lag(0.5f, 3000f, slot), 1e-6f)
        assertEquals(StackMotion.MAX_LAG_SLOTS, StackMotion.lag(1f, 1e6f, slot), 0f)
        assertEquals(-StackMotion.MAX_LAG_SLOTS, StackMotion.lag(1f, -1e6f, slot), 0f)
    }

}
