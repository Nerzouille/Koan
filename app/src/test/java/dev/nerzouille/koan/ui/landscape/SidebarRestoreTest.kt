package dev.nerzouille.koan.ui.landscape

import android.content.ComponentName
import android.content.Context
import android.content.pm.ActivityInfo
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import dev.nerzouille.koan.MainActivity
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The sidebar opens as it was left, and Koan may turn at all. */
@RunWith(RobolectricTestRunner::class)
class SidebarRestoreTest {
    @get:Rule
    val compose = createComposeRule()

    private val saved = mutableListOf<Boolean>()
    private lateinit var state: SidebarState

    private fun show() = compose.setContent {
        val scope = rememberCoroutineScope()
        state = remember { SidebarState(scope) { saved += it } }
    }

    @Test
    fun `left open, it is open at once, and that isn't a choice to save`() {
        show()
        runBlocking { state.restore(expanded = true) }
        assertTrue(state.expanded)
        assertEquals(1f, state.open, 0f)
        assertFalse(state.moving)
        assertTrue(saved.isEmpty())
    }

    @Test
    fun `a toggle is saved, and wins over a late restore`() {
        show()
        compose.runOnUiThread { state.toggle() }
        compose.waitForIdle()
        compose.runOnUiThread { state.toggle() }
        compose.waitForIdle()
        runBlocking { state.restore(expanded = true) }
        assertFalse(state.expanded)
        assertEquals(listOf(true, false), saved)
    }

    @Test
    fun `the phone turns Koan, unless its rotation is locked`() {
        val context: Context = ApplicationProvider.getApplicationContext()
        val info = context.packageManager.getActivityInfo(ComponentName(context, MainActivity::class.java), 0)
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_FULL_USER, info.screenOrientation)
    }

    /** Made again in landscape, the activity gets the status bar drawn over the sidebar (HyperOS), which takes the taps on its tools. */
    @Test
    fun `a new font size doesn't make the activity again`() {
        val context: Context = ApplicationProvider.getApplicationContext()
        val info = context.packageManager.getActivityInfo(ComponentName(context, MainActivity::class.java), 0)
        assertTrue(info.configChanges and ActivityInfo.CONFIG_FONT_SCALE != 0)
    }
}
