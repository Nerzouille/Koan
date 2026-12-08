package dev.nerzouille.koan.ui.history

import dev.nerzouille.koan.data.VisitEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** History › Forget site: which entries belong to a site. */
class ForgetSiteTest {
    private fun visit(url: String) = VisitEntity(url, "Title", lastVisit = 1L, visitCount = 1)

    @Test fun `a site is the page's base domain`() {
        assertEquals("example.com", siteOf("https://www.example.com/a?b=c"))
        assertEquals("example.com", siteOf("https://mail.example.com/"))
        assertEquals("example.co.uk", siteOf("https://shop.example.co.uk/x"))
        assertNull(siteOf("about:blank"))
        assertNull(siteOf("not a url"))
    }

    @Test fun `only the site's own pages and subdomains are forgotten`() {
        val visits = listOf(
            visit("https://example.com/"),
            visit("https://docs.example.com/page"),
            visit("https://example.org/"),
            visit("https://notexample.com/"),
            visit("https://example.com.evil.test/"),
        )
        assertEquals(
            listOf("https://example.com/", "https://docs.example.com/page"),
            visitsOfSite(visits, "example.com").map { it.url },
        )
    }
}
