package dev.nerzouille.koan.search

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Links and text from other apps never open Koan's files or engine pages (security audit 2026-12-18). */
class FromOtherAppTest {
    private val ddg = SearchEngine.DuckDuckGo

    @Test fun `web links and app links open as they are`() {
        assertEquals("https://example.com/a", fromOtherApp("https://example.com/a", OtherAppKind.Link, ddg))
        assertEquals("http://example.org", fromOtherApp(" http://example.org ", OtherAppKind.Link, ddg))
        val appLink = "intent://scan/#Intent;scheme=zxing;end"
        assertEquals(appLink, fromOtherApp(appLink, OtherAppKind.Link, ddg))
        assertEquals("mailto:someone@example.com", fromOtherApp("mailto:someone@example.com", OtherAppKind.Link, ddg))
    }

    @Test fun `a link to a file or an engine page opens nothing`() {
        for (link in listOf(
            "file:///data/user/0/dev.nerzouille.koan/databases/koan.db",
            "FILE:///sdcard/x.html",
            "javascript:alert(1)",
            "data:text/html,<h1>hi</h1>",
            "view-source:https://example.com",
            "about:config",
            "resource://gre/modules/x.js",
            "moz-extension://abc/page.html",
            "content://dev.nerzouille.koan.fileprovider/captures/x.png",
            "jar:file:///x.zip!/a",
            "blob:https://example.com/uuid",
        )) assertNull(link, fromOtherApp(link, OtherAppKind.Link, ddg))
    }

    @Test fun `shared or selected text naming such a page is searched instead`() {
        val searched = "https://duckduckgo.com/?q=file%3A%2F%2F%2Fsdcard%2Fx.html"
        assertEquals(searched, fromOtherApp("file:///sdcard/x.html", OtherAppKind.Selected, ddg))
        assertEquals("https://duckduckgo.com/?q=about%3Aconfig", fromOtherApp("about:config", OtherAppKind.Shared, ddg))
    }

    @Test fun `shared text still opens the web link inside it`() {
        assertEquals("https://example.com/x", fromOtherApp("look at https://example.com/x please", OtherAppKind.Shared, ddg))
        assertEquals("https://duckduckgo.com/?q=zen+browser", fromOtherApp("zen browser", OtherAppKind.Selected, ddg))
    }
}
