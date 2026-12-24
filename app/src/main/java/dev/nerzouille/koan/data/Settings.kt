package dev.nerzouille.koan.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.nerzouille.koan.search.CustomEngines
import dev.nerzouille.koan.search.SearchEngine
import dev.nerzouille.koan.update.UpdateMemory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.settingsStore: DataStore<Preferences> by safePreferencesDataStore(name = "settings")

enum class ThemeMode(val label: String) {
    System("Follow system"),
    Light("Light"),
    Dark("Dark"),
}

/**
 * The status bar in the page view. Shown: the page starts below it. Scroll: it hides and comes
 * back with the dock as the page scrolls (BrowserScreen, DockState); while hidden, a swipe from
 * the top edge shows it for a moment. ("Hide", always hidden, was dropped for Scroll.)
 */
enum class StatusBarMode { Shown, Scroll }

/** The side the landscape sidebar is on. [AwayFromCamera]: it changes sides when the phone is flipped. */
enum class SidebarSide(val label: String) {
    Left("Left"),
    Right("Right"),
    AwayFromCamera("Opposite camera"),
    ;

    /** Whether that is the right side, with the camera hole taking [holeLeft] and [holeRight] (one of them, or none). */
    fun onRight(holeLeft: Float, holeRight: Float): Boolean = when (this) {
        Left -> false
        Right -> true
        AwayFromCamera -> holeLeft > holeRight
    }
}

/** When the landscape sidebar takes the colour of its space: for a moment on a change of space, or all the time. */
enum class SidebarTint(val label: String) {
    OnSwitch("On space switch"),
    Always("Always"),
}

/**
 * lab/landscape only: the landscape designs being compared (Settings › Landscape layout). [RailOverview]
 * and [RailDrawer] keep the sidebar a narrow rail; [Expanded] is the sidebar as released.
 */
enum class LandscapeLayout(val label: String) {
    RailOverview("Rail + overview"),
    RailDrawer("Rail + drawer"),
    Expanded("Expanded"),
}

/** How long Koan stays unused before it comes back on the start page instead of the last tab. */
enum class StartPageAfter(val label: String, val millis: Long?) {
    HalfHour("30 min", 30 * 60_000L),
    Hour("1 h", 60 * 60_000L),
    FourHours("4 h", 4 * 60 * 60_000L),
    Never("Never", null),
}

/** Which collections two-way sync sends to the Mozilla account (docs/SYNC_WRITE.md). */
data class SyncBackChoice(val passwords: Boolean = false, val history: Boolean = false) {
    val any: Boolean get() = passwords || history
}

/** The owner's settings. */
class Settings internal constructor(private val store: DataStore<Preferences>) {
    constructor(context: Context) : this(context.applicationContext.settingsStore)

    private val theme = stringPreferencesKey("theme")

    val themeMode: Flow<ThemeMode> = store.safeData.map { prefs ->
        ThemeMode.entries.firstOrNull { it.name == prefs[theme] } ?: ThemeMode.System
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        store.edit { it[theme] = mode.name }
    }

    private val hideStatus = booleanPreferencesKey("hide_status_bar")
    private val statusMode = stringPreferencesKey("status_bar_mode")

    /**
     * The status bar in the page view ([StatusBarMode]); Shown by default. A hidden status bar,
     * saved as the dropped "Hidden" mode or as the older "Hide status bar" switch ([hideStatus],
     * read only when no mode is saved), now means Scroll.
     */
    val statusBarMode: Flow<StatusBarMode> = store.safeData.map { prefs ->
        when (prefs[statusMode]) {
            StatusBarMode.Shown.name -> StatusBarMode.Shown
            StatusBarMode.Scroll.name, "Hidden" -> StatusBarMode.Scroll
            else -> if (prefs[hideStatus] == true) StatusBarMode.Scroll else StatusBarMode.Shown
        }
    }

    /** A saved mode replaces the old switch for good. */
    suspend fun setStatusBarMode(mode: StatusBarMode) {
        store.edit {
            it[statusMode] = mode.name
            it.remove(hideStatus)
        }
    }

    private val side = stringPreferencesKey("sidebar_side")

    /** The landscape sidebar's side; left by default. */
    val sidebarSide: Flow<SidebarSide> = store.safeData.map { prefs ->
        SidebarSide.entries.firstOrNull { it.name == prefs[side] } ?: SidebarSide.Left
    }

    suspend fun setSidebarSide(to: SidebarSide) {
        store.edit { it[side] = to.name }
    }

    private val sidebarOpen = booleanPreferencesKey("sidebar_expanded")

    /** The landscape sidebar as it was left: expanded, or collapsed (default). */
    val sidebarExpanded: Flow<Boolean> = store.safeData.map { it[sidebarOpen] ?: false }

