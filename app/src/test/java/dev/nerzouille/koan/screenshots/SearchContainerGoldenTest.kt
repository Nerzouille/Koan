package dev.nerzouille.koan.screenshots

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.test.junit4.createComposeRule
import dev.nerzouille.koan.search.Hit
import dev.nerzouille.koan.search.SearchEngine
import dev.nerzouille.koan.search.Shortcut
import dev.nerzouille.koan.search.Source
import dev.nerzouille.koan.search.rank
import dev.nerzouille.koan.ui.OverviewMotion
import dev.nerzouille.koan.ui.bar.AddressRow
import dev.nerzouille.koan.ui.bar.BarGestures
import dev.nerzouille.koan.ui.bar.KoanBar
import dev.nerzouille.koan.ui.bar.PageInfo
import dev.nerzouille.koan.ui.bar.SpaceScrub
import dev.nerzouille.koan.ui.bar.barZone
import dev.nerzouille.koan.ui.browser.TabSwipe
import dev.nerzouille.koan.ui.kit.rememberPresence
import dev.nerzouille.koan.ui.overview.SpacePager
import dev.nerzouille.koan.ui.search.BehindSearch
import dev.nerzouille.koan.ui.search.CopiedLink
import dev.nerzouille.koan.ui.search.SearchActions
import dev.nerzouille.koan.ui.search.SearchBackdrop
import dev.nerzouille.koan.ui.search.SearchField
import dev.nerzouille.koan.ui.search.SearchSheet
import dev.nerzouille.koan.ui.search.SearchState
import dev.nerzouille.koan.ui.search.TabTarget
import dev.nerzouille.koan.ui.search.searchResultsOpen
import dev.nerzouille.koan.ui.sheet.SheetState
import dev.nerzouille.koan.ui.start.StartPage
import dev.nerzouille.koan.ui.start.StartPageShot
import dev.nerzouille.koan.ui.theme.Motion
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Golden images of everything around the search field, state by state, as KoanRoot stacks it:
 * what is behind (the start page, a page, a new blank tab), the backdrop and the result cards
 * (SearchSheet), and the dock or the tray it becomes (KoanBar). The page is a striped stand-in,
 * also handed to the backdrop as the page's pixels; the start page gives its own copy. The test renderer draws no blur: a snapshot
 * shows sharp under the light scrim, which still tells it apart from the flat scrim. Nor does it
 * draw between frames, so the start page's own copy is never ready here: its images show the flat
 * scrim (the fallback), and StartPageShotTest checks the copy.
 * Whether the results show comes from the app's own rule ([searchResultsOpen]).
 * Pinned before the 2026-12-18 search-container change.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = GOLDEN_SCREEN)
class SearchContainerGoldenTest {
    @get:Rule
    val compose = createComposeRule()

    private val actions = SearchActions(open = {}, search = {}, pick = {}, cancel = {})
    private val now = 1_800_000_000_000L
    private val tab = Hit(
        "https://example.com/docs", "Example docs", Source.Tab, lastUsed = now - 60_000,
        payload = TabTarget(0, "t1", "Work", null),
    )
    private val tab2 = Hit(
        "https://example.org/news", "Example news", Source.Tab, lastUsed = now - 120_000,
        payload = TabTarget(1, "t2", "Reading", null),
    )
    private val mark = Hit("https://example.edu/example-course", "Example course", Source.Bookmark, lastUsed = now - 86_400_000)
    private val copied = CopiedLink("https://example.com/copied", "example.com")
    /** The tab under the start page (Continue). */
    private val last = Hit("https://example.net/article", "Example article", Source.Tab, payload = TabTarget(0, "t9", "Work", null))

    private fun typed() = SearchState().apply { results = rank("exa", listOf(tab, tab2), emptyList(), listOf(mark), now = now) }
    private fun empty() = SearchState().apply { recent = listOf(tab, tab2) }

    /** New page, the field focused, nothing typed. */
    @Test
    fun startPageEmpty() = compose.golden("container-start-empty", LightDark, height = PHONE_HEIGHT) {
        Container(Behind.StartPage, "", remember { empty() }, copied = copied)
    }

    /** Option A: a tap beside the results put the keyboard away; the start page is usable again. */
    @Test
    fun startPageKeyboardAway() = compose.golden("container-start-away", LightDark, height = PHONE_HEIGHT) {
        Container(Behind.StartPage, "", remember { empty() }, copied = copied, keyboardAway = true)
    }

    @Test
    fun startPageTyping() = compose.golden("container-start-typed", LightDark, height = PHONE_HEIGHT) {
        Container(Behind.StartPage, "exa", remember { typed() })
    }

    @Test
    fun page() = compose.golden("container-page", LightDark, height = PHONE_HEIGHT) {
        Container(Behind.Page, "exa", remember { typed() })
    }

    /** The overview's field: a new blank tab, nothing typed. */
    @Test
    fun overviewBlankTab() = compose.golden("container-overview-blank", LightDark, height = PHONE_HEIGHT) {
        Container(Behind.BlankTab, "", remember { empty() }, copied = copied)
    }

