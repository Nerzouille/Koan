package dev.nerzouille.koan.ui.overview

import android.graphics.Bitmap
import android.graphics.Color
import android.util.Base64
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import dev.nerzouille.koan.favicon.IconStore
import dev.nerzouille.koan.screenshots.Fakes
import dev.nerzouille.koan.sync.ZenRoomMapper
import dev.nerzouille.koan.ui.landscape.SidebarIcon
import dev.nerzouille.koan.ui.theme.KoanTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer

/** A tab never shows as a hole: whatever can't be seen or drawn leaves its letter tile. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class FaviconFallbackTest {
    @get:Rule
    val compose = createComposeRule()

    private val url = "https://example.com/"
    private val letter = faviconLook(url).color.toArgb()

    @Before
    fun offline() {
        // Robolectric's native code looks up the nio classes on first use; on a worker's thread that can abort the JVM.
        Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888).copyPixelsToBuffer(ByteBuffer.allocate(4))
        // Only what the phone has: nothing is fetched here.
        IconStore.isPrivatePage = { true }
        IconStore.initialize(ApplicationProvider.getApplicationContext())
    }

    private fun stored(id: String, color: Int): String {
        val png = ByteArrayOutputStream()
        Bitmap.createBitmap(IconStore.MAX_PX, IconStore.MAX_PX, Bitmap.Config.ARGB_8888).apply {
            // A round-ish glyph on see-through, as a real one.
            for (x in 20 until width - 20) for (y in 20 until height - 20) setPixel(x, y, color)
        }.compress(Bitmap.CompressFormat.PNG, 100, png)
        val key = ZenRoomMapper.INLINE_ICON_PREFIX + id
        val data = "data:image/png;base64," + Base64.encodeToString(png.toByteArray(), Base64.NO_WRAP)
        runBlocking { IconStore.storeInline(mapOf(key to data), setOf(key)) }
        return key
    }

    /** What the cards' and lists' icon, then the sidebar's, show left of the letter's middle. */
    private fun shown(icon: String?, static: Boolean = false, dark: Boolean = false): List<Int> {
        compose.setContent {
            KoanTheme(dark) {
                val card = Fakes.spaces().first().stack.first().copy(url = url, icon = icon, staticIcon = static)
                Row(Modifier.background(KoanTheme.colors.Base)) {
                    Row(Modifier.testTag("list").size(40.dp)) { Favicon(url, 40.dp, icon = icon, staticIcon = static) }
                    Row(Modifier.testTag("sidebar").size(40.dp)) { SidebarIcon(card, 40.dp, { 40.dp }) }
                }
            }
        }
        repeat(3) {
            compose.waitForIdle()
            Thread.sleep(150)
        }
        compose.waitForIdle()
        return listOf("list", "sidebar").map { tag ->
            val image = compose.onNodeWithTag(tag).captureToImage().asAndroidBitmap()
            image.getPixel(image.width / 5, image.height / 2)
        }
    }

    @Test
    fun `no icon at all`() = assertEquals(listOf(letter, letter), shown(null))

    @Test
    fun `an empty picture`() = assertEquals(listOf(letter, letter), shown(stored("blank1", Color.TRANSPARENT)))

    @Test
    fun `a white picture on light`() = assertEquals(listOf(letter, letter), shown(stored("white1", Color.WHITE)))

    @Test
    fun `a white picture shows on dark`() =
        assertEquals(listOf(Color.WHITE, Color.WHITE), shown(stored("white2", Color.WHITE), dark = true))

    @Test
    fun `a Zen icon Koan can't draw`() =
        assertEquals(listOf(letter, letter), shown("chrome://example/skin/qqqqqqqqqqqqqqqqqqqqqqqq.svg", static = true))

    @Test
    fun `a mod's icon that can't be drawn`() =
        assertEquals(listOf(letter, letter), shown("resource://zia-own-icons/none.svg", static = true))
}
