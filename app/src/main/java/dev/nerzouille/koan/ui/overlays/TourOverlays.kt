package dev.nerzouille.koan.ui.overlays

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.view.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleStartEffect
import dev.nerzouille.koan.BuildConfig
import dev.nerzouille.koan.engine.Components
import dev.nerzouille.koan.ui.Overlays
import dev.nerzouille.koan.ui.player.rememberRotationLocked
import dev.nerzouille.koan.ui.tour.TourOverlay
import dev.nerzouille.koan.ui.tour.featureVersion
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/**
 * The tour / "What's new": full screen, on top of everything; leaving it counts as seen. Both are
 * made for a phone held upright: it turns first, then the sheet rises, and it may turn back once
 * the sheet has gone ([Overlays.tourTurn]).
 */
@Composable
internal fun TourOverlays(
    components: Components,
    overlays: Overlays,
    scope: CoroutineScope,
    onOpenNew: (url: String, select: Boolean, nextToCurrent: Boolean) -> Unit,
) {
    val closeTour = {
        overlays.tourOpen = false
        scope.launch { components.settings.setTourSeen(featureVersion(BuildConfig.VERSION_NAME)) }
    }
    val turn = rememberTourTurn(overlays)
    TourOverlay(
        turn.ready,
        overlays.tourSheet,
        onOpenUrl = { url ->
            closeTour()
            overlays.settingsOpen = false
            onOpenNew(url, true, false)
        },
        onClosed = { closeTour() },
        onGone = { if (!overlays.tourOpen) scope.launch { turn.back() } },
    )
}

/** The phone's turns around the tour: upright, then back to the side it was on. */
@Stable
internal class TourTurn(private val hold: (Int?) -> Unit) {
    var sideways by mutableStateOf(false)
    var autoRotate by mutableStateOf(true)

    /** Koan is off the screen. */
    var away by mutableStateOf(false)

    /** The sheet may rise. */
    var ready by mutableStateOf(false)
        private set
    private var open by mutableStateOf(false)
    private var before: Int? = null

    /**
     * [rotation]: the display's, now; it only names a side when [sideways] (a tablet held upright is
     * turned by a quarter). A window that can't turn (split screen) goes on as it is.
     */
    suspend fun upright(rotation: Int) {
        open = true
        before = if (sideways) sideOf(rotation) else null
        hold(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)
        withTimeoutOrNull(TURN_MS) { snapshotFlow { sideways }.first { !it } }
        ready = true
    }

    fun closing() {
        open = false
        ready = false
    }

    /**
     * The sheet has gone. With auto-rotate off, HyperOS keeps the upright turn as the phone's own:
     * the side is held for it, until auto-rotate is on again or Koan leaves the screen.
     */
    suspend fun back() {
        val side = before
        if (side != null) {
            if (!autoRotate) hold(side)
            snapshotFlow { autoRotate || away || open }.first { it }
        }
        if (!open) hold(null)
    }

    private fun sideOf(rotation: Int) = when (rotation) {
        Surface.ROTATION_90 -> ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        Surface.ROTATION_270 -> ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE
        else -> null
    }

    private companion object {
        const val TURN_MS = 1_000L
    }
}

@Composable
private fun rememberTourTurn(overlays: Overlays): TourTurn {
    val turn = remember { TourTurn { overlays.tourTurn = it } }
    val sideways = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val locked = rememberRotationLocked()
    SideEffect {
        turn.sideways = sideways
        turn.autoRotate = !locked
    }
    LifecycleStartEffect(turn) {
        turn.away = false
        onStopOrDispose { turn.away = true }
    }
    val context = LocalContext.current
    LaunchedEffect(overlays.tourOpen) {
        if (overlays.tourOpen) turn.upright(context.display.rotation) else turn.closing()
    }
    return turn
}
