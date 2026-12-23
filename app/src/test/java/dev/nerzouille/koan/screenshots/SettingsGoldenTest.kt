package dev.nerzouille.koan.screenshots

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import dev.nerzouille.koan.data.SidebarSide
import dev.nerzouille.koan.data.SidebarTint
import dev.nerzouille.koan.ui.icons.KoanIcons
import dev.nerzouille.koan.ui.settings.SettingsDivider
import dev.nerzouille.koan.ui.settings.SettingsPageFrame
import dev.nerzouille.koan.ui.settings.SettingsRow
import dev.nerzouille.koan.ui.settings.SettingsSection
import dev.nerzouille.koan.ui.settings.SettingsToggleRow
import dev.nerzouille.koan.ui.settings.SidebarRows
import dev.nerzouille.koan.ui.theme.BarTokens
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.SettingsTokens
import dev.nerzouille.koan.ui.update.UpdateStrip
import dev.nerzouille.koan.update.UpdateStatus
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Golden images of beta.3's settings page parts and the update strip (fake data). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = GOLDEN_SCREEN)
class SettingsGoldenTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun updateStrip() = compose.golden("update-strip", LightDark) {
        Box(Modifier.height(BarTokens.StripHeight).background(KoanTheme.colors.Dock)) {
            UpdateStrip(UpdateStatus.Available("1.0.0", "https://example.com/release"), onUpdate = {}, onDismiss = {})
        }
    }

    @Test
    fun settingsPage() = compose.golden("settings-page", LightDark, height = PHONE_HEIGHT) {
        SettingsBackdrop { SettingsPage() }
    }

    @Test
    fun sidebar() = compose.golden("settings-sidebar", LightDark) {
        SettingsBackdrop {
            Column(Modifier.padding(horizontal = SettingsTokens.Padding)) {
                SidebarRows(SidebarSide.AwayFromCamera, SidebarTint.OnSwitch, on = true, onSide = {}, onTint = {})
            }
        }
    }

    /** Landscape: the content in a column, the wash as wide as the screen. */
    @Test
    @Config(qualifiers = "w891dp-h411dp-land-xhdpi")
    fun settingsPageLandscape() = compose.golden("landscape-settings-page", LightDark, width = PHONE_HEIGHT, height = SHORT_HEIGHT) {
        SettingsBackdrop { SettingsPage() }
    }

    @Composable
    private fun SettingsPage() {
        SettingsPageFrame("Settings", interactive = true, onBack = {}) {
            SettingsSection("General")
            SettingsRow(KoanIcons.Spaces, "Spaces", interactive = true, value = "4", chevron = true)
            SettingsDivider()
            SettingsRow(KoanIcons.Globe, "Search engine", interactive = true, value = "Example", chevron = true)
            SettingsDivider()
            SettingsRow(KoanIcons.Play, "Start page", interactive = true, subtitle = "After 1 hour unused")
            SettingsDivider()
            SettingsToggleRow(KoanIcons.Info, "Search suggestions", on = true, checked = true, onChange = {})
            SettingsDivider()
            SettingsToggleRow(KoanIcons.Contrast, "Skip AMP pages", on = true, checked = false, onChange = {})
            SettingsSection("Later")
            SettingsRow(KoanIcons.Download, "Coming later", interactive = true, enabled = false)
        }
    }
}
