package dev.nerzouille.koan.ui.overview

import android.graphics.Bitmap
import android.graphics.Color
import android.util.Base64
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import dev.nerzouille.koan.favicon.IconStore
import dev.nerzouille.koan.sync.ZenRoomMapper
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode
import java.io.ByteArrayOutputStream

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class RememberIconTest {
    @get:Rule
    val compose = createComposeRule()

    /** The icon's own recomposition cancelled its fade: the letter stayed for good (2026-12-23). */
    @Test
    fun `an icon that has to load ends up fully shown`() {
        IconStore.initialize(ApplicationProvider.getApplicationContext())
        val png = ByteArrayOutputStream().also {
            val red = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.RED) }
            red.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        val key = ZenRoomMapper.INLINE_ICON_PREFIX + "abc123"
        val data = "data:image/png;base64," + Base64.encodeToString(png.toByteArray(), Base64.NO_WRAP)
        runBlocking { IconStore.storeInline(mapOf(key to data), setOf(key)) }
        lateinit var loaded: LoadedIcon
        compose.setContent { loaded = rememberIcon("https://example.com/", key) }
        compose.waitUntil(5_000) { loaded.icon != null }
        compose.waitForIdle()
        assertEquals(1f, loaded.reveal.value, 0f)
    }
}