    suspend fun setSidebarExpanded(expanded: Boolean) {
        store.edit { it[sidebarOpen] = expanded }
    }

    private val layout = stringPreferencesKey("lab_landscape_layout")

    val landscapeLayout: Flow<LandscapeLayout> = store.safeData.map { prefs ->
        LandscapeLayout.entries.firstOrNull { it.name == prefs[layout] } ?: LandscapeLayout.Expanded
    }

    suspend fun setLandscapeLayout(to: LandscapeLayout) {
        store.edit { it[layout] = to.name }
    }

    private val tint = stringPreferencesKey("sidebar_tint")

    /** The space's colour on the landscape sidebar; on a change of space by default. */
    val sidebarTint: Flow<SidebarTint> = store.safeData.map { prefs ->
        SidebarTint.entries.firstOrNull { it.name == prefs[tint] } ?: SidebarTint.OnSwitch
    }

    suspend fun setSidebarTint(to: SidebarTint) {
        store.edit { it[tint] = to.name }
    }

    private val sendPasswords = booleanPreferencesKey("send_passwords")
    private val sendHistory = booleanPreferencesKey("send_history")

    /** Two-way sync (docs/SYNC_WRITE.md), per collection, all off by default. */
    private val passwordEdits = booleanPreferencesKey("sync_back_password_edits")

    /** Two-way sync may also change and delete the account's passwords (off; the owner turns it on after checking). */
    val syncBackPasswordEdits: Flow<Boolean> = store.safeData.map { it[passwordEdits] ?: false }

    suspend fun setSyncBackPasswordEdits(on: Boolean) {
        store.edit { it[passwordEdits] = on }
    }

    val syncBack: Flow<SyncBackChoice> = store.safeData.map {
        SyncBackChoice(it[sendPasswords] ?: false, it[sendHistory] ?: false)
    }

    suspend fun setSyncBack(choice: SyncBackChoice) {
        store.edit {
            it[sendPasswords] = choice.passwords
            it[sendHistory] = choice.history
        }
    }

    private val writeBack = booleanPreferencesKey("write_back_enabled")

    /**
     * CLAUDE.md rule 4: Koan may write the Zen `spaces` collection only while this is on. Off by
     * default and not shown in the UI (milestone M6 adds it). Enforced by SpacesWriteGate on every
     * sync request.
     */
    val writeBackEnabled: Flow<Boolean> = store.safeData.map { it[writeBack] ?: false }

    suspend fun setWriteBackEnabled(on: Boolean) {
        store.edit { it[writeBack] = on }
    }

    private val pip = booleanPreferencesKey("picture_in_picture")

    /** Leaving Koan while a fullscreen video plays keeps it playing in a small window; on by default. */
    val pictureInPicture: Flow<Boolean> = store.safeData.map { it[pip] ?: true }

    suspend fun setPictureInPicture(on: Boolean) {
        store.edit { it[pip] = on }
    }

    private val downloads = stringPreferencesKey("download_location")

    /** Where downloads go: a folder the owner picked (a content:// tree), or null = the phone's Download folder. */
    val downloadLocation: Flow<String?> = store.safeData.map { it[downloads] }

    suspend fun setDownloadLocation(value: String?) {
        store.edit { if (value == null) it.remove(downloads) else it[downloads] = value }
    }

    private val suggest = booleanPreferencesKey("search_suggestions")

    /** Suggestions from the search engine while typing (on by default). */
    val searchSuggestions: Flow<Boolean> = store.safeData.map { it[suggest] ?: true }

    suspend fun setSearchSuggestions(on: Boolean) {
        store.edit { it[suggest] = on }
    }

    private val updateCheckKey = booleanPreferencesKey("update_check")

    /** The daily update check at launch (Settings › About › Check for updates); on by default. */
    val updateCheck: Flow<Boolean> = store.safeData.map { it[updateCheckKey] ?: true }

    suspend fun setUpdateCheck(on: Boolean) {
        store.edit { it[updateCheckKey] = on }
    }

    private val updateLast = longPreferencesKey("update_last_check")
    private val updateFound = stringPreferencesKey("update_found")
    private val updateFoundUrl = stringPreferencesKey("update_found_url")
    private val updateDismissed = stringPreferencesKey("update_dismissed")
    private val updateSettingsSeen = stringPreferencesKey("update_settings_seen")

    /** What the update checks found (update/UpdateReminder.kt). */
    val updateMemory: Flow<UpdateMemory> = store.safeData.map {
        UpdateMemory(it[updateLast] ?: 0L, it[updateFound], it[updateFoundUrl], it[updateDismissed], it[updateSettingsSeen])
    }

