package dev.nerzouille.koan.update

import android.content.Context
import dev.nerzouille.koan.data.Settings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** What Koan remembers between launches about its update checks (Settings, DataStore). */
data class UpdateMemory(
    /** When the last check ran (the daily one or About's), ms since the epoch; 0 = never. */
    val lastCheckMs: Long = 0L,
    /** The newer version that check found, and its release page; null = none newer. */
    val found: String? = null,
    val foundUrl: String? = null,
    /** The version whose card was dismissed (Later, Download or a swipe): it never comes back. */
    val dismissed: String? = null,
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
     * The card for this launch, from what earlier checks found: a version newer than [current]
     * that wasn't dismissed. Pre-releases only for someone on a pre-release (or 0.x), as
     * UpdateCheck.status decides; checked again here in case Koan was updated to a final release since.
     */
    fun card(current: String, memory: UpdateMemory): UpdateStatus.Available? {
        val found = memory.found
        val url = memory.foundUrl
        val mine = UpdateCheck.parse(current)
        val newer = found?.let(UpdateCheck::parse)
        val offered = url != null && found != memory.dismissed && mine != null && newer != null && newer > mine &&
            (!newer.isPreRelease || mine.isPreRelease || mine.numbers.first() < 1)
        return if (offered) UpdateStatus.Available(found!!, url!!) else null
    }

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
 * background ([start], once per process). What it finds shows as [card] at once (the card itself
 * waits for the start page or the overview), and on later launches until dismissed: once per
 * version. About's own check also records what it finds ([recordAbout]), for the next launch.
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

    /** The newer version to offer on this launch, or null. */
    val card: StateFlow<UpdateStatus.Available?> = shown.asStateFlow()

    /** Debug: the card shows a made-up version; dismissing it saves nothing. */
    private var fake = false
    private var started = false

    /** Cold start: the card from earlier checks, then today's check if it's due, whose find shows at once. Once per process. */
    fun start() {
        if (started) return
        started = true
        scope.launch {
            val memory = settings.updateMemory.first()
            if (!fake) shown.value = UpdateRules.card(current, memory)
            if (UpdateRules.due(settings.updateCheck.first(), obtainium(), clock(), memory.lastCheckMs)) {
                val status = check(current)
                settings.editUpdateMemory { UpdateRules.record(it, status, clock()) }
                // Found now: this session's card, unless one already shows (or it was dismissed).
                if (!fake && shown.value == null) shown.value = UpdateRules.card(current, settings.updateMemory.first())
            }
        }
    }

    /** Later, Download or a swipe: this version's card never comes back. */
    fun dismiss() {
        val version = shown.value?.version ?: return
        shown.value = null
        if (fake) {
            fake = false
            return
        }
        scope.launch { settings.editUpdateMemory { it.copy(dismissed = version) } }
    }

    /** About checked: remember what it found, for the next cold start's card. */
    fun recordAbout(status: UpdateStatus) {
        if (status == UpdateStatus.Checking) return
        scope.launch { settings.editUpdateMemory { UpdateRules.record(it, status, clock()) } }
    }

    /** Debug (Settings › Debug): show the card now with a version just after this one. */
    fun fakeNewer() {
        fake = true
        shown.value = UpdateStatus.Available(UpdateRules.nextAfter(current), RELEASES)
    }

    private companion object {
        const val RELEASES = "https://github.com/Nerzouille/Koan/releases"
    }
}
