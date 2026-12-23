package dev.nerzouille.koan.screenshots

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.nerzouille.koan.data.SidebarSide
import dev.nerzouille.koan.data.SidebarTint
import dev.nerzouille.koan.ui.bar.FindUi
import dev.nerzouille.koan.ui.bar.SpaceScrub
import dev.nerzouille.koan.ui.landscape.HeldTabCard
import dev.nerzouille.koan.ui.landscape.LandscapeSidebar
import dev.nerzouille.koan.ui.landscape.SidebarShadow
import dev.nerzouille.koan.ui.landscape.SidebarState
import dev.nerzouille.koan.ui.landscape.SidebarTabActions
import dev.nerzouille.koan.ui.landscape.TabAction
import dev.nerzouille.koan.ui.landscape.besideSidebar
import dev.nerzouille.koan.ui.overview.SpacePager
import dev.nerzouille.koan.ui.theme.KoanTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Landscape draft (Design lab `landscape`): the sidebar collapsed and expanded, beside a stand-in page. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w891dp-h411dp-land-xxhdpi")
class LandscapeGoldenTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun collapsed() = compose.golden("landscape-collapsed", Look.entries, width = PHONE_HEIGHT, height = PHONE_WIDTH) {
        Frame(expanded = false)
    }

    @Test
    fun expanded() = compose.golden("landscape-expanded", Look.entries, width = PHONE_HEIGHT, height = PHONE_WIDTH) {
        Frame(expanded = true)
    }

    /** The space's colour, always on. */
    @Test
    fun tinted() = compose.golden("landscape-tint", listOf(Look.Light, Look.Dark), width = PHONE_HEIGHT, height = PHONE_WIDTH) {
        Frame(expanded = true, tint = SidebarTint.Always)
    }

    /** A tab held and let go: its page and what can be done with it, in one card. */
    @Test
    fun held() = compose.golden("landscape-held", listOf(Look.Light, Look.Dark), width = PHONE_HEIGHT, height = PHONE_WIDTH) {
        Frame(expanded = true, held = true)
    }

    @Test
    fun tintedCutout() = compose.golden("landscape-tint-cutout", listOf(Look.Dark), width = PHONE_HEIGHT, height = PHONE_WIDTH) {
        Frame(expanded = false, cutout = 36.dp, tint = SidebarTint.Always)
    }

    /** The camera hole on the sidebar's side: the content clears it, the background doesn't move. */
    @Test
    fun cutout() = compose.golden("landscape-cutout", listOf(Look.Dark), width = PHONE_HEIGHT, height = PHONE_WIDTH) {
        Frame(expanded = false, cutout = 36.dp, all = true)
    }

    /** Settings › Sidebar side, on the right: the same panel against the other edge. */
    @Test
    fun right() = compose.golden("landscape-right", listOf(Look.Light, Look.Dark), width = PHONE_HEIGHT, height = PHONE_WIDTH) {
        Frame(expanded = true, held = true, side = SidebarSide.Right)
    }

    @Test
    fun rightCutout() = compose.golden("landscape-right-cutout", listOf(Look.Dark), width = PHONE_HEIGHT, height = PHONE_WIDTH) {
        Frame(expanded = false, cutout = 36.dp, tint = SidebarTint.Always, side = SidebarSide.Right)
    }

    /** Find in page, in the tools' place. */
    @Test
    fun find() = compose.golden("landscape-find", listOf(Look.Light, Look.Dark), width = PHONE_HEIGHT, height = PHONE_WIDTH) {
        Frame(expanded = true, tint = SidebarTint.Always, find = FindUi("moon", "2/14", {}, {}, {}))
    }

    /** While the keyboard is up: the panel's colour alone under the field. */
    @Test
    fun findTyping() = compose.golden("landscape-find-typing", listOf(Look.Light, Look.Dark), width = PHONE_HEIGHT, height = PHONE_WIDTH) {
        Frame(expanded = true, tint = SidebarTint.Always, find = FindUi("moon", "2/14", {}, {}, {}), keyboard = true)
    }

    @Composable
    private fun Frame(
        expanded: Boolean,
        cutout: Dp = 0.dp,
        all: Boolean = false,
        tint: SidebarTint = SidebarTint.OnSwitch,
        held: Boolean = false,
        side: SidebarSide = SidebarSide.Left,
        find: FindUi? = null,
        keyboard: Boolean = false,
    ) {
        val scope = rememberCoroutineScope()
        val state = remember {
            SidebarState(scope, startExpanded = expanded).also {
                it.place(side, holeLeft = cutout, holeRight = cutout)
            }
        }
        val pager = remember { SpacePager(0, scope) }
        // Few enough to show the current tab (the last one) and no edge line; [all]: a list that scrolls.
        val spaces = Fakes.spaces().map { if (all) it else it.copy(pinned = it.pinned.takeLast(1), stack = it.stack.takeLast(2)) }
        pager.count = spaces.size
        Box(Modifier.fillMaxSize()) {
            val page = Modifier.besideSidebar(state).background(KoanTheme.colors.Card)
            Box(page, contentAlignment = Alignment.Center) {
                Text("example.com", color = KoanTheme.colors.TextSecondary)
            }
            LandscapeSidebar(
                state = state, space = spaces.first(), spaces = spaces, pager = pager, scrub = remember { SpaceScrub(scope) },
                activeId = "tab-12", host = "example.com",
                onOpen = {}, onNewTab = {}, onSearch = {}, onMore = {}, onSettings = {}, onTabs = {}, onCloseCurrent = {},
                tint = tint, find = find, keyboard = keyboard,
            )
            SidebarShadow(state)
            if (held) {
                state.heldRowTop = with(LocalDensity.current) { 150.dp.toPx() }
                state.held = spaces.first().stack.first()
                val all = listOf(TabAction.Pin, TabAction.AddEssential, TabAction.Close)
                HeldTabCard(state, SidebarTabActions({ all }, { _, _ -> }, null, null))
            }
        }
    }
}
