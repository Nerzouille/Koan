package dev.nerzouille.koan.thumbs

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.File

/** Pins [safeChild] to the guard ThumbnailStore and BakedBlur had inline. */
class SafeChildTest {
    private val folder = File("/cache/thumbs")

    @Test
    fun refusesKeysThatLeaveOrHide() {
        assertNull(safeChild(folder, "../x"))
        assertNull(safeChild(folder, ".x"))
        assertNull(safeChild(folder, "a/b"))
        assertNull(safeChild(folder, ".."))
    }

    @Test
    fun keepsPlainKeys() {
        assertEquals(File(folder, "abc123"), safeChild(folder, "abc123"))
        assertEquals(File(folder, "a.b"), safeChild(folder, "a.b"))
        assertEquals(File(folder, "x.."), safeChild(folder, "x.."))
    }
}
