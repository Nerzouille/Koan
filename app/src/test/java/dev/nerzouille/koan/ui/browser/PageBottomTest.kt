package dev.nerzouille.koan.ui.browser

import org.junit.Assert.assertEquals
import org.junit.Test

class PageBottomTest {
    @Test
    fun `over the dock the page keeps clear of the navigation bar or the keyboard`() {
        assertEquals(48, pageBottomPx(docked = true, navPx = 48, keyboardPx = 0))
        assertEquals(600, pageBottomPx(docked = true, navPx = 48, keyboardPx = 600))
    }

    @Test
    fun `beside the sidebar it runs to the bottom edge, or to the keyboard`() {
        assertEquals(0, pageBottomPx(docked = false, navPx = 48, keyboardPx = 0))
        assertEquals(600, pageBottomPx(docked = false, navPx = 48, keyboardPx = 600))
    }

    /** Android 11, turning with the keyboard up: its target was under the screen (2026-12-24). */
    @Test
    fun `a keyboard below the screen's bottom counts for nothing`() {
        assertEquals(0, pageBottomPx(docked = false, navPx = 0, keyboardPx = -132))
        assertEquals(48, pageBottomPx(docked = true, navPx = 48, keyboardPx = -132))
    }
}
