package dev.nerzouille.koan.update

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import dev.nerzouille.koan.data.SafeStores
import dev.nerzouille.koan.data.Settings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

class UpdateRulesTest {
    private val day = UpdateRules.DAY_MS
    private val url = "https://github.com/Nerzouille/Koan/releases/tag/v1.0.0-beta.3"

    @Test fun `the daily check runs once a day at most`() {
        assertTrue(UpdateRules.due(enabled = true, obtainium = false, nowMs = 5 * day, lastCheckMs = 0L))
        assertFalse(UpdateRules.due(true, false, nowMs = 5 * day, lastCheckMs = 5 * day - day + 1))
        assertTrue(UpdateRules.due(true, false, nowMs = 5 * day, lastCheckMs = 4 * day))
        // The clock went back: check rather than wait for days.
        assertTrue(UpdateRules.due(true, false, nowMs = 3 * day, lastCheckMs = 4 * day))
    }

    @Test fun `switched off or installed by Obtainium, never`() {
        assertFalse(UpdateRules.due(enabled = false, obtainium = false, nowMs = 5 * day, lastCheckMs = 0L))
        assertFalse(UpdateRules.due(enabled = true, obtainium = true, nowMs = 5 * day, lastCheckMs = 0L))
        assertTrue("dev.imranr.obtainium" in UpdateRules.OBTAINIUM)
        assertTrue("dev.imranr.obtainium.fdroid" in UpdateRules.OBTAINIUM)
    }

    @Test fun `a check is remembered, a failed one counts as the day's check`() {
        val found = UpdateRules.record(UpdateMemory(), UpdateStatus.Available("1.0.0-beta.3", url), 10L)
        assertEquals(UpdateMemory(10L, "1.0.0-beta.3", url), found)
        assertEquals(UpdateMemory(20L), UpdateRules.record(found, UpdateStatus.UpToDate, 20L))
        assertEquals(found.copy(lastCheckMs = 30L), UpdateRules.record(found, UpdateStatus.Failed, 30L))
    }

    @Test fun `the card shows a newer version once, until a newer one`() {
        val memory = UpdateMemory(1L, "1.0.0-beta.3", url)
        assertEquals("1.0.0-beta.3", UpdateRules.card("1.0.0-beta.2", memory)?.version)
        assertNull(UpdateRules.card("1.0.0-beta.2", memory.copy(dismissed = "1.0.0-beta.3")))
        val beta4 = memory.copy(found = "1.0.0-beta.4", dismissed = "1.0.0-beta.3")
        assertEquals("1.0.0-beta.4", UpdateRules.card("1.0.0-beta.2", beta4)?.version)
        // Already updated to it, or past it.
        assertNull(UpdateRules.card("1.0.0-beta.3", memory))
        assertNull(UpdateRules.card("1.0.0", memory))
    }

    @Test fun `pre-releases only for someone on a pre-release`() {
        val beta = UpdateMemory(1L, "1.1.0-beta.1", url)
        assertNull(UpdateRules.card("1.0.0", beta))
        assertEquals("1.1.0-beta.1", UpdateRules.card("1.0.0-rc.1", beta)?.version)
        assertEquals("1.1.0", UpdateRules.card("1.0.0", beta.copy(found = "1.1.0"))?.version)
        // The feed rule, from the check itself (UpdateCheck.status).
        val feed = """<a href="/Nerzouille/Koan/releases/tag/v1.1.0-beta.1"/><a href="/Nerzouille/Koan/releases/tag/v1.0.0"/>"""
        assertEquals(UpdateStatus.UpToDate, UpdateCheck.status("1.0.0", feed))
        assertEquals("1.1.0-beta.1", (UpdateCheck.status("1.0.0-beta.2", feed) as UpdateStatus.Available).version)
    }

    @Test fun `the Settings row stays until updated, the strip goes once dismissed`() {
        val memory = UpdateMemory(1L, "1.0.0-beta.3", url, dismissed = "1.0.0-beta.3")
        assertNull(UpdateRules.card("1.0.0-beta.2", memory))
        assertEquals("1.0.0-beta.3", UpdateRules.available("1.0.0-beta.2", memory)?.version)
        assertNull(UpdateRules.available("1.0.0-beta.3", memory)) // updated
        // Switched off or installed by Obtainium: no row, no strip.
        assertNull(UpdateRules.available("1.0.0-beta.2", memory, enabled = false))
        assertNull(UpdateRules.available("1.0.0-beta.2", memory, obtainium = true))
        assertNull(UpdateRules.card("1.0.0-beta.2", memory.copy(dismissed = null), obtainium = true))
    }

    @Test fun `the gear's dot until Settings is opened for that version`() {
        val beta3 = UpdateStatus.Available("1.0.0-beta.3", url)
        assertTrue(UpdateRules.dot(beta3, UpdateMemory()))
        assertFalse(UpdateRules.dot(beta3, UpdateMemory(settingsSeen = "1.0.0-beta.3")))
        assertTrue(UpdateRules.dot(UpdateStatus.Available("1.0.0-beta.4", url), UpdateMemory(settingsSeen = "1.0.0-beta.3")))
        assertFalse(UpdateRules.dot(null, UpdateMemory()))
    }

