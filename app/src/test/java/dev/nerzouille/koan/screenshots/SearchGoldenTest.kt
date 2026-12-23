package dev.nerzouille.koan.screenshots

import androidx.compose.ui.test.junit4.createComposeRule
import dev.nerzouille.koan.search.Hit
import dev.nerzouille.koan.search.SearchEngine
import dev.nerzouille.koan.search.Shortcut
import dev.nerzouille.koan.search.Source
import dev.nerzouille.koan.search.rank
import dev.nerzouille.koan.ui.kit.rememberPresence
import dev.nerzouille.koan.ui.search.BehindSearch
import dev.nerzouille.koan.ui.search.CopiedLink
import dev.nerzouille.koan.ui.search.SearchActions
import dev.nerzouille.koan.ui.search.SearchBackdrop
import dev.nerzouille.koan.ui.search.SearchField
import dev.nerzouille.koan.ui.search.SearchSheet
import dev.nerzouille.koan.ui.search.SearchState
import dev.nerzouille.koan.ui.search.TabTarget
import dev.nerzouille.koan.ui.theme.Motion
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Golden images of the one search sheet every editing state shares (new page, the address bar on
 * a page, the overview's field): the empty field (recent tabs, a copied link), typed results of
 * every kind (tab, history, bookmark, the engine's suggestions), the "@" picker, and Private.
 * Pinned before the 2026-12-18 refactor so a merge that moves a pixel shows up.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = GOLDEN_SCREEN)
class SearchGoldenTest {
    @get:Rule
    val compose = createComposeRule()

    private val actions = SearchActions(open = {}, search = {}, pick = {}, cancel = {})
    private val now = 1_800_000_000_000L
    private val tab = Hit(
        "https://example.com/docs", "Example docs", Source.Tab, lastUsed = now - 60_000,
        payload = TabTarget(1, "t1", "Work", null),
    )
    private val tab2 = Hit(
        "https://example.org/news", "Example news", Source.Tab, lastUsed = now - 120_000,
        payload = TabTarget(0, "t2", "Phone", null),
    )
    private val visit = Hit("https://example.net/exams", "Exams at example.net", Source.History, visits = 4, lastUsed = now - 3_600_000)
    private val mark = Hit("https://example.edu/example-course", "Example course", Source.Bookmark, lastUsed = now - 86_400_000)

    private fun sheet(
        field: SearchField,
        state: SearchState,
        private: Boolean = false,
        copied: CopiedLink? = null,
    ) = @androidx.compose.runtime.Composable {
        SearchBackdrop(true, rememberPresence(true, Motion.SearchScrim), BehindSearch(null, toTop = false, shot = null))
        SearchSheet(
            open = true,
            field = field,
            search = state,
            engine = SearchEngine.DuckDuckGo,
            shortcuts = Shortcut.builtIns,
            currentSpace = 0,
            actions = actions,
            private = private,
            copied = copied,
        )
    }

    @Test
    fun emptyField() {
        val field = SearchField().apply { start("") }
        val state = SearchState().apply { recent = listOf(tab, tab2) }
        val copied = CopiedLink("https://example.com/copied", "example.com")
        compose.golden("search-empty", LightDark, height = PHONE_HEIGHT, content = sheet(field, state, copied = copied))
    }

    @Test
    fun typedResultsOfEveryKind() {
        val field = SearchField().apply { start(""); set("exa") }
        val state = SearchState().apply {
            results = rank("exa", listOf(tab, tab2), listOf(visit), listOf(mark), now = now)
            suggestions = listOf("example", "example sentences", "exam schedule")
            suggestionsFrom = "DuckDuckGo"
            suggestionsHome = "https://duckduckgo.com"
        }
        compose.golden("search-typed", LightDark, height = PHONE_HEIGHT, content = sheet(field, state))
    }

    @Test
    fun enginePicker() {
        val field = SearchField().apply { start(""); set("@") }
        compose.golden("search-picker", LightDark, height = PHONE_HEIGHT, content = sheet(field, SearchState()))
    }

    @Test
    fun privateTyped() {
        val field = SearchField().apply { start(""); set("exa") }
        val state = SearchState().apply { results = rank("exa", listOf(tab), emptyList(), listOf(mark), now = now) }
        compose.golden(
            "search-private", listOf(Look.PrivateLight, Look.PrivateDark), height = PHONE_HEIGHT,
            content = sheet(field, state, private = true),
        )
    }
}
