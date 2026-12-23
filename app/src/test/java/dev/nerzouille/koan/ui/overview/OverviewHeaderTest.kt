package dev.nerzouille.koan.ui.overview

import org.junit.Assert.assertEquals
import org.junit.Test

/** Which titles roll in the overview's header, and where they are. */
class OverviewHeaderTest {
    @Test
    fun `at rest one title, in place`() {
        assertEquals(listOf(1), titlesAt(1f, 1, 1))
        assertEquals(0f, titleOffset(1, 1f, 1, 1), 0f)
    }

    @Test
    fun `a swipe rolls the next title in from below, the previous one from above`() {
        assertEquals(listOf(1, 2), titlesAt(1.25f, 1, 1))
        assertEquals(-0.25f, titleOffset(1, 1.25f, 1, 1), 0f)
        assertEquals(0.75f, titleOffset(2, 1.25f, 1, 1), 0f)
        assertEquals(listOf(0, 1), titlesAt(0.75f, 1, 0))
        assertEquals(-0.75f, titleOffset(0, 0.75f, 1, 0), 0f)
    }

    @Test
    fun `a space far away is one roll too`() {
        assertEquals(listOf(0, 3), titlesAt(1.5f, 0, 3))
        assertEquals(-0.5f, titleOffset(0, 1.5f, 0, 3), 0f)
        assertEquals(0.5f, titleOffset(3, 1.5f, 0, 3), 0f)
        assertEquals(-0.5f, titleOffset(0, 1.5f, 3, 0), 0f)
    }
}
