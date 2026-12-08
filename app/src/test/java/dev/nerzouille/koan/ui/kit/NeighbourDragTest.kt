package dev.nerzouille.koan.ui.kit

import dev.nerzouille.koan.ui.theme.PagerTokens
import org.junit.Assert.assertEquals
import org.junit.Test

/** The space pager's and the tab swipe's shared drag rule (E6), as both had it before. */
class NeighbourDragTest {
    private val band = PagerTokens.RUBBER_BAND

    @Test fun `a drag follows the finger up to the neighbours`() {
        assertEquals(2.4f, NeighbourDrag.follow(anchor = 2, last = 5, wanted = 2.4f), 1e-6f)
        assertEquals(1f, NeighbourDrag.follow(2, 5, 1f), 1e-6f)
        assertEquals(3f, NeighbourDrag.follow(2, 5, 3f), 1e-6f)
    }

    @Test fun `past a neighbour, or past either end, the rubber band`() {
        assertEquals(3f + 0.5f * band, NeighbourDrag.follow(2, 5, 3.5f), 1e-6f)
        assertEquals(0f - 0.4f * band, NeighbourDrag.follow(0, 5, -0.4f), 1e-6f)
        assertEquals(5f + 0.2f * band, NeighbourDrag.follow(5, 5, 5.2f), 1e-6f)
        // A single page: both ends at once.
        assertEquals(0f + 0.3f * band, NeighbourDrag.follow(0, 0, 0.3f), 1e-6f)
    }

    @Test fun `a release past the commit fraction goes on, else back`() {
        val c = PagerTokens.COMMIT_FRACTION
        assertEquals(3, NeighbourDrag.land(2, 5, 2f + c + 0.01f, velocity = 0f, fling = 100f))
        assertEquals(1, NeighbourDrag.land(2, 5, 2f - c - 0.01f, 0f, 100f))
        assertEquals(2, NeighbourDrag.land(2, 5, 2f + c - 0.01f, 0f, 100f))
    }

    @Test fun `a flick decides alone, in the drag's direction only`() {
        assertEquals(3, NeighbourDrag.land(2, 5, 2.01f, velocity = 500f, fling = 100f))
        assertEquals(1, NeighbourDrag.land(2, 5, 1.99f, -500f, 100f))
        // From rest, any direction.
        assertEquals(1, NeighbourDrag.land(2, 5, 2f, -500f, 100f))
        // Flicked back against the drag: stays.
        assertEquals(2, NeighbourDrag.land(2, 5, 2.3f, -500f, 100f))
    }

    @Test fun `never past the first or last page`() {
        assertEquals(0, NeighbourDrag.land(0, 5, -0.4f, -500f, 100f))
        assertEquals(5, NeighbourDrag.land(5, 5, 5.4f, 500f, 100f))
    }
}
