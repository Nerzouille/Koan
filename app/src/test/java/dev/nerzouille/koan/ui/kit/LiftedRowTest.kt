package dev.nerzouille.koan.ui.kit

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import dev.nerzouille.koan.screenshots.Fakes
import dev.nerzouille.koan.favicon.IconStore
import dev.nerzouille.koan.ui.bar.SpaceScrub
import dev.nerzouille.koan.ui.landscape.LandscapeSidebar
import dev.nerzouille.koan.ui.landscape.SidebarState
import dev.nerzouille.koan.ui.landscape.SidebarTabActions
import dev.nerzouille.koan.ui.overview.CardModel
import dev.nerzouille.koan.ui.overview.DrawerRow
import dev.nerzouille.koan.ui.overview.SpacePager
import dev.nerzouille.koan.ui.settings.SpaceItem
import dev.nerzouille.koan.ui.settings.SpacesPage
import dev.nerzouille.koan.ui.settings.SpacesUi
import dev.nerzouille.koan.ui.theme.KoanTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** A row held and dragged ([reorderLift]) draws over the ones it passes, from the lift to the end of its drop. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w891dp-h411dp-land-xhdpi")
class LiftedRowTest {
    @get:Rule
    val compose = createComposeRule()

    private fun px(dp: Float) = dp * compose.density.density

    /**
     * Drags the row [first] over part of [second], the one below, then drops it: [into] dp above
     * [second]'s middle, across its title, only the lifted row's plain edge must show, on
     * the drop's first frames too. [slop]: the row only starts to move past it.
     */
    private fun check(first: String, second: String, into: Float, slop: Boolean = true, content: @Composable () -> Unit) {
        compose.mainClock.autoAdvance = false
        IconStore.isPrivatePage = { true }
        compose.setContent { KoanTheme(false) { Box(Modifier.fillMaxSize().background(KoanTheme.colors.Base)) { content() } } }
        compose.mainClock.advanceTimeBy(1_000)
        val a = compose.onNodeWithText(first).getUnclippedBoundsInRoot()
        val b = compose.onNodeWithText(second).getUnclippedBoundsInRoot()
        val y = px((b.top + b.bottom).value / 2 - into)
        val title = compose.onNodeWithText(second, useUnmergedTree = true).getUnclippedBoundsInRoot()
        fun strip() = colours(title.left.value, y)
        assertTrue("nothing of $second to cover", strip().size > 1)
        val before = strip()
        compose.onNodeWithText(first).performTouchInput { down(center) }
        compose.mainClock.advanceTimeBy(1_000)
        // Less than half a row: the one below keeps its place, under this one's lower edge.
        val by = (b.top - a.bottom).value + (a.bottom - a.top).value * 0.49f
        compose.onNodeWithText(first).performTouchInput { moveBy(Offset(0f, px(by) + if (slop) viewConfiguration.touchSlop else 0f)) }
        repeat(20) { compose.mainClock.advanceTimeByFrame() }
        assertEquals("$second shows through $first", 1, strip().size)
        compose.onRoot().performTouchInput { up() }
        // After that it has gone up from there, towards its slot.
        repeat(2) {
            compose.mainClock.advanceTimeByFrame()
            assertEquals("$second is over $first on frame $it of its drop", 1, strip().size)
        }
        compose.mainClock.advanceTimeBy(2_000)
        assertEquals("back as it was", before, strip())
    }

    /** What is drawn at [y] px over the start of a title at [left] dp. */
    private fun colours(left: Float, y: Float): Set<Int> {
        val shot = compose.onRoot().captureToImage().asAndroidBitmap().copy(Bitmap.Config.ARGB_8888, false)
        return (0..60).map { shot.getPixel(px(left + it / 2f).toInt(), y.toInt()) }.toSet()
    }

    @Composable
    private fun Sidebar(tabs: List<CardModel>, pins: List<CardModel>) {
        val scope = rememberCoroutineScope()
        val space = Fakes.spaces().first().copy(essentials = emptyList(), pinned = pins.map { DrawerRow.Tab(it, depth = 0) }, stack = tabs)
        val actions = SidebarTabActions({ emptyList() }, { _, _ -> }, onReorderTabs = {}, onReorderPins = {})
        LandscapeSidebar(
            remember { SidebarState(scope, startExpanded = true) }, space, listOf(space), remember { SpacePager(0, scope) },
            remember { SpaceScrub(scope) }, activeId = null, host = "example.com", onOpen = {}, onNewTab = {}, onSearch = {},
            onMore = {}, onSettings = {}, onTabs = {}, onCloseCurrent = {}, tabActions = actions,
        )
    }

    @Composable
    private fun cards(name: String) = List(3) { i ->
        Fakes.spaces().first().stack.first().copy(id = "$name-$i", title = "$name-$i", active = false, pinned = name == "pin")
    }

    @Test
    fun `a tab in the sidebar`() = check("tab-2", "tab-1", into = 4f) { Sidebar(cards("tab"), emptyList()) }

    @Test
    fun `a pin in the sidebar`() = check("pin-0", "pin-1", into = 4f) { Sidebar(cards("tab"), cards("pin")) }

    @Test
    fun `the last pin, over the row under it`() = check("pin-2", "New tab", into = 4f) { Sidebar(cards("tab"), cards("pin")) }

    @Test
    fun `a space in Settings`() = check("One", "Two", into = 5f, slop = false) {
        val items = listOf("One", "Two", "Three").map { SpaceItem(it, it, "", emptyList(), zen = false, tabs = 1) }
        SpacesPage(SpacesUi(items, onNew = {}, onOpen = {}, onReorder = {}), on = true, onBack = {})
    }
}
