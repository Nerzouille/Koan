package dev.nerzouille.koan.engine

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import mozilla.components.browser.state.action.ContentAction
import mozilla.components.browser.state.state.BrowserState
import mozilla.components.browser.state.state.createTab
import mozilla.components.browser.state.store.BrowserStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** "Site not found" is on screen; the second lookup's answer comes in later. */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class NameCheckTest {
    private val url = "https://example.com/page"
    private val store = BrowserStore(BrowserState(tabs = listOf(createTab(url, id = "tab1"))))
    private val tabs = ErrorTabs(store).also { it.shown["tab1"] = ErrorTabs.Shown(ErrorKind.NotFound, url, 0) }
    private val answer = CompletableDeferred<Boolean>()
    private val loads = mutableListOf<Pair<String, Boolean>>()

    private fun TestScope.check() =
        NameCheck(store, InternetCheck { answer.await() }, backgroundScope, tabs, StandIns(newToken = { "token" })) { _, page, replace ->
            loads += page to replace
        }.checkNotFound("tab1", url)

    private fun kind() = tabs.shown.getValue("tab1").kind

    @Test
    fun `the page never waits for the answer, and stays when the other name is found`() = runTest {
        check()
        assertTrue(tabs.waiting.value.isEmpty())
        answer.complete(true)
        advanceTimeBy(10_000)
        assertEquals(ErrorKind.NotFound, kind())
        assertTrue(loads.isEmpty())
    }

    @Test
    fun `the other name fails too - can't reach the internet takes its place`() = runTest {
        check()
        answer.complete(false)
        advanceTimeBy(1_000)
        assertEquals(ErrorKind.NoInternet, kind())
        // In place of the error page, not a second history entry; Try again still loads the site.
        assertTrue(loads.single().second)
        assertEquals(url, tabs.shown.getValue("tab1").url)
    }

    @Test
    fun `no answer at all counts as a failure`() = runTest {
        check()
        advanceTimeBy(InternetCheck.CHECK_MS - 100)
        assertEquals(ErrorKind.NotFound, kind())
        advanceTimeBy(1_000)
        assertEquals(ErrorKind.NoInternet, kind())
    }

    @Test
    fun `a try again on its way is never cut`() = runTest {
        check()
        store.dispatch(ContentAction.UpdateLoadingStateAction("tab1", true))
        answer.complete(false)
        advanceTimeBy(5_000)
        assertTrue(loads.isEmpty())
        // It went well: the error state is gone by the time the load ends.
        tabs.shown.remove("tab1")
        store.dispatch(ContentAction.UpdateLoadingStateAction("tab1", false))
        advanceTimeBy(5_000)
        assertTrue(loads.isEmpty())
    }
}
