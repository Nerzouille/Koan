package dev.nerzouille.koan.ui.browser

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import dev.nerzouille.koan.engine.Components
import mozilla.components.browser.state.selector.findTab

/**
 * A page went fullscreen (a video's ⛶): the system bars hide (a swipe from the edge shows them for
 * a moment), the screen turns to the video's orientation, and Back leaves fullscreen first.
 * Outside fullscreen, the status bar follows [hideStatus] ("Hide status bar", the same swipe
 * shows it for a moment). Returns whether the page is fullscreen, for the page view (no dock, no
 * status bar inset) and the bar (hidden), and whether the screen is about to turn back after it
 * ([TurnBack]). [rest]: the orientation outside fullscreen. This is the
 * only place that asks for one while a page shows: a second one would be undone at the next start.
 */
@Composable
fun rememberFullscreen(
    components: Components,
    tabId: String?,
    hideStatus: Boolean,
    rotated: Boolean = false,
    rest: Int,
): Fullscreen {
    val fullScreen by components.store.observeSlice(tabId) { s -> tabId?.let { s.findTab(it) }?.content?.fullScreen == true }
    val portrait = rememberPortraitVideo(components, tabId)
    val activity = LocalContext.current as? Activity
    // [rotated]: the video layer's rotate button turns it the other way. The video's shape first,
    // then (auto-rotate on, once the phone is held that way) the phone's rotation, portrait included.
    // Auto-rotate off: the player's rotate pill turns it the other way, until fullscreen ends.
    LaunchedEffect(fullScreen) { if (!fullScreen) components.player.fullscreenRotated = false }
    val shapePortrait = portrait != (rotated || components.player.fullscreenRotated)
    val rotationLocked = dev.nerzouille.koan.ui.player.rememberRotationLocked()
    val turned = dev.nerzouille.koan.ui.player.rememberTurned(fullScreen && !rotationLocked, shapePortrait)
    val wanted = if (fullScreen) dev.nerzouille.koan.ui.player.fullscreenOrientation(true, shapePortrait, rotationLocked, turned) else rest
    LaunchedEffect(wanted, rotationLocked) { activity?.requestedOrientation = wanted }
    val orientation = androidx.compose.ui.platform.LocalConfiguration.current.orientation
    val landscape = orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
    FullscreenBars(activity, fullScreen, hideStatus, landscape, player = components.player.standalone != null)
    // After each change (not the first composition): the sizes are checked and repaired (LayoutWatch).
    val latestOrientation = androidx.compose.runtime.rememberUpdatedState(wanted)
    val firstState = androidx.compose.runtime.remember { fullScreen }
    var changed by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    LaunchedEffect(fullScreen) {
        if (!changed && fullScreen == firstState) return@LaunchedEffect
        changed = true
        activity?.let { watchLayout(it, fullScreen) { latestOrientation.value } }
    }
    // Koan never stays turned or without its bars when this goes away.
    val latestRest by androidx.compose.runtime.rememberUpdatedState(rest)
    DisposableEffect(activity) {
        onDispose {
            activity?.requestedOrientation = latestRest
            activity?.window?.let { dev.nerzouille.koan.ui.player.immersive(it, false) }
            activity?.window?.let { WindowCompat.getInsetsController(it, it.decorView).show(WindowInsetsCompat.Type.systemBars()) }
        }
    }
    BackHandler(enabled = fullScreen && tabId != null) { tabId?.let { components.sessionUseCases.exitFullscreen(it) } }
    return Fullscreen(fullScreen, rememberTurnBack(fullScreen, landscape, turned))
}

/** [on]: the page is fullscreen. [turningBack]: it isn't any more, and the screen hasn't turned back yet. */
data class Fullscreen(val on: Boolean, val turningBack: Boolean)

/** The video's shape, when the page told it (a landscape video unless it says otherwise). */
@Composable
private fun rememberPortraitVideo(components: Components, tabId: String?): Boolean {
    val portrait by components.store.observeSlice(tabId) { s ->
        tabId?.let { s.findTab(it) }?.mediaSessionState?.elementMetadata?.let { m ->
            m.portrait ?: (m.height > m.width)
        } == true
    }
    return portrait
}

/** The system bars, in fullscreen and out of it. */
@Composable
internal fun FullscreenBars(activity: Activity?, fullScreen: Boolean, hideStatus: Boolean, landscape: Boolean, player: Boolean) {
    // Again after each rotation: HyperOS brings the bars back (grey, with their contrast scrim)
    // when a fullscreen video turns the screen.
    // Koan's own player ([player]) sets them while it is open, and shows them all as it closes.
    LaunchedEffect(fullScreen, hideStatus, landscape, player) {
        if (player) return@LaunchedEffect
        val window = activity?.window ?: return@LaunchedEffect
        val bars = WindowCompat.getInsetsController(window, window.decorView)
        bars.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        dev.nerzouille.koan.ui.player.immersive(window, fullScreen)
        if (fullScreen) {
            dev.nerzouille.koan.ui.player.playerBars(window, !landscape)
        } else {
            bars.show(WindowInsetsCompat.Type.navigationBars())
            if (hideStatus) bars.hide(WindowInsetsCompat.Type.statusBars()) else bars.show(WindowInsetsCompat.Type.statusBars())
        }
    }
}

/**
 * Every page that is fullscreen leaves it, the way the player's own ✕ does (its video port let go
 * first). [only] narrows it (the private tabs). Fullscreen is per tab in the engine: a tab left in
 * it would turn the screen again the next time it shows (fixes F1: Private back in landscape).
 */
fun leaveFullscreen(components: Components, only: (mozilla.components.browser.state.state.TabSessionState) -> Boolean = { true }) {
    components.store.state.tabs.filter { it.content.fullScreen && only(it) }.forEach { tab ->
        components.pageVideo.release(tab.id)
        components.sessionUseCases.exitFullscreen(tab.id)
    }
}
