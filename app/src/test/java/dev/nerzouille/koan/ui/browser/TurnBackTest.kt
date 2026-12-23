package dev.nerzouille.koan.ui.browser

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TurnBackTest {
    private val turn = TurnBack()

    private fun step(full: Boolean, landscape: Boolean, held: Boolean = false): Boolean {
        turn.update(full, landscape, held)
        return turn.waiting
    }

    @Test
    fun `opened from portrait, it waits for portrait`() {
        step(full = false, landscape = false)
        step(full = true, landscape = false)
        assertFalse(step(full = true, landscape = true))
        assertTrue(step(full = false, landscape = true))
        assertTrue(step(full = false, landscape = true))
        assertFalse(step(full = false, landscape = false))
        assertFalse("turned by hand later", step(full = false, landscape = true))
    }

    @Test
    fun `opened from landscape, a portrait video waits for landscape`() {
        step(full = false, landscape = true)
        step(full = true, landscape = true)
        step(full = true, landscape = false)
        assertTrue(step(full = false, landscape = false))
        assertFalse(step(full = false, landscape = true))
    }

    @Test
    fun `nothing to wait for when the screen never turned`() {
        step(full = false, landscape = true)
        step(full = true, landscape = true)
        assertFalse(step(full = false, landscape = true))
    }

    @Test
    fun `the phone is held that way, the screen stays`() {
        step(full = false, landscape = false)
        step(full = true, landscape = false)
        step(full = true, landscape = true, held = true)
        assertFalse(step(full = false, landscape = true))
    }

    @Test
    fun `it doesn't wait forever`() {
        step(full = true, landscape = false)
        assertTrue(step(full = false, landscape = true))
        turn.giveUp()
        assertFalse(step(full = false, landscape = true))
    }
}
