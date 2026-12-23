package dev.nerzouille.koan.favicon

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OpaqueBoundsTest {
    private val clear = 0x00FFFFFF
    private val haze = 0x10000000 // alpha 16: still transparent
    private val ink = 0xFF202020.toInt()

    private fun image(w: Int, h: Int, vararg dots: Pair<Int, Int>) =
        IntArray(w * h) { clear }.also { px -> dots.forEach { (x, y) -> px[y * w + x] = ink } }

    @Test
    fun anEmptyImageHasNoBounds() {
        assertNull(opaqueBounds(IntArray(16) { haze }, 4, 4))
        assertNull(opaqueBounds(IntArray(0), 0, 0))
    }

    @Test
    fun boundsAreInclusiveAroundTheVisiblePixels() {
        val b = opaqueBounds(image(8, 6, 2 to 1, 5 to 4, 3 to 2), 8, 6)
        assertEquals(OpaqueBounds(2, 1, 5, 4), b)
        assertEquals(4, b!!.width)
        assertEquals(4, b.height)
    }

    @Test
    fun oneVisiblePixelIsOnePixelWide() {
        val b = opaqueBounds(image(3, 3, 1 to 1), 3, 3)!!
        assertEquals(1, b.width)
        assertEquals(1, b.height)
    }
}
