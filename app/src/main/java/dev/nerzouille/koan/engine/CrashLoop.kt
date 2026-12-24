package dev.nerzouille.koan.engine

import dev.nerzouille.koan.data.TabEntity
import android.app.ActivityManager
import android.app.ApplicationExitInfo
import android.content.Context
import dev.nerzouille.koan.data.LastPlace
import mozilla.components.browser.state.action.BrowserAction
import mozilla.components.browser.state.action.EngineAction
import mozilla.components.browser.state.state.BrowserState
import mozilla.components.lib.state.Middleware
import mozilla.components.lib.state.Store

/**
 * A page that crashes Koan would do it again at every launch, because Koan reopens on the last tab.
 * After [LIMIT] crashes in a row with the same tab in front, that tab is held: its card stays, but
 * nothing loads it until the user opens it ([TabManager.start], [HeldTabMiddleware]).
 *
 * Android's own record says why Koan last stopped ([appExits]), so native engine crashes count too,
 * while a force stop, an update or low memory don't. The tab in front is [LastPlace]'s.
 */
class CrashLoop(private val place: LastPlace, private val exits: () -> List<Exit>) {
    /** One end of Koan's main process. */
    data class Exit(val at: Long, val crash: Boolean)

    /** [tabId] was in front for the last [count] crashes in a row; exits up to [seenAt] are counted. */
    data class Record(val tabId: String?, val count: Int, val seenAt: Long)

    /** At launch, once: the tab to hold, or null. */
    suspend fun tabToHold(): String? {
        val next = next(place.crashes(), exits(), place.read().tabId)
        place.saveCrashes(next)
        return next.tabId?.takeIf { next.count >= LIMIT }
    }

    /** [ids] were closed, or stayed in front for [STEADY_MS]: their crashes no longer count. */
    suspend fun forget(ids: Collection<String>) {
        val record = place.crashes() ?: return
        if (record.tabId in ids) place.saveCrashes(record.copy(tabId = null, count = 0))
    }

    /** Tab ids a migration changed (old → new). */
    suspend fun rename(renames: Map<String, String>) {
        val record = place.crashes() ?: return
        renames[record.tabId]?.let { place.saveCrashes(record.copy(tabId = it)) }
    }

    companion object {
        const val LIMIT = 2

        /** A tab in front this long without a crash is fine again. */
        const val STEADY_MS = 60_000L

        /** The record after the [exits] that came since [saved]; [front] was the tab in front. */
        fun next(saved: Record?, exits: List<Exit>, front: String?): Record {
            val newest = exits.maxOfOrNull { it.at } ?: 0L
            // First launch with this check: older crashes may belong to any tab.
            if (saved == null) return Record(null, 0, newest)
            val crashes = exits.count { it.crash && it.at > saved.seenAt }
            val seenAt = maxOf(saved.seenAt, newest)
            return when {
                crashes == 0 || front == null -> saved.copy(seenAt = seenAt)
                front == saved.tabId -> Record(front, saved.count + crashes, seenAt)
                else -> Record(front, crashes, seenAt)
            }
        }

        /** Android's record of how Koan's main process ended (the engine's own processes left out). */
        fun appExits(context: Context): List<Exit> = runCatching {
            context.getSystemService(ActivityManager::class.java)
                .getHistoricalProcessExitReasons(context.packageName, 0, HISTORY)
                .filter { it.processName == context.packageName }
                .map { Exit(it.timestamp, crash = it.reason in CRASHES) }
        }.getOrDefault(emptyList())

        private val CRASHES = setOf(ApplicationExitInfo.REASON_CRASH, ApplicationExitInfo.REASON_CRASH_NATIVE)
        private const val HISTORY = 32
    }
}

/**
 * Keeps a held tab ([CrashLoop]) from loading. The engine view asks for a session for whatever tab
 * is selected, and closing the card in front may select the held one: that request stops here.
 */
class HeldTabMiddleware(private val held: () -> String?) : Middleware<BrowserState, BrowserAction> {
    override fun invoke(store: Store<BrowserState, BrowserAction>, next: (BrowserAction) -> Unit, action: BrowserAction) {
        if (action is EngineAction.CreateEngineSessionAction && action.tabId == held()) return
        next(action)
    }
}

/** The card Back from the overview may open ([last], its space's), never the tab held back ([held]): null = the start page. */
internal fun opensOnBack(last: TabEntity?, held: String?): TabEntity? = last?.takeIf { it.koanTabId != held }
