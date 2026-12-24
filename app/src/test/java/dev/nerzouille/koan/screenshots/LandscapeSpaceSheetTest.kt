package dev.nerzouille.koan.screenshots

import androidx.compose.animation.core.exponentialDecay
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import dev.nerzouille.koan.ui.settings.SpaceEditUi
import dev.nerzouille.koan.ui.settings.SpaceIcons
import dev.nerzouille.koan.ui.settings.SpaceItem
import dev.nerzouille.koan.ui.settings.SpaceSheetContent
import dev.nerzouille.koan.ui.sheet.Detent
import dev.nerzouille.koan.ui.sheet.KoanSheet
import dev.nerzouille.koan.ui.sheet.LocalOverlayArea
import dev.nerzouille.koan.ui.sheet.OverlayArea
import dev.nerzouille.koan.ui.sheet.SheetNav
import dev.nerzouille.koan.ui.sheet.SheetState
import dev.nerzouille.koan.ui.theme.SheetTokens
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The space edit sheet on a phone held sideways, as tall as the owner's less the gesture bar: all of it shows. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w891dp-h${SHORT_HEIGHT}dp-land-xhdpi")
class LandscapeSpaceSheetTest {
    @get:Rule
    val compose = createComposeRule()

    private val items = listOf(
        SpaceItem("{b}", "Reading", SpaceIcons.address("book"), emptyList(), zen = false, tabs = 1),
        SpaceItem("{d}", "Garden", "🌱", emptyList(), zen = false, tabs = 3),
    )

    @Composable
    private fun Sheet(colour: Boolean = false) {
        val scope = rememberCoroutineScope()
        val state = remember { SheetState(scope, exponentialDecay()) }
        val ui = SpaceEditUi(
            items[1], items, canDelete = true, recentEmoji = listOf("🌱", "🌵"),
            onSwitch = {}, onRename = {}, onIcon = {}, onTheme = {}, onDelete = {}, onNew = {},
        )
        LaunchedEffect(Unit) { state.animateTo(Detent.Compact) }
        CompositionLocalProvider(LocalOverlayArea provides OverlayArea(0.dp, 0.dp, sidebar = { 0.dp })) {
            KoanSheet(state, remember { SheetNav(scope, Unit) }) { _, page -> SpaceSheetContent(ui, page, state, startOnColour = colour) }
        }
    }

    private fun assertDeleteShows() {
        val text = compose.onNodeWithText("Delete space").getUnclippedBoundsInRoot()
        val rowBottom = (text.top + text.bottom) / 2 + SheetTokens.RowHeight / 2
        assertTrue("$rowBottom", rowBottom <= SHORT_HEIGHT.dp)
    }

    @Test
    fun icon() {
        compose.golden("landscape-space-sheet", LightDark, width = PHONE_HEIGHT, height = SHORT_HEIGHT) { Sheet() }
        assertDeleteShows()
    }

    @Test
    fun colour() {
        compose.golden("landscape-space-sheet-colour", listOf(Look.Dark), width = PHONE_HEIGHT, height = SHORT_HEIGHT) {
            Sheet(colour = true)
        }
        assertDeleteShows()
    }
}
