package dev.nerzouille.koan.screenshots

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import dev.nerzouille.koan.ui.bar.SpaceScrub
import dev.nerzouille.koan.ui.landscape.LandscapeSidebar
import dev.nerzouille.koan.ui.landscape.SidebarShadow
import dev.nerzouille.koan.ui.landscape.SidebarState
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

    @Composable
    private fun Frame(expanded: Boolean) {
        val scope = rememberCoroutineScope()
        val state = remember { SidebarState(scope, startExpanded = expanded) }
        val pager = remember { SpacePager(0, scope) }
        val spaces = Fakes.spaces()
        pager.count = spaces.size
        Box(Modifier.fillMaxSize()) {
            val page = Modifier.fillMaxSize().padding(start = state.pageInset).background(KoanTheme.colors.Card)
            Box(page, contentAlignment = Alignment.Center) {
                Text("example.com", color = KoanTheme.colors.TextSecondary)
            }
            LandscapeSidebar(
                state = state, space = spaces.first(), spaces = spaces, pager = pager, scrub = remember { SpaceScrub(scope) },
                activeId = "tab-12", host = "example.com",
                onOpen = {}, onNewTab = {}, onSearch = {}, onMore = {}, onCloseCurrent = {},
            )
            SidebarShadow(state)
        }
    }
}
