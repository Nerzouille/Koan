package dev.nerzouille.koan.ui.overview

import android.graphics.Bitmap
import android.graphics.Color
import android.util.Base64
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer

/** A small favicon keeps its own size, pixel for pixel; in the sidebar and Essentials it is scaled up to 24dp at most. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "xxhdpi")
class FaviconSharpTest {
    @get:Rule
    val compose = createComposeRule()

    @Before
    fun offline() {
        // Robolectric's native code looks up the nio classes on first use; on a worker's thread that can abort the JVM.
        Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888).copyPixelsToBuffer(ByteBuffer.allocate(4))
        IconStore.isPrivatePage = { true }
        IconStore.initialize(ApplicationProvider.getApplicationContext())
    }

    private fun stored(id: String, px: Int): String {
        val png = ByteArrayOutputStream()
        Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.RED) }.compress(Bitmap.CompressFormat.PNG, 100, png)
        val key = ZenRoomMapper.INLINE_ICON_PREFIX + id
        val data = "data:image/png;base64," + Base64.encodeToString(png.toByteArray(), Base64.NO_WRAP)
        runBlocking { IconStore.storeInline(mapOf(key to data), setOf(key)) }
        return key
    }

    /** How many px of a [px] wide red icon show across a 36dp (108px) icon: in the lists, the sidebar, an Essential. */
    private fun widths(px: Int): List<Int> {
        val key = stored("sharp$px", px)
        compose.setContent {
            KoanTheme(false) {
                val card = Fakes.spaces().first().stack.first().copy(icon = key, staticIcon = false)
                Row(Modifier.background(KoanTheme.colors.Base)) {
                    Box(Modifier.testTag("list").size(48.dp), Alignment.Center) { Favicon(card.url, 36.dp, icon = key) }
                    Box(Modifier.testTag("sidebar").size(48.dp), Alignment.Center) { SidebarIcon(card, 44.dp, { 36.dp }) }
                    Box(Modifier.testTag("essential").size(48.dp), Alignment.Center) { SidebarIcon(card, 36.dp, { 36.dp }, exact = true) }
                }
            }
        }
        repeat(3) {
            compose.waitForIdle()
            Thread.sleep(150)
        }
        compose.waitForIdle()
        return listOf("list", "sidebar", "essential").map { tag ->
            val image = compose.onNodeWithTag(tag).captureToImage().asAndroidBitmap().copy(Bitmap.Config.ARGB_8888, false)
            (0 until image.width).count { image.getPixel(it, image.height / 2) == Color.RED }
        }
    }

    @Test
    fun `a 48px icon takes 48px, 24dp in the sidebar and Essentials`() = floored(48)

    @Test
    fun `a large one fills its place`() = widths(180).forEach { assertTrue("$it px", it in 106..108) }

    @Test
    fun `a 16px icon takes 16px, 24dp in the sidebar and Essentials`() = floored(16)

    /** Past the floor, at its own size again. */
    @Test
    fun `a 90px icon takes 90px everywhere`() = widths(90).forEach { assertTrue("$it px", it in 88..90) }

    /** 24dp = 72px here. */
    private fun floored(px: Int) {
        val (list, sidebar, essential) = widths(px)
        assertTrue("$list px", list in px - 2..px)
        assertTrue("$sidebar px", sidebar in 70..72)
        assertTrue("$essential px", essential in 70..72)
    }

    /** The file from before 1.0 beta 4 was scaled up: the one that replaces it shows without a restart. */
    @Test
    fun `an icon written again is read again`() {
        IconStore.isPrivatePage = { false }
        val key = ZenRoomMapper.INLINE_ICON_PREFIX + "again1"
        stored("again1", 128)
        runBlocking {
            assertEquals(128, IconStore.load("about:blank", key)?.px)
            // Gone from the disk, not from the memory.
            IconStore.storeInline(emptyMap(), emptySet())
            stored("again1", 32)
            assertEquals(32, IconStore.load("about:blank", key)?.px)
        }
    }
}
