package dev.nerzouille.koan.screenshots

import androidx.compose.animation.core.exponentialDecay
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import dev.nerzouille.koan.data.SpaceTheme
import dev.nerzouille.koan.data.ZenPresets
import dev.nerzouille.koan.ui.settings.SpaceEditUi
import dev.nerzouille.koan.ui.settings.SpaceIcons
import dev.nerzouille.koan.ui.settings.SpaceItem
import dev.nerzouille.koan.ui.settings.SpaceSheetContent
import dev.nerzouille.koan.ui.settings.SpacesPage
import dev.nerzouille.koan.ui.settings.SpacesUi
import dev.nerzouille.koan.ui.sheet.Detent
import dev.nerzouille.koan.ui.sheet.KoanSheet
import dev.nerzouille.koan.ui.sheet.SheetNav
import dev.nerzouille.koan.ui.sheet.SheetPageScope
import dev.nerzouille.koan.ui.sheet.SheetState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Settings › Spaces and the space edit sheet (local spaces step 2, fake spaces). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = GOLDEN_SCREEN)
class SpacesGoldenTest {
    @get:Rule
    val compose = createComposeRule()

    /** Zen's bright analogous presets start at 9 in its list. */
    private fun swatch(i: Int) = SpaceTheme.of(ZenPresets.all[9 + i]).colors

    private val items = listOf(
        SpaceItem("{a}", "Work", "💼", swatch(6), zen = true, tabs = 12),
        SpaceItem("{b}", "Reading", SpaceIcons.address("book"), swatch(5), zen = false, tabs = 1),
        SpaceItem("{c}", "Trips", SpaceIcons.address("airplane"), swatch(3), zen = false, tabs = 0),
        SpaceItem("{d}", "Garden", "🌱", emptyList(), zen = false, tabs = 3),
    )
    private val ui = SpacesUi(items, onNew = {}, onOpen = {}, onReorder = {})

    private val recent = listOf("🌱", "🌵", "🌴", "🌸", "🍄")

    private fun edit(i: Int) = SpaceEditUi(
        items[i], items, canDelete = true, recentEmoji = recent,
        onSwitch = {}, onRename = {}, onIcon = {}, onTheme = {}, onDelete = {}, onNew = {},
    )

    /** The emoji lists read before any sheet shows, so the emoji images never catch them still loading. */
    @org.junit.Before
    fun loadEmoji() {
        kotlinx.coroutines.runBlocking {
            dev.nerzouille.koan.ui.settings.SpaceEmoji.load(androidx.test.core.app.ApplicationProvider.getApplicationContext())
        }
    }

    @Test
    fun spacesList() = compose.golden("spaces-list", LightDark, height = PHONE_HEIGHT) {
        SettingsBackdrop { SpacesPage(ui, on = true, onBack = {}) }
    }

    @Test
    fun spaceSheet() = compose.golden("space-sheet", LightDark, height = PHONE_HEIGHT) {
        OverList(Detent.Compact) { page, sheet -> SpaceSheetContent(edit(1), page, sheet) }
    }

    @Test
    fun spaceSheetExpanded() = compose.golden("space-sheet-expanded", LightDark, height = PHONE_HEIGHT) {
        OverList(Detent.Full) { page, sheet -> SpaceSheetContent(edit(1), page, sheet) }
    }

    @Test
    fun spaceSheetColour() = compose.golden("space-sheet-colour", LightDark, height = PHONE_HEIGHT) {
        OverList(Detent.Compact) { page, sheet -> SpaceSheetContent(edit(2), page, sheet, startOnColour = true) }
    }

    @Test
    fun spaceSheetColourExpanded() = compose.golden("space-sheet-colour-expanded", LightDark, height = PHONE_HEIGHT) {
        OverList(Detent.Full) { page, sheet -> SpaceSheetContent(edit(2), page, sheet, startOnColour = true) }
    }

    /** An emoji space on its category (design 6c): the chips, the emoji in the icon grid. */
    @Test
    fun spaceSheetEmoji() = compose.golden("space-sheet-emoji", LightDark, height = PHONE_HEIGHT) {
        OverList(Detent.Compact) { page, sheet -> SpaceSheetContent(edit(3), page, sheet, startLayer = "nature") }
    }

    @Test
    fun zenSpaceSheet() = compose.golden("space-sheet-zen", listOf(Look.Light), height = PHONE_HEIGHT) {
        OverList(Detent.Compact) { page, sheet -> SpaceSheetContent(edit(0), page, sheet) }
    }

    /** The sheet at [detent] over Settings › Spaces, as the phone shows it. */
    @Composable
    private fun OverList(detent: Detent, content: @Composable (SheetPageScope, SheetState) -> Unit) {
        val scope = rememberCoroutineScope()
        val state = remember { SheetState(scope, exponentialDecay()) }
        val nav = remember { SheetNav(scope, Unit) }
        LaunchedEffect(Unit) { state.animateTo(detent) }
        Box(Modifier.fillMaxSize()) {
            SettingsBackdrop { SpacesPage(ui, on = false, onBack = {}) }
            KoanSheet(state, nav) { _, page -> content(page, state) }
        }
    }
}
