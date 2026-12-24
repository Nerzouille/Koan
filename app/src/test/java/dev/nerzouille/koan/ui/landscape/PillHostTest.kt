package dev.nerzouille.koan.ui.landscape

import org.junit.Assert.assertEquals
import org.junit.Test

class PillHostTest {
    private val url = "https://example.com/page"

    @Test fun `the page's address, in its own space`() =
        assertEquals("example.com", pillHost(url, startPage = false, noTabs = false))

    @Test fun `a space with no tab open doesn't show another space's address`() =
        assertEquals("", pillHost(url, startPage = false, noTabs = true))

    @Test fun `the start page has none`() = assertEquals("", pillHost(url, startPage = true, noTabs = false))
}
