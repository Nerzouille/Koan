package dev.nerzouille.koan.engine

import android.content.Context
import android.os.Looper
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import dev.nerzouille.koan.data.KoanDatabase
import dev.nerzouille.koan.data.LastPlace
import dev.nerzouille.koan.data.SpaceEntity
import dev.nerzouille.koan.data.SpacesRepository
import dev.nerzouille.koan.data.TabEntity
import dev.nerzouille.koan.data.TabOrigin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.job
import kotlinx.coroutines.runBlocking
import mozilla.components.browser.state.action.BrowserAction
import mozilla.components.browser.state.action.EngineAction
import mozilla.components.browser.state.action.TabListAction
import mozilla.components.browser.state.state.BrowserState
import mozilla.components.browser.state.state.createTab
import mozilla.components.browser.state.store.BrowserStore
import mozilla.components.feature.session.SessionUseCases
import mozilla.components.feature.tabs.TabsUseCases
import mozilla.components.lib.state.Middleware
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/** A tab that crashed Koan twice stays in the stack, but only the user's tap loads it. */
@RunWith(RobolectricTestRunner::class)
class HeldTabTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val database = Room.inMemoryDatabaseBuilder(context, KoanDatabase::class.java).allowMainThreadQueries().build()
    private val place = LastPlace(context)
    private val exits = mutableListOf<CrashLoop.Exit>()

    /** Tabs the engine was asked to load, past [HeldTabMiddleware]. */
    private val loaded = mutableListOf<String>()
    private lateinit var tabs: TabManager
    private lateinit var store: BrowserStore

    /** The database closes once nothing writes to it any more, or the failure lands in another test. */
    @After
    fun close() {
        scope.cancel()
        waitFor("the last writes") { scope.coroutineContext.job.isCompleted }
        database.close()
    }

    private fun row(id: String, order: Int) = TabEntity(
        id, spaceUuid = "s", url = "https://example.com/$id", title = id,
        order = order, lastAccessed = order.toLong(), origin = TabOrigin.LOCAL,
    )

    private fun waitFor(what: String, done: () -> Boolean) {
        repeat(200) {
            shadowOf(Looper.getMainLooper()).idle()
            if (done()) return
            Thread.sleep(20)
        }
        throw AssertionError("timed out: $what")
    }

    /** Koan starts with tabs a and b, on b, after [crashes] crashes there. */
    private fun launch(crashes: Int, prepare: () -> Unit = {}) {
        runBlocking {
            database.dao().upsertSpaces(listOf(SpaceEntity("s", "Space", "", emptyList(), order = 0)))
            database.dao().upsertTabs(listOf(row("a", 0), row("b", 1)))
            place.saveTab("b")
            place.saveCrashes(CrashLoop.Record("b", crashes - 1, seenAt = 1))
        }
        prepare()
        exits += CrashLoop.Exit(2, crash = true)
        val recorder: Middleware<BrowserState, BrowserAction> = { _, next, action ->
            if (action is EngineAction.CreateEngineSessionAction) loaded += action.tabId else next(action)
        }
        store = BrowserStore(middleware = listOf(HeldTabMiddleware { tabs.held }, recorder))
        val repository = SpacesRepository(database.dao(), scope)
        tabs = TabManager(
            store, TabsUseCases(store), SessionUseCases(store), database.dao(), repository.spaces, place, null, scope,
            readState = { error("not read here") }, crashLoop = CrashLoop(place) { exits },
        )
        tabs.start {
            // As SessionStorage does: the last tab comes back selected.
            listOf("a", "b").forEach {
                store.dispatch(TabListAction.AddTabAction(createTab("https://example.com/$it", id = it), select = it == "b"))
            }
            null
        }
        waitFor("start") { tabs.started.value }
        viewAsksForSelected()
    }

    /** What the page view does for the selected tab when it has no session. */
    private fun viewAsksForSelected() {
        store.state.selectedTabId?.let { store.dispatch(EngineAction.CreateEngineSessionAction(it)) }
        shadowOf(Looper.getMainLooper()).idle()
    }

    @Test
    fun `one crash, the tab reopens`() {
        launch(crashes = 1)
        assertNull(tabs.held)
        assertEquals("b", tabs.current.value)
        assertTrue("b" in loaded)
    }

    @Test
    fun `two crashes, the tab waits for a tap`() {
        launch(crashes = 2)
        assertEquals("b", tabs.held)
        assertNull(tabs.current.value)
        assertEquals(emptyList<String>(), loaded)
        assertEquals(TabManager.HELD_NOTICE, runBlocking { tabs.notices.first() })

        tabs.open(row("b", 1), captureLeaving = false)
        waitFor("opened") { tabs.current.value == "b" }
        assertNull(tabs.held)
        assertEquals(listOf("b"), loaded)
    }

    @Test
    fun `closing the card in front doesn't load it`() {
        launch(crashes = 2)
        tabs.open(row("a", 0), captureLeaving = false)
        waitFor("a opened") { tabs.current.value == "a" }
        tabs.close(listOf("a"), listOf(row("a", 0)))
        waitFor("a closed") { store.state.tabs.none { it.id == "a" } }
        assertEquals("b", store.state.selectedTabId)
        viewAsksForSelected()
        assertTrue("b" !in loaded)
    }

    @Test
    fun `closing the tab forgets its crashes`() {
        launch(crashes = 2)
        tabs.close(listOf("b"), listOf(row("b", 1)))
        waitFor("forgotten") { runBlocking { place.crashes() }?.count == 0 }
        assertNull(tabs.held)
    }

    @Test
    fun `a migration that renames the tab doesn't let it go`() {
        launch(crashes = 2) {
            runBlocking { database.dao().upsertTabs(listOf(row("b2", 2))) }
            database.openHelper.writableDatabase.execSQL("INSERT INTO tab_renames (oldId, newId) VALUES ('b', 'b2')")
        }
        assertEquals("b2", tabs.held)
        assertNull(tabs.current.value)
        assertEquals(emptyList<String>(), loaded)
        assertEquals("b2", runBlocking { place.crashes() }?.tabId)
    }
}