    @Test fun `the debug card is the version just after this one`() {
        assertEquals("1.0.0-beta.3", UpdateRules.nextAfter("1.0.0-beta.2"))
        assertEquals("1.0.1", UpdateRules.nextAfter("1.0.0"))
    }
}

/** The reminder over launches, on a real DataStore file (one store open at a time, as in a process). */
class UpdateReminderTest {
    private val dir: File = Files.createTempDirectory("koan-update").toFile()
    private val file = File(dir, "settings.preferences_pb")
    private var storeScope: CoroutineScope? = null
    private var workScope: CoroutineScope? = null
    private val url = "https://github.com/Nerzouille/Koan/releases/tag/v1.0.0-beta.3"
    private var now = 100 * UpdateRules.DAY_MS
    private var checks = 0
    private var answer: UpdateStatus = UpdateStatus.Available("1.0.0-beta.3", url)

    /** A cold start: a fresh store on [file] and a reminder that has run [UpdateReminder.start]. */
    private fun launch(obtainium: Boolean = false, enabled: Boolean? = null): UpdateReminder = runBlocking {
        workScope?.cancel()
        storeScope?.cancel()
        Thread.sleep(50)
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO).also { storeScope = it }
        val store = PreferenceDataStoreFactory.create(SafeStores.resetOnCorruption("settings"), scope = scope, produceFile = { file })
        val settings = Settings(store)
        enabled?.let { settings.setUpdateCheck(it) }
        val work = CoroutineScope(Job() + Dispatchers.IO).also { workScope = it }
        val reminder = UpdateReminder(settings, work, "1.0.0-beta.2", { obtainium }, check = { checks++; answer }, clock = { now })
        reminder.start()
        reminder.ready.await()
        reminder
    }

    @After fun tearDown() {
        workScope?.cancel()
        storeScope?.cancel()
        dir.deleteRecursively()
    }

    @Test fun `the day's check shows what it finds in the same session, once per version`() = runBlocking {
        val first = launch()
        assertEquals("1.0.0-beta.3", first.card.value?.version) // found now, shown now
        assertEquals(1, checks)
        val second = launch()
        assertEquals("1.0.0-beta.3", second.card.value?.version) // not dismissed: still offered
        assertEquals(1, checks) // same day: no second check
        second.dismiss()
        assertNull(second.card.value)
        Thread.sleep(100)
        assertNull(launch().card.value) // Later is for good
        now += UpdateRules.DAY_MS
        assertNull(launch().card.value) // the day's check finds beta.3 again: still dismissed
        assertEquals(2, checks)
        now += UpdateRules.DAY_MS
        answer = UpdateStatus.Available("1.0.0-beta.4", url)
        assertEquals("1.0.0-beta.4", launch().card.value?.version) // a newer version shows at once
        assertEquals(3, checks)
    }

    @Test fun `the row outlives the strip, the dot goes once Settings is opened`() = runBlocking {
        val first = launch()
        assertEquals("1.0.0-beta.3", first.card.value?.version)
        assertEquals("1.0.0-beta.3", first.available.first { it != null }?.version)
        assertTrue(first.dot.first { it })
        first.dismiss()
        first.settingsOpened()
        assertFalse(first.dot.first { !it })
        Thread.sleep(100)
        val second = launch()
        assertNull(second.card.value)
        assertEquals("1.0.0-beta.3", second.available.first { it != null }?.version) // until updated
        Thread.sleep(100)
        assertFalse(second.dot.value)
    }

    @Test fun `debug shows the strip, the row and the dot, and saves nothing`() = runBlocking {
        answer = UpdateStatus.UpToDate
        val r = launch()
        r.fakeNewer()
        assertEquals("1.0.0-beta.3", r.card.value?.version)
        assertEquals("1.0.0-beta.3", r.available.first { it != null }?.version)
        assertTrue(r.dot.first { it })
        r.settingsOpened()
        assertFalse(r.dot.first { !it })
        r.dismiss()
        Thread.sleep(100)
        val next = launch()
        assertNull(next.card.value)
        Thread.sleep(100)
        assertNull(next.available.value)
    }

    @Test fun `a check that finds nothing newer shows nothing`() {
        answer = UpdateStatus.UpToDate
        assertNull(launch().card.value)
        answer = UpdateStatus.Failed
        now += UpdateRules.DAY_MS
        assertNull(launch().card.value)
        assertEquals(2, checks)
    }

    @Test fun `no check when switched off or installed by Obtainium`() {
        launch(obtainium = true)
        assertEquals(0, checks)
        launch(enabled = false)
        assertEquals(0, checks)
        launch(enabled = true)
        assertEquals(1, checks)
    }
}
