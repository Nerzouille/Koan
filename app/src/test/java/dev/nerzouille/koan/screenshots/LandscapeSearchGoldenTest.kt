package dev.nerzouille.koan.screenshots

import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import dev.nerzouille.koan.search.Hit
import dev.nerzouille.koan.search.SearchEngine
import dev.nerzouille.koan.search.Shortcut
import dev.nerzouille.koan.search.Source
import dev.nerzouille.koan.search.rank
import dev.nerzouille.koan.ui.bar.SpaceScrub
import dev.nerzouille.koan.ui.kit.rememberPresence
import dev.nerzouille.koan.ui.landscape.LandscapeSearch
import dev.nerzouille.koan.ui.landscape.LandscapeSidebar
import dev.nerzouille.koan.ui.landscape.SearchItemsInput
import dev.nerzouille.koan.ui.landscape.SidebarShadow
import dev.nerzouille.koan.ui.landscape.SidebarState
import dev.nerzouille.koan.ui.landscape.besideSidebar
import dev.nerzouille.koan.ui.overview.SpacePager
import dev.nerzouille.koan.ui.search.BehindSearch
import dev.nerzouille.koan.ui.search.SearchActions
import dev.nerzouille.koan.ui.search.SearchBackdrop
import dev.nerzouille.koan.ui.search.SearchField
import dev.nerzouille.koan.ui.search.SearchState
import dev.nerzouille.koan.ui.theme.BarTokens
import dev.nerzouille.koan.ui.theme.KoanTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Landscape search, landed: the field at the top, the row of cards under it, the sidebar gone. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w891dp-h411dp-land-xhdpi")
class LandscapeSearchGoldenTest {
    @get:Rule
    val compose = createComposeRule()

    private val now = 1_800_000_000_000L
    private val hits = listOf("docs" to "Example docs", "news" to "Example news", "course" to "Example course", "art" to "Example article")
        .mapIndexed { i, (path, title) -> Hit("https://example.com/$path", title, Source.Bookmark, lastUsed = now - i * 60_000) }

    @Test
    fun typed() = compose.golden("landscape-search", LightDark, width = PHONE_HEIGHT, height = PHONE_WIDTH) { Frame("exa") }

    /** Nothing typed: what Private search keeps is all there is to say. */
    @Test
    fun private() = compose.golden(
        "landscape-search-private", listOf(Look.PrivateLight, Look.PrivateDark), width = PHONE_HEIGHT, height = PHONE_WIDTH,
    ) { Frame("", private = true) }

    @Composable
    private fun Frame(typed: String, private: Boolean = false) {
        val scope = rememberCoroutineScope()
        val sidebar = remember { SidebarState(scope) }
        val pager = remember { SpacePager(0, scope) }
        val spaces = Fakes.spaces()
        pager.count = spaces.size
        val field = remember { SearchField() }
        val state = remember {
            SearchState().apply { if (typed.isNotEmpty()) results = rank(typed, emptyList(), emptyList(), hits, now = now) }
        }
        val shown = rememberPresence(true, BarTokens.SearchMorph)
        sidebar.search = { shown.progress }
        LaunchedEffect(Unit) { if (typed.isNotEmpty()) field.set(typed) }
        Box(Modifier.fillMaxSize()) {
            Box(Modifier.besideSidebar(sidebar).background(KoanTheme.colors.Card))
            SearchBackdrop(true, shown, BehindSearch({ page() }, toTop = true, shot = null))
            LandscapeSidebar(
                state = sidebar, space = spaces.first(), spaces = spaces, pager = pager, scrub = remember { SpaceScrub(scope) },
                activeId = null, host = "example.com",
                onOpen = {}, onNewTab = {}, onSearch = {}, onMore = {}, onSettings = {}, onTabs = {}, onCloseCurrent = {},
            )
            SidebarShadow(sidebar)
            LandscapeSearch(
                shown = shown, editing = true, open = true, address = "", sidebar = sidebar, field = field,
                input = SearchItemsInput(state, SearchEngine.DuckDuckGo, Shortcut.builtIns, copied = null, continueTab = null),
                actions = SearchActions(open = {}, search = {}, pick = {}, cancel = {}),
                onSubmit = {}, onCancel = {},
                private = private,
            )
        }
    }

    private fun page() = Bitmap.createBitmap(PHONE_HEIGHT, PHONE_WIDTH, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.GRAY) }
}
