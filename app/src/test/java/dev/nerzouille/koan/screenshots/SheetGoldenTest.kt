package dev.nerzouille.koan.screenshots

import androidx.compose.animation.core.exponentialDecay
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.nerzouille.koan.ui.icons.KoanIcons
import dev.nerzouille.koan.ui.kit.CardChoices
import dev.nerzouille.koan.ui.sheet.Detent
import dev.nerzouille.koan.ui.sheet.KoanCard
import dev.nerzouille.koan.ui.sheet.KoanSheet
import dev.nerzouille.koan.ui.sheet.RowChevron
import dev.nerzouille.koan.ui.sheet.RowValue
import dev.nerzouille.koan.ui.sheet.SheetDivider
import dev.nerzouille.koan.ui.sheet.SheetGroup
import dev.nerzouille.koan.ui.sheet.SheetNav
import dev.nerzouille.koan.ui.sheet.SheetRow
import dev.nerzouille.koan.ui.sheet.SheetState
import dev.nerzouille.koan.ui.sheet.SheetTile
import dev.nerzouille.koan.ui.theme.KoanTheme
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Golden images of beta.3's sheet containers: the over-page sheet (⋯ menu look) and a card. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = GOLDEN_SCREEN)
class SheetGoldenTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun menuSheet() = compose.golden("sheet-menu", Look.entries, height = PHONE_HEIGHT) {
        val scope = rememberCoroutineScope()
        val state = remember { SheetState(scope, exponentialDecay()) }
        val nav = remember { SheetNav(scope, "root") }
        LaunchedEffect(Unit) { state.animateTo(Detent.Compact) }
        Box(Modifier.fillMaxSize()) {
            KoanSheet(state, nav) { _, page ->
                Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SheetTile(KoanIcons.Download, "Downloads", page.interactive) {}
                        SheetTile(KoanIcons.Globe, "Translate", page.interactive) {}
                        SheetTile(KoanIcons.Essentials, "Essentials", page.interactive, enabled = false) {}
                    }
                    SheetGroup {
                        SheetRow(KoanIcons.Info, "Site settings", page.interactive, onClick = {}) { RowChevron() }
                        SheetDivider()
                        SheetRow(KoanIcons.Key, "Passwords", page.interactive, subtitle = "example.com", onClick = {}) { RowValue("2") }
                        SheetDivider()
                        SheetRow(KoanIcons.Folder, "Coming later", page.interactive, enabled = false)
                    }
                }
            }
        }
    }

    @Test
    fun confirmationCard() = compose.golden("card-confirm", LightDark, height = PHONE_HEIGHT) {
        val scope = rememberCoroutineScope()
        val state = remember { SheetState(scope, exponentialDecay()) }
        LaunchedEffect(Unit) { state.animateTo(Detent.Compact) }
        Box(Modifier.fillMaxSize()) {
            KoanCard(state) { interactive ->
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("Delete this password?", color = KoanTheme.colors.TextPrimary)
                    Text("example.com · someone@example.com", color = KoanTheme.colors.TextSecondary)
                    CardChoices("Delete", interactive, onAction = {}, onCancel = {}, destructive = true)
                }
            }
        }
    }
}