    suspend fun editUpdateMemory(change: (UpdateMemory) -> UpdateMemory) {
        store.edit { prefs ->
            val now = UpdateMemory(
                prefs[updateLast] ?: 0L,
                prefs[updateFound],
                prefs[updateFoundUrl],
                prefs[updateDismissed],
                prefs[updateSettingsSeen],
            )
            val next = change(now)
            prefs[updateLast] = next.lastCheckMs
            next.found?.let { prefs[updateFound] = it } ?: prefs.remove(updateFound)
            next.foundUrl?.let { prefs[updateFoundUrl] = it } ?: prefs.remove(updateFoundUrl)
            next.dismissed?.let { prefs[updateDismissed] = it } ?: prefs.remove(updateDismissed)
            next.settingsSeen?.let { prefs[updateSettingsSeen] = it } ?: prefs.remove(updateSettingsSeen)
        }
    }

    private val ublockOffered = booleanPreferencesKey("ublock_offered")

    /** uBlock Origin was installed once already (removed or turned off since = the owner's choice). */
    suspend fun ublockOffered(): Boolean = store.safeData.first()[ublockOffered] ?: false

    suspend fun markUblockOffered() {
        store.edit { it[ublockOffered] = true }
    }

    private val blocked = stringPreferencesKey("ublock_blocked_days")

    /** Requests uBlock blocked, per day ("yyyymmdd" → count), the last 7 days. */
    val blockedByDay: Flow<Map<String, Int>> = store.safeData.map { prefs -> parseDays(prefs[blocked]) }

    suspend fun addBlocked(day: String, count: Int) {
        if (count <= 0) return
        store.edit { prefs ->
            val days = parseDays(prefs[blocked]).toMutableMap()
            days[day] = (days[day] ?: 0) + count
            prefs[blocked] = days.entries.sortedByDescending { it.key }.take(7).joinToString(",") { "${it.key}:${it.value}" }
        }
    }

    private fun parseDays(raw: String?): Map<String, Int> =
        raw.orEmpty().split(',').mapNotNull { e -> e.split(':').takeIf { it.size == 2 }?.let { (d, c) -> c.toIntOrNull()?.let { d to it } } }.toMap()

    private val translateOfferKey = booleanPreferencesKey("translate_offer")

    /** The small "This page is in …" card on pages in another language (on by default). */
    val translateOffer: Flow<Boolean> = store.safeData.map { it[translateOfferKey] ?: true }

    suspend fun setTranslateOffer(on: Boolean) {
        store.edit { it[translateOfferKey] = on }
    }

    private val tourSeen = stringPreferencesKey("tour_seen")

    /** Feature version ("0.3") whose tour or "What's new" was last seen; null = none yet. */
    suspend fun tourSeen(): String? = store.safeData.first()[tourSeen]

    suspend fun setTourSeen(version: String) {
        store.edit { it[tourSeen] = version }
    }

    private val recentEmoji = stringPreferencesKey("space_recent_emoji")

    /** The emoji last picked for a space icon, newest first (the space sheet's "Recent"). */
    val spaceRecentEmoji: Flow<List<String>> = store.safeData.map { prefs -> RecentEmoji.decode(prefs[recentEmoji]) }

    suspend fun addSpaceRecentEmoji(emoji: String) {
        store.edit { it[recentEmoji] = RecentEmoji.encode(RecentEmoji.push(RecentEmoji.decode(it[recentEmoji]), emoji)) }
    }

    private val engine = stringPreferencesKey("search_engine")
    private val customEngines = stringPreferencesKey("custom_search_engines")

    /** Koan's engines, then the owner's own (in the order they were added). */
    val searchEngines: Flow<List<SearchEngine>> = store.safeData.map { prefs ->
        SearchEngine.builtIns + CustomEngines.fromJson(prefs[customEngines])
    }

    /** The default engine; DuckDuckGo when none was picked or the picked one was deleted. */
    val searchEngine: Flow<SearchEngine> = store.safeData.map { prefs ->
        val all = SearchEngine.builtIns + CustomEngines.fromJson(prefs[customEngines])
        all.firstOrNull { it.id == prefs[engine] } ?: SearchEngine.DuckDuckGo
    }

    suspend fun setSearchEngine(value: SearchEngine) {
        store.edit { it[engine] = value.id }
    }

    /** Adds [value], or replaces the custom engine with its id. */
    suspend fun saveCustomEngine(value: SearchEngine) {
        store.edit { prefs ->
            val list = CustomEngines.fromJson(prefs[customEngines])
            val updated = if (list.any { it.id == value.id }) list.map { if (it.id == value.id) value else it } else list + value
            prefs[customEngines] = CustomEngines.toJson(updated)
        }
    }

    /** Removes a custom engine; if it was the default, DuckDuckGo is again. */
    suspend fun deleteCustomEngine(id: String) {
        store.edit { prefs ->
            prefs[customEngines] = CustomEngines.toJson(CustomEngines.fromJson(prefs[customEngines]).filterNot { it.id == id })
            if (prefs[engine] == id) prefs.remove(engine)
        }
    }

