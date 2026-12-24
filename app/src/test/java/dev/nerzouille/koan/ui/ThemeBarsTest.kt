package dev.nerzouille.koan.ui

import android.content.res.Configuration
import androidx.activity.ComponentActivity
import androidx.core.view.WindowCompat
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner

/** The status bar's icons read on Koan's theme, and still do once the phone has turned. */
@RunWith(RobolectricTestRunner::class)
class ThemeBarsTest {
    private val activity = Robolectric.buildActivity(ComponentActivity::class.java).setup().visible().get()

    private fun darkIcons() = WindowCompat.getInsetsController(activity.window, activity.window.decorView).run {
        isAppearanceLightStatusBars to isAppearanceLightNavigationBars
    }

    private fun turn(to: Int) {
        val config = Configuration(activity.resources.configuration).apply { orientation = to }
        activity.onConfigurationChanged(config)
        activity.window.decorView.dispatchConfigurationChanged(config)
    }

    @Test
    fun `turning the phone keeps the icons the theme asked for`() {
        // As MainActivity: white until the theme is read.
        activity.window.behindBars()
        activity.window.barIcons(dark = true)
        for (dark in listOf(false, true, false)) {
            activity.window.barIcons(dark)
            assertEquals(!dark to !dark, darkIcons())
            turn(Configuration.ORIENTATION_LANDSCAPE)
            turn(Configuration.ORIENTATION_PORTRAIT)
            assertEquals("after a turn, dark theme: $dark", !dark to !dark, darkIcons())
        }
    }
}
