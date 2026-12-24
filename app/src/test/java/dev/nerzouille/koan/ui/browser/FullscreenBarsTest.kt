package dev.nerzouille.koan.ui.browser

import android.view.WindowInsets
import android.view.WindowInsetsController
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Beside the sidebar there is no status bar; Koan's own player shows every bar as it closes. */
@RunWith(RobolectricTestRunner::class)
class FullscreenBarsTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private var player by mutableStateOf(false)

    /** What Koan asked for (a hidden getter of the platform's controller). */
    private fun statusShown(): Boolean {
        val controller = compose.activity.window.insetsController!!
        val types = WindowInsetsController::class.java.getMethod("getRequestedVisibleTypes").invoke(controller) as Int
        return types and WindowInsets.Type.statusBars() != 0
    }

    @Test
    fun `the status bar goes away again once a downloaded video is closed`() {
        compose.setContent { FullscreenBars(compose.activity, fullScreen = false, hideStatus = true, landscape = true, player = player) }
        compose.waitForIdle()
        assertFalse("beside the sidebar", statusShown())
        compose.runOnIdle { player = true }
        compose.waitForIdle()
        // What StandalonePlayer does as it closes.
        compose.runOnUiThread {
            val window = compose.activity.window
            WindowCompat.getInsetsController(window, window.decorView).show(WindowInsetsCompat.Type.systemBars())
        }
        assertTrue(statusShown())
        compose.runOnIdle { player = false }
        compose.waitForIdle()
        assertFalse("after the player", statusShown())
    }
}
