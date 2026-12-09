package dev.nerzouille.koan.ui.overview

import dev.nerzouille.koan.ui.theme.StackTokens
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StackBandTest {
    private val limit = StackTokens.RUBBER_LIMIT_SLOTS

    @Test fun `starts at the rubber band ratio of the finger`() {
        assertEquals(StackTokens.RUBBER_BAND * 0.001f, band(0.001f, limit), 1e-5f)
    }

    @Test fun `never passes its limit and keeps growing`() {
        var prev = 0f
        for (i in 1..200) {
            val shown = band(i * 0.05f, limit)
            assertTrue(shown < limit)
            assertTrue(shown > prev)
            prev = shown
        }
    }

    @Test fun `unband undoes band`() {
        for (raw in listOf(0.01f, 0.1f, 0.5f, 2f)) assertEquals(raw, unband(band(raw, limit), limit), 1e-3f)
    }

    @Test fun `inside the range a move is 1 to 1`() {
        assertEquals(3.4f, bandedMove(3f, 0.4f, 10f, limit), 1e-6f)
    }

    @Test fun `a drag past an end in small steps equals one big step`() {
        var pos = 9.8f
        repeat(100) { pos = bandedMove(pos, 0.01f, 10f, limit) }
        assertEquals(bandedMove(9.8f, 1f, 10f, limit), pos, 1e-3f)
        assertEquals(10f + band(0.8f, limit), pos, 1e-3f)
    }

    @Test fun `coming back from past an end is free once inside`() {
        val out = bandedMove(0f, -0.5f, 10f, limit)
        assertTrue(out < 0f && out > -limit)
        assertEquals(0.2f, bandedMove(out, 0.7f, 10f, limit), 1e-3f)
    }
}
