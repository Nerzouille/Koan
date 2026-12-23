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
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.nerzouille.koan.ui.bar.SpaceScrub
import dev.nerzouille.koan.ui.landscape.LandscapeSidebar
import dev.nerzouille.koan.ui.landscape.besideSidebar
import dev.nerzouille.koan.ui.landscape.SidebarLook
import dev.nerzouille.koan.ui.landscape.SidebarShadow
import dev.nerzouille.koan.ui.landscape.SidebarState
import dev.nerzouille.koan.ui.landscape.SpaceTint
import dev.nerzouille.koan.ui.overview.SpacePager
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.SidebarDensity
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

    /** The space's colour, always on, at the lab's default icon size. */
    @Test
    fun tinted() = compose.golden("landscape-tint", listOf(Look.Light, Look.Dark), width = PHONE_HEIGHT, height = PHONE_WIDTH) {
        Frame(expanded = true, look = SidebarLook(SpaceTint.Always, SidebarDensity.Medium))
    }

    @Test
    fun medium() = compose.golden("landscape-medium", listOf(Look.Dark), width = PHONE_HEIGHT, height = PHONE_WIDTH) {
        Frame(expanded = false, cutout = 36.dp, look = SidebarLook(SpaceTint.Always, SidebarDensity.Medium))
    }

    /** The camera hole on the sidebar's side: the content clears it, the background doesn't move. */
    @Test
    fun cutout() = compose.golden("landscape-cutout", listOf(Look.Dark), width = PHONE_HEIGHT, height = PHONE_WIDTH) {
        Frame(expanded = false, cutout = 36.dp, all = true)
    }

    private val plain = SidebarLook(SpaceTint.Off, SidebarDensity.Current)

    @Composable
    private fun Frame(expanded: Boolean, cutout: Dp = 0.dp, all: Boolean = false, look: SidebarLook = plain) {
        val scope = rememberCoroutineScope()
        val state = remember {
            SidebarState(scope, startExpanded = expanded).also {
                it.cutout = cutout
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
                onOpen = {}, onNewTab = {}, onSearch = {}, onMore = {}, onCloseCurrent = {}, look = look,
            )
            SidebarShadow(state)
        }
    }
}