    @Test
    fun privatePage() = compose.golden("container-private", listOf(Look.PrivateLight, Look.PrivateDark), height = PHONE_HEIGHT) {
        Container(Behind.Page, "exa", remember { typed() }, private = true)
    }

    private enum class Behind { StartPage, Page, BlankTab }

    /** KoanRoot's order: what is behind, the sheet, the bar. */
    @Composable
    private fun Container(
        behind: Behind,
        /** What is typed once the field has started on the page's address (as a person would). */
        typed: String,
        state: SearchState,
        copied: CopiedLink? = null,
        private: Boolean = false,
        keyboardAway: Boolean = false,
    ) {
        val spaces = Fakes.spaces()
        val stripes = remember { stripes() }
        val startShot = remember { StartPageShot() }
        // Started before the sheet is composed, as KoanRoot does (openStartPage, the field's first edit).
        val field = remember { SearchField().apply { start(if (behind == Behind.Page) PAGE_URL else "") } }
        val start = behind == Behind.StartPage
        val sheetOpen = searchResultsOpen(editing = true, startPage = start, keyboardAway = field.keyboardAway)
        // Right after the field has started (AddressRow starts it on the page's address).
        Typing(field, typed, keyboardAway)
        Box(Modifier.fillMaxSize()) {
            when (behind) {
                Behind.StartPage -> StartPage(
                    open = true,
                    space = spaces[0],
                    bottom = barZone(overview = false),
                    onOpenTab = {},
                    onDismiss = {},
                    keyboardAway = field.keyboardAway,
                    shot = startShot,
                )
                Behind.Page -> Image(stripes.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
                Behind.BlankTab -> Unit
            }
            val grab = if (behind == Behind.Page) ({ stripes }) else null
            val picture = BehindSearch(grab, toTop = false, shot = if (start) startShot::take else null)
            SearchBackdrop(sheetOpen, rememberPresence(sheetOpen, Motion.SearchScrim), picture)
            SearchSheet(
                open = sheetOpen,
                field = field,
                search = state,
                engine = SearchEngine.DuckDuckGo,
                shortcuts = Shortcut.builtIns,
                currentSpace = 0,
                actions = actions,
                private = private,
                copied = copied,
                // KoanRoot: the start page's essentials and the tab it covers.
                essentials = spaces[0].essentials.takeIf { start }.orEmpty(),
                continueTab = last.takeIf { start },
            )
            Bar(field, page = behind == Behind.Page, tray = if (sheetOpen) 1f else 0f, Modifier.align(Alignment.BottomCenter))
        }
    }

    /**
     * What the person does once the field has started (AddressRow starts it on the page's address,
     * which also brings the keyboard back): types [typed], then taps beside the results ([away]).
     */
    @Composable
    private fun Typing(field: SearchField, typed: String, away: Boolean) {
        SideEffect { if (field.current && !field.edited && typed.isNotEmpty()) field.set(typed) }
        var tapped by remember { mutableStateOf(false) }
        SideEffect {
            if (away && field.current && !tapped) {
                tapped = true
                field.keyboardAway = true
            }
        }
    }

    @Composable
    private fun Bar(field: SearchField, page: Boolean, tray: Float, modifier: Modifier) {
        val scope = rememberCoroutineScope()
        val bar = remember {
            BarGestures(
                pager = SpacePager(0, scope),
                drawer = SheetState(scope, exponentialDecay()),
                overview = OverviewMotion(false),
                tabSwipe = TabSwipe(scope, MutableStateFlow(null)),
                scrub = SpaceScrub(scope),
            )
        }
        KoanBar(
            overviewOpen = false,
            overview = { 0f },
            bar = bar,
            loading = false,
            loadProgress = { 0f },
            dockHide = { 0f },
            dockAway = { false },
            drawerContent = { },
            switcher = { },
            address = { m ->
                AddressRow(
                    // The start page and a new blank tab have no address.
                    page = if (page) PageInfo(PAGE_URL, false, true, false) else PageInfo("", false, false, false),
                    tabCount = 5,
                    editing = true,
                    overviewOpen = false,
                    overview = { 0f },
                    onEditingChange = {}, onSubmit = {}, onSearchFromOverview = {}, onBack = {}, onTabs = {}, onMenu = {},
                    onHistory = {}, onRecentlyClosed = {}, onSettings = {}, onTabsMenu = {}, onBackMenu = {}, pillPressed = {},
                    modifier = m,
                    search = field,
                )
            },
            modifier = modifier,
            tray = { tray },
        )
    }

    /** A page stand-in, two colours in bands, at the golden screen's pixel size. */
    private fun stripes(): Bitmap {
        val b = Bitmap.createBitmap(PHONE_WIDTH * 2, PHONE_HEIGHT * 2, Bitmap.Config.ARGB_8888)
        val c = Canvas(b)
        val p = Paint()
        val band = 120
        for (y in 0 until b.height step band) {
            p.color = if ((y / band) % 2 == 0) 0xFF2255CC.toInt() else 0xFFEE8833.toInt()
            c.drawRect(0f, y.toFloat(), b.width.toFloat(), (y + band).toFloat(), p)
        }
        return b
    }
}

private const val PAGE_URL = "https://example.com/page"
