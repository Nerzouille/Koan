package dev.nerzouille.koan.screenshots

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.nerzouille.koan.ui.kit.DestructiveButton
import dev.nerzouille.koan.ui.kit.KoanToastHost
import dev.nerzouille.koan.ui.kit.KoanToggle
import dev.nerzouille.koan.ui.kit.PrimaryButton
import dev.nerzouille.koan.ui.kit.QuietButton
import dev.nerzouille.koan.ui.kit.SecondaryButton
import dev.nerzouille.koan.ui.kit.Toast
import dev.nerzouille.koan.ui.kit.ToastState
import dev.nerzouille.koan.ui.menu.DockPopupRow
import dev.nerzouille.koan.ui.theme.KoanTheme
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Golden images of beta.3's kit: buttons, toggles, dock popup rows, a toast. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = GOLDEN_SCREEN)
class KitGoldenTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun buttonsAndToggles() = compose.golden("kit-buttons", Look.entries, fontScales = FONT_SCALES) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PrimaryButton("Primary", {})
                SecondaryButton("Secondary", {})
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QuietButton("Quiet", {})
                DestructiveButton("Delete", {})
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                KoanToggle(checked = true, onCheckedChange = {})
                KoanToggle(checked = false, onCheckedChange = {})
                KoanToggle(checked = true, onCheckedChange = null)
            }
        }
    }

    @Test
    fun dockPopupRows() = compose.golden("kit-popup-rows", LightDark, width = 260) {
        Column(Modifier.padding(vertical = 8.dp)) {
            listOf("New tab", "Close tab", "Close all tabs").forEach { label ->
                DockPopupRow(interactive = true, onClick = {}) { Text(label, color = KoanTheme.colors.TextPrimary) }
            }
        }
    }

    @Test
    fun undoToast() = compose.golden("kit-toast", LightDark, height = 160, fontScales = FONT_SCALES) {
        val state = remember { ToastState() }
        LaunchedEffect(Unit) { state.show(Toast("Tab closed", "Undo", detail = "Example page 1") {}) }
        Box(Modifier.fillMaxSize()) { KoanToastHost(state, bottom = 24.dp) }
    }
}
