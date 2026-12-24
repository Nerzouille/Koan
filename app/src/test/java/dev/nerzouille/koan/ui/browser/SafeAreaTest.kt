package dev.nerzouille.koan.ui.browser

import android.content.Context
import android.graphics.Region
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import mozilla.components.browser.state.action.TabListAction
import mozilla.components.browser.state.state.createTab
import mozilla.components.browser.state.store.BrowserStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mozilla.geckoview.GeckoDisplay
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoView
import org.robolectric.RobolectricTestRunner
import org.robolectric.util.ReflectionHelpers
import org.robolectric.util.ReflectionHelpers.ClassParameter

/** The page hears of the camera hole in landscape, although Compose's holder never tells it. */
@RunWith(RobolectricTestRunner::class)
class SafeAreaTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private class Page(context: Context) : GeckoView(context) {
        var told = 0

        override fun gatherTransparentRegion(region: Region?): Boolean {
            told++
            return true
        }
    }

    private val store = BrowserStore()
    private lateinit var page: Page
    private var on by mutableStateOf(true)
    private var width by mutableStateOf(300.dp)

    private fun show() {
        compose.runOnUiThread { page = Page(compose.activity) }
        compose.setContent {
            SafeAreaRelay(page, store, on)
            AndroidView({ FrameLayout(it).apply { addView(page) } }, Modifier.size(width, 200.dp))
        }
        compose.waitForIdle()
    }

    private fun toldBy(change: () -> Unit): Int {
        val before = page.told
        compose.runOnUiThread(change)
        compose.waitForIdle()
        return page.told - before
    }

    @Test
    fun `told when it comes up, resizes, and when a tab comes up`() {
        show()
        assertTrue(page.told > 0)
        assertTrue("resized", toldBy { width = 250.dp } > 0)
        val tab = createTab("https://example.com", id = "a")
        assertTrue("new tab", toldBy { store.dispatch(TabListAction.AddTabAction(tab, select = true)) } > 0)
    }

    @Test
    fun `back in portrait it is told once, then left alone`() {
        show()
        assertEquals(1, toldBy { on = false })
        assertEquals(0, toldBy { width = 250.dp })
    }

    /** What [tellSafeArea] counts on, to be seen failing the day a GeckoView update changes it. */
    @Test
    fun `GeckoView passes the insets on from gatherTransparentRegion`() {
        var insets = 0
        class Display : GeckoDisplay(GeckoSession()) {
            override fun screenOriginChanged(left: Int, top: Int) = Unit
            override fun safeAreaInsetsChanged(top: Int, right: Int, bottom: Int, left: Int) {
                insets++
            }
        }
        compose.runOnUiThread {
            val gecko = GeckoView(compose.activity)
            compose.activity.setContentView(gecko)
            val holder = ReflectionHelpers.getField<Any>(gecko, "mDisplay")
            ReflectionHelpers.callInstanceMethod<Any>(holder, "acquire", ClassParameter.from(GeckoDisplay::class.java, Display()))
            insets = 0
            gecko.gatherTransparentRegion(Region())
        }
        assertEquals(1, insets)
    }
}