    private val startAfter = stringPreferencesKey("start_page_after")

    val startPageAfter: Flow<StartPageAfter> = store.safeData.map { prefs ->
        StartPageAfter.entries.firstOrNull { it.name == prefs[startAfter] } ?: StartPageAfter.Hour
    }

    suspend fun setStartPageAfter(value: StartPageAfter) {
        store.edit { it[startAfter] = value.name }
    }

    // ---- spaces (docs/plans/LOCAL_SPACES_PLAN.md) ----

    private val separateEssentialsKey = booleanPreferencesKey("separate_essentials")
    private val zenSeparateEssentialsKey = stringPreferencesKey("zen_separate_essentials")

    /** "Separate Essentials per container", the phone's own choice. Off by default (Zen's default). */
    val separateEssentials: Flow<Boolean> = store.safeData.map { it[separateEssentialsKey] ?: false }

    suspend fun setSeparateEssentials(on: Boolean) {
        store.edit { it[separateEssentialsKey] = on }
    }

    /** Zen's value from the last pull ("true"/"false"); absent when Zen didn't say, or signed out. */
    val zenSeparateEssentials: Flow<Boolean?> = store.safeData.map { it[zenSeparateEssentialsKey]?.toBooleanStrictOrNull() }

    suspend fun setZenSeparateEssentials(value: Boolean?) {
        store.edit { if (value == null) it.remove(zenSeparateEssentialsKey) else it[zenSeparateEssentialsKey] = value.toString() }
    }

    /** What the overview follows: Zen's value while it sends one, otherwise the phone's. */
    val separateEssentialsInEffect: Flow<Boolean> =
        kotlinx.coroutines.flow.combine(zenSeparateEssentials, separateEssentials) { zen, phone -> zen ?: phone }

    // ---- private mode (OVERVIEW_PRIVATE.md, owner's decisions 2026-11-11) ----

    private fun flag(name: String, default: Boolean): Pair<Flow<Boolean>, suspend (Boolean) -> Unit> {
        val key = booleanPreferencesKey(name)
        return store.safeData.map { it[key] ?: default } to { on -> store.edit { it[key] = on } }
    }

    private val lockFlag = flag("private_lock", true)
    private val screenshotsFlag = flag("private_screenshots", false)
    private val privateSuggestionsFlag = flag("private_suggestions", false)
    private val cookieBannersFlag = flag("private_cookie_banners", false)
    private val ampNormalFlag = flag("amp_normal_tabs", false)
    private val dohFlag = flag("dns_over_https", false)
    private val bounceFlag = flag("bounce_tracking", true)
    private val devSecureOffFlag = flag("dev_flag_secure_off", false)

    /** Opening Private asks for the fingerprint or PIN (after 1 min away or the screen off). On by default. */
    val privateLock: Flow<Boolean> = lockFlag.first
    suspend fun setPrivateLock(on: Boolean) = lockFlag.second(on)

    /** Screenshots and screen recordings may show private tabs. Off by default (FLAG_SECURE). */
    val privateScreenshots: Flow<Boolean> = screenshotsFlag.first
    suspend fun setPrivateScreenshots(on: Boolean) = screenshotsFlag.second(on)

    /** Search suggestions from the engine while typing in Private. Off by default. */
    val privateSuggestions: Flow<Boolean> = privateSuggestionsFlag.first
    suspend fun setPrivateSuggestions(on: Boolean) = privateSuggestionsFlag.second(on)

    /** Private tabs refuse cookie banners where Firefox's rules know the site. Off by default. */
    val privateCookieBanners: Flow<Boolean> = cookieBannersFlag.first
    suspend fun setPrivateCookieBanners(on: Boolean) = cookieBannersFlag.second(on)

    /** Google AMP links open the original article in normal tabs too (always in Private). Off by default. */
    val ampNormalTabs: Flow<Boolean> = ampNormalFlag.first
    suspend fun setAmpNormalTabs(on: Boolean) = ampNormalFlag.second(on)

    /** DNS over HTTPS (Mozilla's default provider, falls back to the phone's DNS), all tabs. Off by default. */
    val dnsOverHttps: Flow<Boolean> = dohFlag.first
    suspend fun setDnsOverHttps(on: Boolean) = dohFlag.second(on)

    /** Bounce-tracking protection, all tabs (GeckoView can't limit it to Private). On by default. */
    val bounceTracking: Flow<Boolean> = bounceFlag.first
    suspend fun setBounceTracking(on: Boolean) = bounceFlag.second(on)

    /** Dev builds only (Settings › About, hidden): FLAG_SECURE off so private screens can be captured for checks. */
    val devFlagSecureOff: Flow<Boolean> = devSecureOffFlag.first
    suspend fun setDevFlagSecureOff(on: Boolean) = devSecureOffFlag.second(on)
}
