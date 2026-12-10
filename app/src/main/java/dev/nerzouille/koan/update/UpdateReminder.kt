package dev.nerzouille.koan.update

import android.content.Context
import dev.nerzouille.koan.data.Settings
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** What Koan remembers between launches about its update checks (Settings, DataStore). */
data class UpdateMemory(
    /** When the last check ran (the daily one or About's), ms since the epoch; 0 = never. */
    val lastCheckMs: Long = 0L,
    /** The newer version that check found, and its release page; null = none newer. */
    val found: String? = null,
    val foundUrl: String? = null,
    /** The version whose dock strip was dismissed (✕, Update, a swipe, a search or a page): it never comes back. */
    val dismissed: String? = null,
    /** The version Settings was opened for: the gear's dot goes. */
    val settingsSeen: String? = null,
)

/** The update reminder's rules, without Android (UpdateRulesTest). */
object UpdateRules {
    const val DAY_MS = 24 * 60 * 60 * 1000L

    /**
     * The daily check runs on this cold start: the switch is on, Obtainium didn't install Koan (it
     * has its own update checks), and the last check is a day old (or the clock went back).
     */
    fun due(enabled: Boolean, obtainium: Boolean, nowMs: Long, lastCheckMs: Long): Boolean =
        enabled && !obtainium && (lastCheckMs <= 0L || nowMs - lastCheckMs >= DAY_MS || nowMs < lastCheckMs)

    /** [memory] after a check that said [status] at [nowMs]. A failed check counts too: once a day at most. */
    fun record(memory: UpdateMemory, status: UpdateStatus, nowMs: Long): UpdateMemory = when (status) {
        is UpdateStatus.Available -> memory.copy(lastCheckMs = nowMs, found = status.version, foundUrl = status.url)
        UpdateStatus.UpToDate -> memory.copy(lastCheckMs = nowMs, found = null, foundUrl = null)
        UpdateStatus.Failed -> memory.copy(lastCheckMs = nowMs)
        UpdateStatus.Checking -> memory
    }

    /**
     * The newer version to remind of, until Koan is updated to it (the Settings row): one newer
     * than [current] that a check found. Pre-releases only for someone on a pre-release (or 0.x),
     * as UpdateCheck.status decides; checked again in case Koan was updated to a final release
     * since. None when the switch is off or Obtainium installed Koan.
     */
    fun available(current: String, memory: UpdateMemory, enabled: Boolean = true, obtainium: Boolean = false): UpdateStatus.Available? {
        val found = memory.found
        val url = memory.foundUrl
        val mine = UpdateCheck.parse(current)
        val newer = found?.let(UpdateCheck::parse)
        val offered = enabled && !obtainium && found != null && url != null && mine != null && newer != null && newer > mine &&
            (!newer.isPreRelease || mine.isPreRelease || mine.numbers.first() < 1)
        return if (offered) UpdateStatus.Available(found, url) else null
    }

    /** The dock strip: [available], unless its strip was dismissed. Once per version. */
    fun card(current: String, memory: UpdateMemory, enabled: Boolean = true, obtainium: Boolean = false): UpdateStatus.Available? =
        available(current, memory, enabled, obtainium)?.takeIf { it.version != memory.dismissed }

    /** The gear's dot: a newer version Settings hasn't been opened for yet. */
    fun dot(available: UpdateStatus.Available?, memory: UpdateMemory): Boolean =
        available != null && available.version != memory.settingsSeen

/** Obtainium's package names (the Play-style and the F-Droid builds). */
    val OBTAINIUM = setOf("dev.imranr.obtainium", "dev.imranr.obtainium.fdroid")

    /** Debug: a version just after [current] (1.0.0-beta.2 → 1.0.0-beta.3, 1.0.0 → 1.0.1). */
    fun nextAfter(current: String): String {
        val v = UpdateCheck.parse(current) ?: return "$current.1"
        val pre = v.preRelease
        val lastNumber = pre.lastOrNull()?.toIntOrNull()
        return if (pre.isNotEmpty() && lastNumber != null) {
            UpdateCheck.Version(v.numbers, pre.dropLast(1) + (lastNumber + 1).toString()).toString()
        } else {
            UpdateCheck.Version(v.numbers.dropLast(1) + (v.numbers.last() + 1)).toString()
        }
    }
}

/**
 * Whether Obtainium installed Koan. Android reports who installed the APK; Obtainium normally
 * installs through Android's own installer session, so its package shows. Limitation: when
 * Obtainium installs through Shizuku, Android reports the shell (com.android.shell) instead and
 * Koan can't tell: those users still get the reminder (and can switch it off).
 */
