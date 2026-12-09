package dev.nerzouille.koan.ui.browser

import android.app.Activity
import android.content.Context
import android.view.View
import android.widget.FrameLayout
import androidx.core.view.NestedScrollingChildHelper
import androidx.core.view.NestedScrollingParent3
import androidx.core.view.ViewCompat
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner

/**
 * The page's nested scroll reaches the view above the relay (Compose's holder, the dock), and what
 * that view consumes comes back to the page: GeckoView › SystemAutofillView › holder. With a plain
 * FrameLayout in the relay's place the holder drops every pre-scroll (the beta.2 dock bug).
 */
@RunWith(RobolectricTestRunner::class)
class NestedScrollRelayTest {
    private val context: Context = Robolectric.buildActivity(Activity::class.java).setup().get()

    /**
     * Stands for Compose's AndroidView holder: takes vertical scrolls, consumes [eat] px of each
     * pre-scroll, and, like Compose's (1.13), only while the view it hosts has nested scrolling on.
     */
    private class Holder(context: Context, private val eat: Int) : FrameLayout(context), NestedScrollingParent3 {
        val preScrolls = mutableListOf<Int>()
        val scrolls = mutableListOf<Int>()
        var flung = 0f
        var stopped = false
        override fun onStartNestedScroll(child: View, target: View, axes: Int, type: Int) = axes and ViewCompat.SCROLL_AXIS_VERTICAL != 0
        override fun onNestedScrollAccepted(child: View, target: View, axes: Int, type: Int) = Unit
        override fun onStopNestedScroll(target: View, type: Int) { stopped = true }
        override fun isNestedScrollingEnabled() = getChildAt(0)?.isNestedScrollingEnabled == true
        override fun onNestedPreScroll(target: View, dx: Int, dy: Int, consumed: IntArray, type: Int) {
            if (!isNestedScrollingEnabled) return
            preScrolls += dy
            consumed[1] = eat
        }
        override fun onNestedScroll(target: View, dxC: Int, dyC: Int, dxU: Int, dyU: Int, type: Int, consumed: IntArray) {
            if (isNestedScrollingEnabled) scrolls += dyU
        }
        override fun onNestedScroll(target: View, dxC: Int, dyC: Int, dxU: Int, dyU: Int, type: Int) {
            if (isNestedScrollingEnabled) scrolls += dyU
        }
        override fun onNestedPreFling(target: View, velocityX: Float, velocityY: Float): Boolean {
            flung = velocityY
            return false
        }
    }

    /** Stands for GeckoView: scrolls through the AndroidX child helper, as the engine view does. */
    private class Page(context: Context) : View(context) {
        val helper = NestedScrollingChildHelper(this).apply { isNestedScrollingEnabled = true }
    }

    private fun stack(eat: Int = 0): Triple<Holder, NestedScrollRelay, Page> {
        val holder = Holder(context, eat)
        val relay = NestedScrollRelay(context)
        val page = Page(context)
        relay.addView(page)
        holder.addView(relay)
        return Triple(holder, relay, page)
    }

    @Test
    fun `the page's scroll goes through to the holder`() {
        val (holder, _, page) = stack()
        assertTrue(page.helper.startNestedScroll(ViewCompat.SCROLL_AXIS_VERTICAL, ViewCompat.TYPE_TOUCH))
        page.helper.dispatchNestedPreScroll(0, 12, IntArray(2), null, ViewCompat.TYPE_TOUCH)
        page.helper.dispatchNestedScroll(0, 0, 0, 5, null, ViewCompat.TYPE_TOUCH)
        page.helper.dispatchNestedPreFling(0f, 900f)
        page.helper.stopNestedScroll(ViewCompat.TYPE_TOUCH)
        assertEquals(listOf(12), holder.preScrolls)
        assertEquals(listOf(5), holder.scrolls)
        assertEquals(900f, holder.flung)
        assertTrue(holder.stopped)
    }

    @Test
    fun `what the holder consumes comes back to the page`() {
        val (_, _, page) = stack(eat = 7)
        page.helper.startNestedScroll(ViewCompat.SCROLL_AXIS_VERTICAL, ViewCompat.TYPE_TOUCH)
        val consumed = IntArray(2)
        page.helper.dispatchNestedPreScroll(0, 12, consumed, null, ViewCompat.TYPE_TOUCH)
        assertArrayEquals(intArrayOf(0, 7), consumed)
    }

    @Test
    fun `the autofill view is a relay`() {
        assertTrue(NestedScrollRelay::class.java.isAssignableFrom(SystemAutofillView::class.java))
    }
}
