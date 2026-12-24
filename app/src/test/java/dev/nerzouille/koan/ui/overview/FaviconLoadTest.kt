package dev.nerzouille.koan.ui.overview

import android.graphics.Bitmap
import android.graphics.Color
import android.util.Base64
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import dev.nerzouille.koan.favicon.IconStore
import dev.nerzouille.koan.sync.ZenRoomMapper
import dev.nerzouille.koan.ui.theme.KoanTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode
import java.io.ByteArrayOutputStream

/** An icon that isn't in memory yet replaces the letter tile once loaded (the letter used to stay). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class FaviconLoadTest {
    @get:Rule
    val compose = createComposeRule()

    private fun redIcon(): String {
        val png = ByteArrayOutputStream()
        val red = Bitmap.createBitmap(IconStore.MAX_PX, IconStore.MAX_PX, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.RED) }
        red.compress(Bitmap.CompressFormat.PNG, 100, png)
        return "data:image/png;base64," + Base64.encodeToString(png.toByteArray(), Base64.NO_WRAP)
    }

    @Test
    fun `a loaded icon covers the letter`() {
        // Golden tests leave it on, and a private page's icon is never kept in memory.
        IconStore.isPrivatePage = { false }
        IconStore.initialize(ApplicationProvider.getApplicationContext())
        val key = ZenRoomMapper.INLINE_ICON_PREFIX + "abc123"
        runBlocking { IconStore.storeInline(mapOf(key to redIcon()), setOf(key)) }
        compose.setContent {
            KoanTheme(false) { Box(Modifier.testTag("icon")) { Favicon("https://example.com/", 40.dp, icon = key) } }
        }
        compose.waitUntil(5_000) { IconStore.cached(key) != null }
        compose.waitForIdle()
        Thread.sleep(300)
        compose.waitForIdle()
        val image = compose.onNodeWithTag("icon").captureToImage().asAndroidBitmap()
        assertEquals(Integer.toHexString(Color.RED), Integer.toHexString(image.getPixel(image.width / 2, image.height / 2)))
    }
}
