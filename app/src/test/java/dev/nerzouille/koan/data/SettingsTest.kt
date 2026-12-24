package dev.nerzouille.koan.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import java.io.File
import java.nio.file.Files
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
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

/**
 * Settings on a real DataStore file. Koan has no DataStore migrations (no SharedPreferences
 * import, no schema key): what matters is that the defaults that protect the owner's data hold on
 * a new or reset file, and that what is written is read back after a restart.
 */
class SettingsTest {
    private val dir: File = Files.createTempDirectory("koan-settings").toFile()
    private val file = File(dir, "settings.preferences_pb")
    private val scopes = mutableListOf<CoroutineScope>()

    /** A fresh store on [file], as a new process would open it. */
    private fun open(): Settings {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO).also { scopes += it }
        return Settings(
            PreferenceDataStoreFactory.create(
                corruptionHandler = SafeStores.resetOnCorruption("settings"),
                scope = scope,
                produceFile = { file },
            ),
        )
    }

    /** Closes the previous store (only one may own a file at a time). */
    private fun restart(): Settings {
        scopes.forEach { it.cancel() }
        scopes.clear()
        Thread.sleep(50)
        return open()
    }

    /** Writes raw preferences, as an older build left them, then closes that store. */
    private fun older(write: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) = runBlocking {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val store = PreferenceDataStoreFactory.create(scope = scope, produceFile = { file })
        store.edit { write(it) }
        scope.cancel()
        Thread.sleep(50)
    }

    @Test
    fun statusBarShownByDefault() = runBlocking {
        assertEquals(StatusBarMode.Shown, open().statusBarMode.first())
    }

    @Test
    fun droppedHideModeBecomesHideOnScroll() = runBlocking {
        older { it[stringPreferencesKey("status_bar_mode")] = "Hidden" }
        assertEquals(StatusBarMode.Scroll, open().statusBarMode.first())
    }

    @Test
    fun oldHideSwitchBecomesHideOnScroll() = runBlocking {
        older { it[booleanPreferencesKey("hide_status_bar")] = true }
        assertEquals(StatusBarMode.Scroll, open().statusBarMode.first())
    }

    @Test
    fun savedModeWinsOverTheOldSwitch() = runBlocking {
        older { it[booleanPreferencesKey("hide_status_bar")] = true }
        open().setStatusBarMode(StatusBarMode.Shown)
        assertEquals(StatusBarMode.Shown, restart().statusBarMode.first())
        restart().setStatusBarMode(StatusBarMode.Scroll)
        assertEquals(StatusBarMode.Scroll, restart().statusBarMode.first())
    }

    @After
    fun cleanUp() {
        scopes.forEach { it.cancel() }
        dir.deleteRecursively()
    }

    @Test
    fun safetyDefaultsOnANewFile() = runBlocking {
        val s = open()
        assertFalse("never write Zen spaces by default (rule 4)", s.writeBackEnabled.first())
        assertEquals(SyncBackChoice(passwords = false, history = false), s.syncBack.first())
        assertFalse(s.syncBackPasswordEdits.first())
        assertTrue("Private locks by default", s.privateLock.first())
        assertFalse("no screenshots of private tabs by default", s.privateScreenshots.first())
        assertFalse(s.devFlagSecureOff.first())
        assertNull("no tour seen: the tour shows", s.tourSeen())
        assertEquals(ThemeMode.System, s.themeMode.first())
    }

    @Test
    fun theSameDefaultsAfterACorruptedFile() = runBlocking {
        file.writeBytes(byteArrayOf(0x0a, 0x7f, 0x13, 0x37))
        val s = open()
        assertFalse(s.writeBackEnabled.first())
        assertEquals(SyncBackChoice(), s.syncBack.first())
        assertTrue(s.privateLock.first())
    }

    @Test
    fun valuesSurviveARestart() = runBlocking {
        val s = open()
        s.setSyncBack(SyncBackChoice(passwords = true, history = false))
        s.setSyncBackPasswordEdits(true)
        s.setPrivateLock(false)
        s.setTourSeen("0.4")
        s.setThemeMode(ThemeMode.Dark)

        val again = restart()
        assertEquals(SyncBackChoice(passwords = true, history = false), again.syncBack.first())
        assertTrue(again.syncBackPasswordEdits.first())
        assertFalse(again.privateLock.first())
        assertEquals("0.4", again.tourSeen())
        assertEquals(ThemeMode.Dark, again.themeMode.first())
        assertFalse(again.writeBackEnabled.first())
    }

    @Test
    fun separateEssentialsFollowsZenWhileZenSaysAndThePhoneOtherwise() = runBlocking {
        val settings = open()
        assertFalse("off by default, like Zen", settings.separateEssentialsInEffect.first())
        settings.setSeparateEssentials(true)
        assertTrue(settings.separateEssentialsInEffect.first())
        settings.setZenSeparateEssentials(false)
        assertFalse("Zen's value wins", settings.separateEssentialsInEffect.first())
        settings.setZenSeparateEssentials(null)
        val again = restart()
        assertNull(again.zenSeparateEssentials.first())
        assertTrue("the phone's own choice is back once Zen says nothing", again.separateEssentialsInEffect.first())
    }

    @Test
    fun `the sidebar is on the left until a side is picked, and the pick is kept`() = runBlocking {
        val settings = open()
        assertEquals(SidebarSide.Left, settings.sidebarSide.first())
        settings.setSidebarSide(SidebarSide.AwayFromCamera)
        assertEquals(SidebarSide.AwayFromCamera, restart().sidebarSide.first())
    }

    @Test
    fun `the landscape layout is the released one until another is picked`() = runBlocking {
        val settings = open()
        assertEquals(LandscapeLayout.Expanded, settings.landscapeLayout.first())
        settings.setLandscapeLayout(LandscapeLayout.RailDrawer)
        assertEquals(LandscapeLayout.RailDrawer, restart().landscapeLayout.first())
    }

    @Test
    fun `the sidebar's colour shows on a change of space until Always is picked`() = runBlocking {
        val settings = open()
        assertEquals(SidebarTint.OnSwitch, settings.sidebarTint.first())
        settings.setSidebarTint(SidebarTint.Always)
        assertEquals(SidebarTint.Always, restart().sidebarTint.first())
    }

    @Test
    fun `opposite the camera, the sidebar changes sides with it`() {
        assertTrue(SidebarSide.AwayFromCamera.onRight(holeLeft = 36f, holeRight = 0f))
        assertFalse(SidebarSide.AwayFromCamera.onRight(holeLeft = 0f, holeRight = 36f))
        assertFalse("no hole on either side", SidebarSide.AwayFromCamera.onRight(0f, 0f))
        assertTrue(SidebarSide.Right.onRight(holeLeft = 0f, holeRight = 36f))
        assertFalse(SidebarSide.Left.onRight(holeLeft = 36f, holeRight = 0f))
    }

    @Test
    fun `the landscape sidebar comes back as it was left`() = runBlocking {
        val settings = open()
        assertFalse(settings.sidebarExpanded.first())
        settings.setSidebarExpanded(true)
        assertTrue(restart().sidebarExpanded.first())
    }
}
