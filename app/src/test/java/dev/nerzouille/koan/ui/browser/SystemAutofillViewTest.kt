package dev.nerzouille.koan.ui.browser

import android.app.Activity
import android.graphics.Rect
import android.view.View
import mozilla.components.browser.engine.gecko.GeckoEngineSession
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.mozilla.gecko.GeckoAppShell
import org.mozilla.geckoview.Autofill
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoView
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.util.ReflectionHelpers
import org.robolectric.util.ReflectionHelpers.ClassParameter

@RunWith(RobolectricTestRunner::class)
class SystemAutofillViewTest {
    private val activity = Robolectric.buildActivity(Activity::class.java).setup()
    private val view = SystemAutofillView(activity.get())
    private val gecko = view.engineView.getChildAt(0) as GeckoView
    init {
        GeckoAppShell.setApplicationContext(activity.get().applicationContext)
    }
    private val regular = GeckoEngineSession(runtime, privateMode = false, openGeckoSession = false)
    private val privateTab = GeckoEngineSession(runtime, privateMode = true, openGeckoSession = false)

    @After fun close() {
        view.release()
        regular.close()
        privateTab.close()
        activity.close()
    }

    @Test fun aRegularTabGetsAutofillAndKoanKeepsTheSavePrompt() {
        view.render(regular)
        assertTrue(gecko.autofillEnabled)
        assertEquals(View.IMPORTANT_FOR_AUTOFILL_AUTO, view.importantForAutofill)
        assertTrue(gecko.session!!.autofillDelegate is KoanSavesLogins)
    }

    @Test fun movingBetweenPrivateAndRegularTabsUpdatesTheReusedView() {
        view.render(regular)
        val regularGecko = gecko.session!!
        assertTrue(gecko.autofillEnabled)

        view.render(privateTab)
        val privateGecko = gecko.session!!
        assertBlocked(privateGecko)
        assertNull(regularGecko.autofillDelegate)

        view.render(regular)
        assertTrue(gecko.autofillEnabled)
        assertTrue(regularGecko.autofillDelegate is KoanSavesLogins)
        assertNull(privateGecko.autofillDelegate)
    }

    @Test fun releasingTheViewClosesTheAutofillBoundaryUntilARender() {
        view.render(regular)
        val regularGecko = gecko.session!!
        view.release()
        assertFalse(gecko.autofillEnabled)
        assertEquals(View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS, view.importantForAutofill)
        assertNull(regularGecko.autofillDelegate)

        view.render(regular)
        assertTrue(gecko.autofillEnabled)
    }

    @Test fun aSentFormCancelsInsteadOfCommittingAndTheRestReachesGeckoView() {
        val calls = mutableListOf<String>()
        val geckoDelegate = object : Autofill.Delegate {
            override fun onSessionStart(session: GeckoSession) { calls += "start" }
            override fun onSessionCommit(session: GeckoSession, node: Autofill.Node, data: Autofill.NodeData) { calls += "commit" }
            override fun onSessionCancel(session: GeckoSession) { calls += "gecko cancel" }
            override fun onNodeAdd(session: GeckoSession, node: Autofill.Node, data: Autofill.NodeData) { calls += "add" }
            override fun onNodeRemove(session: GeckoSession, node: Autofill.Node, data: Autofill.NodeData) { calls += "remove" }
            override fun onNodeUpdate(session: GeckoSession, node: Autofill.Node, data: Autofill.NodeData) { calls += "update" }
            override fun onNodeFocus(session: GeckoSession, node: Autofill.Node, data: Autofill.NodeData) { calls += "focus" }
            override fun onNodeBlur(session: GeckoSession, node: Autofill.Node, data: Autofill.NodeData) { calls += "blur" }
        }
        val delegate = KoanSavesLogins(geckoDelegate) { calls += "cancel" }
        view.render(regular)
        val session = gecko.session!!
        delegate.onSessionStart(session)
        // GeckoView's node classes have no public constructor.
        val node = ReflectionHelpers.callConstructor(
            Autofill.Node::class.java,
            ClassParameter.from(Rect::class.java, Rect()),
            ClassParameter.from(String::class.java, "example.com"),
        )
        val data = ReflectionHelpers.callConstructor(
            Autofill.NodeData::class.java,
            ClassParameter.from(Int::class.javaPrimitiveType, 1),
            ClassParameter.from(Autofill.Node::class.java, node),
        )
        delegate.onNodeAdd(session, node, data)
        delegate.onNodeFocus(session, node, data)
        delegate.onNodeUpdate(session, node, data)
        delegate.onNodeBlur(session, node, data)
        delegate.onNodeRemove(session, node, data)
        delegate.onSessionCommit(session, node, data)
        delegate.onSessionCancel(session)
        assertEquals(listOf("start", "add", "focus", "update", "blur", "remove", "cancel", "gecko cancel"), calls)
    }

    private fun assertBlocked(session: GeckoSession) {
        assertFalse(gecko.autofillEnabled)
        assertEquals(View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS, view.importantForAutofill)
        assertNull(session.autofillDelegate)
    }

    private companion object {
        // The view can attach unopened sessions without starting the native engine.
        val runtime: GeckoRuntime by lazy { ReflectionHelpers.callConstructor(GeckoRuntime::class.java) }
    }
}
