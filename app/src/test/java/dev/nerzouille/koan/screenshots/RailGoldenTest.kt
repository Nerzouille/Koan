package dev.nerzouille.koan.screenshots

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.nerzouille.koan.data.LandscapeLayout
import dev.nerzouille.koan.data.SidebarSide
import dev.nerzouille.koan.ui.bar.SpaceScrub
import dev.nerzouille.koan.ui.landscape.LandscapeSidebar
import dev.nerzouille.koan.ui.landscape.RailDrawer
import dev.nerzouille.koan.ui.landscape.RailDrawerState
import dev.nerzouille.koan.ui.landscape.SidebarShadow
import dev.nerzouille.koan.ui.landscape.SidebarState
import dev.nerzouille.koan.ui.landscape.SidebarTabActions
import dev.nerzouille.koan.ui.overview.SpacePager
import dev.nerzouille.koan.ui.settings.LandscapeLayoutRows
import dev.nerzouille.koan.ui.theme.SettingsTokens
import kotlinx.coroutines.delay
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** lab/landscape: the rail, a ✕ on its current tab, and the tab drawer. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w891dp-h411dp-land-xhdpi")
class RailGoldenTest {
    @get:Rule
    val compose = createComposeRule()

    private fun golden(name: String, looks: List<Look> = LightDark, content: @Composable () -> Unit) =
        compose.golden("rail-$name", looks, width = PHONE_HEIGHT, height = SHORT_HEIGHT, content = content)

    @Test
    fun rail() = golden("tabs", Look.entries) { Frame() }

    @Test
    fun armed() = golden("armed") { Frame(armed = true) }

    @Test
    fun drawer() = golden("drawer", Look.entries) { Frame(open = true) }

    @Test
    fun drawerRight() = golden("drawer-right", listOf(Look.Dark)) { Frame(open = true, side = SidebarSide.Right, cutout = 36.dp) }

    @Test
    fun setting() = compose.golden("rail-setting", LightDark, fontScales = FONT_SCALES) {
        Column(Modifier.padding(horizontal = SettingsTokens.Padding)) { LandscapeLayoutRows(LandscapeLayout.RailDrawer, on = true) {} }
    }

    @Composable
    private fun Frame(open: Boolean = false, armed: Boolean = false, side: SidebarSide = SidebarSide.Left, cutout: Dp = 0.dp) {
        val scope = rememberCoroutineScope()
        val spaces = Fakes.spaces()
        val current = spaces.first().stack.last().id
        val state = remember { SidebarState(scope).apply { place(side, cutout, cutout) } }
        val drawer = remember { RailDrawerState(scope) }
        LaunchedEffect(Unit) {
            state.restore(expanded = false, LandscapeLayout.RailDrawer)
            if (open) drawer.settle(true)
            // Tapped again and again: the picture is taken after its two seconds.
            while (armed) {
                state.armed = current
                delay(TAP_MS)
            }
        }
        val pager = remember { SpacePager(0, scope).apply { count = spaces.size } }
        val scrub = remember { SpaceScrub(scope) }
        Box(Modifier.fillMaxSize()) {
            LandscapeSidebar(
                state, spaces.first(), spaces, pager, scrub, activeId = current, host = "example.com",
                onOpen = {}, onNewTab = {}, onSearch = {}, onMore = {}, onSettings = {}, onTabs = {}, onCloseCurrent = {}, drawer = drawer,
            )
            SidebarShadow(state)
            RailDrawer(
                drawer, state, spaces.first(), spaces, pager, scrub, activeId = current,
                onOpen = {}, onNewTab = {}, onCloseCurrent = {}, tabActions = SidebarTabActions.None,
            )
        }
    }

    private companion object {
        const val TAP_MS = 10L
    }
}
