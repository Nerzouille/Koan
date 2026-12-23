package dev.nerzouille.koan.favicon

import android.graphics.Bitmap
import android.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode
import java.net.URI

/** Large icons first, and a small one keeps its real size. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class LargeIconsTest {
    private val page = URI("https://example.com/a/")

    private fun candidates(head: String) = FaviconDiscovery.candidates("<head>$head</head>", page, page)

    @Test
    fun `the touch icon, then a large icon, then the svg, then small ones`() {
        val urls = candidates(
            """<link rel="icon" href="/16.png" sizes="16x16"><link rel="icon" href="/192.png" sizes="192x192">
               <link rel="icon" href="/i.svg" type="image/svg+xml"><link rel="icon" href="/x.ico">
               <link rel="apple-touch-icon" href="/touch.png" sizes="180x180">""",
        )
        val names = listOf("touch.png", "192.png", "i.svg", "16.png", "x.ico", "apple-touch-icon.png", "favicon.ico")
        assertEquals(names.map { "https://example.com/$it" }, urls)
    }

    @Test
    fun `the manifest is found and resolved`() {
        val html = """<head><link crossorigin="use-credentials" rel="manifest" href="../app.json"></head>"""
        assertEquals(URI("https://example.com/app.json"), FaviconDiscovery.manifest(html, page))
        assertNull(FaviconDiscovery.manifest("<head></head>", page))
    }

    @Test
    fun `manifest icons, the closest to 192 from above first, never a silhouette`() {
        val json = """{"icons":[
            {"src":"48.png","sizes":"48x48"}, {"src":"512.png","sizes":"512x512"}, {"src":"/192.png","sizes":"192x192","purpose":"any maskable"},
            {"src":"mask.png","sizes":"192x192","purpose":"maskable"}, {"src":"mono.png","sizes":"192x192","purpose":"monochrome"},
            {"src":"data:image/png;base64,AA","sizes":"192x192"}]}"""
        val urls = ManifestIcons.parse(json, URI("https://example.com/static/app.json"))
        assertEquals(
            listOf("192.png", "static/512.png", "static/48.png", "static/mask.png").map { "https://example.com/$it" },
            urls,
        )
        assertTrue(ManifestIcons.parse("not json", page).isEmpty())
    }

    @Test
    fun `google maps has its own icon`() {
        assertEquals("https://google.com/maps", FaviconDiscovery.siteKey(URI("https://www.google.com/maps/place/x")))
        assertEquals("https://google.com", FaviconDiscovery.siteKey(URI("https://www.google.com/search")))
    }

    private fun square(size: Int, color: Int) = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888).apply { eraseColor(color) }

    @Test
    fun `a small icon is never scaled up, a large one is scaled down`() {
        assertEquals(16, IconStore.normalized(square(16, Color.RED)).width)
        assertEquals(IconStore.MAX_PX, IconStore.normalized(square(512, Color.RED)).width)
    }

    @Test
    fun `a dark square with a light drawing shows by itself, a dark drawing doesn't`() {
        val tile = square(64, Color.BLACK).apply { for (x in 20..43) for (y in 20..43) setPixel(x, y, Color.WHITE) }
        val drawing = square(64, Color.TRANSPARENT).apply { for (x in 20..43) for (y in 20..43) setPixel(x, y, Color.BLACK) }
        assertFalse(IconStore.isDark(tile))
        assertTrue(IconStore.isDark(drawing))
    }

    @Test
    fun `an icon's see-through margin is known, so what shows can be drawn at full size`() {
        val padded = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
        for (x in 10 until 90) for (y in 20 until 80) padded.setPixel(x, y, Color.RED)
        assertEquals(0.8f, padded.visibleShare(), 0.001f)
        padded.eraseColor(Color.RED)
        assertEquals(1f, padded.visibleShare(), 0.001f)
    }
}
