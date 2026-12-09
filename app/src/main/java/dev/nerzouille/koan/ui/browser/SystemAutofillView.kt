package dev.nerzouille.koan.ui.browser

import android.content.Context
import android.view.View
import android.view.ViewStructure
import android.view.autofill.AutofillManager
import java.lang.ref.WeakReference
import mozilla.components.browser.engine.gecko.GeckoEngineView
import mozilla.components.concept.engine.EngineSession
import mozilla.components.concept.engine.EngineView
import org.mozilla.geckoview.Autofill
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoView

/**
 * The page's autofill boundary. Android's autofill service (e.g. Google Password Manager) can fill
 * forms in regular tabs, never in private ones: GeckoView may attach either kind of tab to the
 * same view. Saving stays Koan's: its own card asks, Android's "save password?" never shows.
 * The page's nested scroll goes through it to the dock ([NestedScrollRelay]).
 */
internal class SystemAutofillView private constructor(
    context: Context,
    val engineView: GeckoEngineView,
) : NestedScrollRelay(context), EngineView by engineView {
    constructor(context: Context) : this(context, GeckoEngineView(context))

    private val gecko get() = engineView.getChildAt(0) as? GeckoView
    private val allowed get() = gecko?.session?.settings?.usePrivateMode == false
    private var lastSession = WeakReference<EngineSession>(null)

    init {
        addView(engineView, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
        updateAutofill(false)
    }

    override fun asView(): View = this

    override fun render(session: EngineSession) {
        val previous = lastSession.get()
        if (previous !== session) {
            updateAutofill(false)
            if (previous != null) cancelAutofill()
        }
        engineView.render(session)
        lastSession = WeakReference(session)
        updateAutofill(allowed)
    }

    override fun release() {
        updateAutofill(false)
        // The presenter also releases on stop, including while the provider unlocks in its own Activity.
        engineView.release()
    }

    override fun dispatchProvideAutofillStructure(structure: ViewStructure, flags: Int) {
        // An explicit Android request can include views marked unimportant.
        if (allowed) super.dispatchProvideAutofillStructure(structure, flags)
    }

    private fun updateAutofill(allow: Boolean) {
        importantForAutofill = if (allow) IMPORTANT_FOR_AUTOFILL_AUTO else IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS
        val view = gecko ?: return
        if (view.autofillEnabled != allow) view.autofillEnabled = allow
        val session = view.session ?: return
        val delegate = session.autofillDelegate
        // GeckoView only takes back its own delegate: the wrapper is removed here, never left on a tab.
        if (!allow) {
            if (delegate != null) session.autofillDelegate = null
        } else if (delegate != null && delegate !is KoanSavesLogins) {
            session.autofillDelegate = KoanSavesLogins(delegate, ::cancelAutofill)
        }
    }

    private fun cancelAutofill() {
        context.getSystemService(AutofillManager::class.java)?.cancel()
    }
}

/**
 * GeckoView's autofill delegate, except that a sent form ends Android's autofill session instead
 * of committing it: the commit is what makes Android offer to save a login Koan's card offers.
 * Every method is written out: Kotlin's `by` doesn't forward a Java interface's default methods.
 */
internal class KoanSavesLogins(
    private val gecko: Autofill.Delegate,
    private val cancel: () -> Unit,
) : Autofill.Delegate {
    override fun onSessionStart(session: GeckoSession) = gecko.onSessionStart(session)
    override fun onSessionCommit(session: GeckoSession, node: Autofill.Node, data: Autofill.NodeData) = cancel()
    override fun onSessionCancel(session: GeckoSession) = gecko.onSessionCancel(session)
    override fun onNodeAdd(session: GeckoSession, node: Autofill.Node, data: Autofill.NodeData) = gecko.onNodeAdd(session, node, data)
    override fun onNodeRemove(session: GeckoSession, node: Autofill.Node, data: Autofill.NodeData) = gecko.onNodeRemove(session, node, data)
    override fun onNodeUpdate(session: GeckoSession, node: Autofill.Node, data: Autofill.NodeData) = gecko.onNodeUpdate(session, node, data)
    override fun onNodeFocus(session: GeckoSession, node: Autofill.Node, data: Autofill.NodeData) = gecko.onNodeFocus(session, node, data)
    override fun onNodeBlur(session: GeckoSession, node: Autofill.Node, data: Autofill.NodeData) = gecko.onNodeBlur(session, node, data)
}
