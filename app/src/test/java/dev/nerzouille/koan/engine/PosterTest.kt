package dev.nerzouille.koan.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** The media notification's poster: Koan's own request, never for a private tab (audit 2026-12-18). */
class PosterTest {
    @Test fun `a normal tab's web poster is fetched`() =
        assertEquals("https://example.com/p.jpg", posterToFetch("https://example.com/p.jpg", private = false))

    @Test fun `a private tab's poster never is`() = assertNull(posterToFetch("https://example.com/p.jpg", private = true))

    @Test fun `only web addresses`() {
        assertNull(posterToFetch("", private = false))
        assertNull(posterToFetch("file:///sdcard/p.jpg", private = false))
        assertNull(posterToFetch("data:image/png;base64,AAAA", private = false))
    }
}