fun installedByObtainium(context: Context): Boolean = runCatching {
    val info = context.packageManager.getInstallSourceInfo(context.packageName)
    info.installingPackageName in UpdateRules.OBTAINIUM || info.initiatingPackageName in UpdateRules.OBTAINIUM
}.getOrDefault(false)

/**
 * The update reminder: at most one look a day at Koan's releases feed, on cold start, in the
 * background ([start], once per process). A newer version shows three ways:
 * - [card]: a strip on the dock (start page and overview only, the host decides), at once when the
 *   day's check finds it, and on later launches until dismissed: once per version;
 * - [available]: the "Update available" row in Settings, until Koan is updated;
 * - [dot]: a dot on the overview's gear until Settings is opened for that version.
 * About's own check also records what it finds ([recordAbout]).
 */
class UpdateReminder(
    private val settings: Settings,
    private val scope: CoroutineScope,
    private val current: String,
    private val obtainium: () -> Boolean,
    private val check: suspend (String) -> UpdateStatus = UpdateCheck::check,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    private val shown = MutableStateFlow<UpdateStatus.Available?>(null)
    private val memory = MutableStateFlow(UpdateMemory())
    private val enabled = MutableStateFlow(true)
    private var installedByObtainium = false

    /** Debug: a made-up newer version for the strip, the row and the dot; nothing about it is saved. */
    private val fake = MutableStateFlow<UpdateStatus.Available?>(null)
    private val fakeSeen = MutableStateFlow(false)

    /** The strip on the dock for this session, or null. */
    val card: StateFlow<UpdateStatus.Available?> = shown.asStateFlow()

    /** The newer version for Settings' row, until Koan is updated to it. */
    val available: StateFlow<UpdateStatus.Available?> = combine(memory, enabled, fake) { m, on, f ->
        f ?: UpdateRules.available(current, m, on, installedByObtainium)
    }.stateIn(scope, SharingStarted.Eagerly, null)

    /** The gear's dot. */
    val dot: StateFlow<Boolean> = combine(available, memory, fake, fakeSeen) { a, m, f, seen ->
        if (f != null) !seen else UpdateRules.dot(a, m)
    }.stateIn(scope, SharingStarted.Eagerly, false)

    private var started = false

    /** Tests: the start's first pass (the strip from memory, then the day's check if due) is done. */
    internal val ready = CompletableDeferred<Unit>()

    /** Cold start: the strip from earlier checks, then today's check if it's due, whose find shows at once. Once per process. */
    fun start() {
        if (started) return
        started = true
        installedByObtainium = obtainium()
        scope.launch { settings.updateCheck.collect { enabled.value = it } }
        scope.launch {
            val first = settings.updateMemory.first()
            memory.value = first
            val on = settings.updateCheck.first()
            if (fake.value == null) shown.value = UpdateRules.card(current, first, on, installedByObtainium)
            launch { settings.updateMemory.collect { memory.value = it } }
            if (UpdateRules.due(on, installedByObtainium, clock(), first.lastCheckMs)) {
                val status = check(current)
                settings.editUpdateMemory { UpdateRules.record(it, status, clock()) }
                // Found now: this session's strip, unless one already shows (or it was dismissed).
                val now = settings.updateMemory.first()
                if (fake.value == null && shown.value == null) shown.value = UpdateRules.card(current, now, on, installedByObtainium)
            }
            ready.complete(Unit)
        }
    }

    /** ✕, Update, a swipe, or the first search or page: this version's strip never comes back. */
    fun dismiss() {
        val version = shown.value?.version ?: return
        shown.value = null
        if (fake.value != null) return
        scope.launch { settings.editUpdateMemory { it.copy(dismissed = version) } }
    }

    /** Settings opened: the gear's dot goes for this version. */
    fun settingsOpened() {
        val version = available.value?.version
        when {
            fake.value != null -> fakeSeen.value = true
            version != null && memory.value.settingsSeen != version ->
                scope.launch { settings.editUpdateMemory { it.copy(settingsSeen = version) } }
        }
    }

    /** About checked: remember what it found, for the row now and the next launch's strip. */
    fun recordAbout(status: UpdateStatus) {
        if (status == UpdateStatus.Checking) return
        scope.launch { settings.editUpdateMemory { UpdateRules.record(it, status, clock()) } }
    }

    /** Debug (Settings › Debug): the strip, the row and the dot now, with a version just after this one. */
    fun fakeNewer() {
        val made = UpdateStatus.Available(UpdateRules.nextAfter(current), RELEASES)
        fake.value = made
        fakeSeen.value = false
        shown.value = made
    }

    private companion object {
        const val RELEASES = "https://github.com/Nerzouille/Koan/releases"
    }
}
