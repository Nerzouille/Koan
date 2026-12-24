package dev.nerzouille.koan.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.nerzouille.koan.engine.CrashLoop
import kotlinx.coroutines.flow.first

private val Context.lastPlaceStore: DataStore<Preferences> by safePreferencesDataStore(name = "last_place")

/**
 * The space and tab the user was on, on disk: swiping Koan away from recents drops the saved
 * instance state, and the next launch must still open where they left. (The live page itself,
 * scroll and history included, is restored by the engine from M3 on.)
 */
class LastPlace(context: Context) {
    data class Place(val spaceUuid: String?, val tabId: String?)

    private val store = context.applicationContext.lastPlaceStore
    private val space = stringPreferencesKey("space")
    private val tab = stringPreferencesKey("tab")
    private val hidden = longPreferencesKey("hidden_at")
    private val crashTab = stringPreferencesKey("crash_tab")
    private val crashCount = intPreferencesKey("crash_count")
    private val crashSeen = longPreferencesKey("crash_seen_at")

    suspend fun read(): Place = store.safeData.first().let { Place(it[space], it[tab]) }

    suspend fun saveSpace(uuid: String) {
        store.edit { it[space] = uuid }
    }

    suspend fun saveTab(id: String?) {
        store.edit { if (id == null) it.remove(tab) else it[tab] = id }
    }

    /** When Koan last went to the background (ms), or null: decides the start page after a cold start. */
    suspend fun hiddenAt(): Long? = store.safeData.first()[hidden]

    suspend fun saveHiddenAt(at: Long) {
        store.edit { it[hidden] = at }
    }

    /** The crashes with the last tab in front ([CrashLoop]); null = never looked. */
    suspend fun crashes(): CrashLoop.Record? = store.safeData.first().let { p ->
        p[crashSeen]?.let { CrashLoop.Record(p[crashTab], p[crashCount] ?: 0, it) }
    }

    suspend fun saveCrashes(record: CrashLoop.Record) {
        store.edit { p ->
            if (record.tabId == null) p.remove(crashTab) else p[crashTab] = record.tabId
            p[crashCount] = record.count
            p[crashSeen] = record.seenAt
        }
    }
}
