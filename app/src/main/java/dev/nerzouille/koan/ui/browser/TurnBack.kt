package dev.nerzouille.koan.ui.browser

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import dev.nerzouille.koan.ui.theme.PageTokens
import kotlinx.coroutines.delay

/**
 * Leaving a fullscreen video that had turned the screen: the screen turns back a moment later, and
 * until then it would show Koan laid out for the wrong side (the landscape sidebar, on the way
 * back to portrait). [waiting] in between: the screen stays black, as while it turns.
 */
internal class TurnBack {
    private var full = false
    private var openedLandscape = false
    private var held = false
    var waiting by mutableStateOf(false)
        private set

    /** [heldThatWay]: the phone is held in the video's shape by now, so the screen stays as it is. */
    fun update(fullScreen: Boolean, landscape: Boolean, heldThatWay: Boolean) {
        if (fullScreen && !full) openedLandscape = landscape
        val turned = landscape != openedLandscape
        when {
            fullScreen || !turned -> waiting = false
            full -> waiting = !held
        }
        if (fullScreen) held = heldThatWay
        full = fullScreen
    }

    fun giveUp() {
        waiting = false
    }
}

/** Whether the screen is about to turn back after fullscreen ([TurnBack]), for [PageTokens.TURN_BACK_MAX_MS] at most. */
@Composable
internal fun rememberTurnBack(fullScreen: Boolean, landscape: Boolean, heldThatWay: Boolean): Boolean {
    val state = remember { TurnBack() }
    // In the composition, not an effect: the first frame out of fullscreen is already black.
    state.update(fullScreen, landscape, heldThatWay)
    LaunchedEffect(state.waiting) {
        if (!state.waiting) return@LaunchedEffect
        delay(PageTokens.TURN_BACK_MAX_MS)
        state.giveUp()
    }
    return state.waiting
}
