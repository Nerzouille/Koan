package dev.nerzouille.koan.widget

import dev.nerzouille.koan.engine.Incoming
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WidgetRouteTest {
    @Test
    fun widgetActions() {
        assertEquals(WidgetRoute.Action.Search, WidgetRoute.actionFor(WidgetRoute.ACTION_SEARCH))
        assertEquals(WidgetRoute.Action.Voice, WidgetRoute.actionFor(WidgetRoute.ACTION_VOICE))
        assertEquals(WidgetRoute.Action.Scan, WidgetRoute.actionFor(WidgetRoute.ACTION_SCAN))
        assertNull(WidgetRoute.actionFor(null))
        assertNull(WidgetRoute.actionFor("android.intent.action.MAIN"))
        assertNull(WidgetRoute.actionFor(WidgetRoute.ACTION_QUERY))
    }

    @Test
    fun nothingHeardOpensNothing() {
        assertNull(WidgetRoute.voiceResult(null))
        assertNull(WidgetRoute.voiceResult(emptyList()))
        assertNull(WidgetRoute.voiceResult(listOf("", "  ")))
    }

    @Test
    fun spokenWordsAreSearched() {
        assertEquals(Incoming.Kind.Search, WidgetRoute.voiceResult(listOf("weather tomorrow", "whether tomorrow"))?.kind)
        assertEquals("weather tomorrow", WidgetRoute.voiceResult(listOf("weather tomorrow"))?.text)
        assertEquals("first", WidgetRoute.voiceResult(listOf(" ", "first", "second"))?.text)
    }

    @Test
    fun aSpokenSiteOpens() {
        val heard = WidgetRoute.voiceResult(listOf("example.com"))
        assertEquals(Incoming.Kind.Url, heard?.kind)
        assertEquals("https://example.com", heard?.text)
    }

    @Test
    fun webLinksOpenAtOnce() {
        assertEquals(WidgetRoute.Scan.OpenUrl("https://example.com/a?b=c"), WidgetRoute.scanResult("https://example.com/a?b=c"))
        assertEquals(WidgetRoute.Scan.OpenUrl("http://example.org"), WidgetRoute.scanResult("  http://example.org\n"))
        assertEquals(WidgetRoute.Scan.OpenUrl("HTTPS://EXAMPLE.COM"), WidgetRoute.scanResult("HTTPS://EXAMPLE.COM"))
    }

    @Test
    fun everythingElseIsAskedFirst() {
        listOf(
            "javascript:alert(1)",
            "intent://scan/#Intent;scheme=zxing;end",
            "file:///sdcard/a.html",
            "data:text/html,<b>hi</b>",
            "WIFI:S:Example;T:WPA;P:secret;;",
            "mailto:someone@example.com",
            "example.com",
            "just some text",
            "http://",
            "https:///path",
            "https://exa mple.com",
        ).forEach { code ->
            assertEquals(code, WidgetRoute.Scan.Ask(code.trim()), WidgetRoute.scanResult(code))
        }
    }

    @Test
    fun openOnAnAskedCodeNeverHandsItToAnotherApp() {
        val site = WidgetRoute.webTarget("example.com")
        assertEquals(Incoming.Kind.Url, site?.kind)
        assertEquals("https://example.com", site?.text)
        listOf(
            "mailto:someone@example.com", "tel:+100", "intent://x#Intent;end", "weixin://dl/x",
            "javascript:alert(1)", "WIFI:S:x;;", "file:///a",
        )
            .forEach { assertEquals(it, Incoming.Kind.Search, WidgetRoute.webTarget(it)?.kind) }
        assertNull(WidgetRoute.webTarget("   "))
    }
}
