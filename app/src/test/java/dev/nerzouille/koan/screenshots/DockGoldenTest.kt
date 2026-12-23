package dev.nerzouille.koan.screenshots

import androidx.compose.animation.core.exponentialDecay
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import dev.nerzouille.koan.ui.OverviewMotion
import dev.nerzouille.koan.ui.bar.BarGestures
import dev.nerzouille.koan.ui.bar.DrawerContent
import dev.nerzouille.koan.ui.bar.DrawerStatus
import dev.nerzouille.koan.ui.bar.FindUi
import dev.nerzouille.koan.ui.bar.KoanBar
import dev.nerzouille.koan.ui.bar.PageInfo
import dev.nerzouille.koan.ui.bar.AddressRow
import dev.nerzouille.koan.ui.bar.SpaceScrub
import dev.nerzouille.koan.ui.bar.WorkspaceSwitcher
import dev.nerzouille.koan.ui.browser.TabSwipe
import dev.nerzouille.koan.ui.overview.SpacePager
import dev.nerzouille.koan.ui.sheet.Detent
import dev.nerzouille.koan.ui.sheet.SheetState
import dev.nerzouille.koan.ui.update.UpdateStrip
import dev.nerzouille.koan.update.UpdateStatus
import kotlinx.coroutines.flow.MutableStateFlow
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Golden images of beta.3's dock: in the overview, over a page, with the update strip, with the drawer. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = GOLDEN_SCREEN)
class DockGoldenTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun dockInTheOverview() = compose.golden("dock-overview", LightDark, height = PHONE_HEIGHT, fontScales = FONT_SCALES) {
        Dock(overviewOpen = true)
    }

    @Test
    fun dockOverAPage() = compose.golden("dock-page", Look.entries, height = PHONE_HEIGHT, fontScales = FONT_SCALES) {
        Dock(overviewOpen = false)
    }

    @Test
    fun dockWithTheUpdateStrip() = compose.golden("dock-update-strip", LightDark, height = PHONE_HEIGHT, fontScales = FONT_SCALES) {
        Dock(overviewOpen = true, strip = true)
    }

    /** The find field has the typing ring, never the brand gradient. */
    @Test
    fun dockFindInPage() = compose.golden("dock-find", LightDark, height = PHONE_HEIGHT) {
        Dock(overviewOpen = false, find = FindUi("moon", "2/14", {}, {}, {}))
    }

    @Test
    fun drawerOpen() = compose.golden("drawer-compact", LightDark, height = PHONE_HEIGHT, fontScales = FONT_SCALES) {
        Dock(overviewOpen = true, drawer = Detent.Compact)
    }

    @Composable
    private fun Dock(overviewOpen: Boolean, strip: Boolean = false, drawer: Detent = Detent.Closed, find: FindUi? = null) {
        val scope = rememberCoroutineScope()
        val spaces = Fakes.spaces()
        val bar = remember {
            BarGestures(
                pager = SpacePager(0, scope),
                drawer = SheetState(scope, exponentialDecay()),
                overview = OverviewMotion(overviewOpen),
                tabSwipe = TabSwipe(scope, MutableStateFlow(null)),
                scrub = SpaceScrub(scope),
            )
        }
        LaunchedEffect(drawer) { if (drawer != Detent.Closed) bar.drawer.animateTo(drawer) }
        val update = UpdateStatus.Available("1.0.0", "https://example.com/release")
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
            KoanBar(
                overviewOpen = overviewOpen,
                overview = { if (overviewOpen) 1f else 0f },
                bar = bar,
                loading = false,
                loadProgress = { 0f },
                dockHide = { 0f },
                dockAway = { false },
                drawerContent = { modifier ->
                    DrawerContent(spaces, bar.pager, bar.drawer, DrawerStatus.Synced(at = 0L), { _, _ -> }, { _, _ -> }, {}, modifier)
                },
                switcher = { modifier -> WorkspaceSwitcher(spaces, bar.pager, enabled = overviewOpen, modifier = modifier.fillMaxSize()) },
                address = { modifier ->
                    AddressRow(
                        page = PageInfo("https://example.com/page-12", loading = false, canGoBack = true, canGoForward = false),
                        tabCount = 5,
                        editing = false,
                        overviewOpen = overviewOpen,
                        overview = { if (overviewOpen) 1f else 0f },
                        onEditingChange = {}, onSubmit = {}, onSearchFromOverview = {}, onBack = {}, onTabs = {}, onMenu = {},
                        onHistory = {}, onRecentlyClosed = {}, onSettings = {}, onTabsMenu = {}, onBackMenu = {}, pillPressed = {},
                        find = find,
                        modifier = modifier,
                    )
                },
                strip = if (strip) { modifier -> UpdateStrip(update, {}, {}, modifier) } else null,
                stripOpen = strip,
            )
        }
    }
}
