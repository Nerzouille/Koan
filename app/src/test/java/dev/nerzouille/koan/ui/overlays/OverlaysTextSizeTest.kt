package dev.nerzouille.koan.ui.overlays

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.Density
import dev.nerzouille.koan.ui.Overlays
import dev.nerzouille.koan.ui.rememberOverlays
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Settings is open while the phone's text size changes (Android's settings, a quick tile). */
@RunWith(RobolectricTestRunner::class)
class OverlaysTextSizeTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `Settings stays open with a new text size`() {
        var fontScale by mutableFloatStateOf(1f)
        lateinit var overlays: Overlays
        rule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(2.75f, fontScale)) {
                overlays = rememberOverlays(rememberCoroutineScope())
            }
        }
        rule.runOnIdle { overlays.settingsOpen = true }

        fontScale = 2f

        rule.runOnIdle { assertTrue(overlays.settingsOpen) }
    }
}
