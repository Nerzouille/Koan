package dev.nerzouille.koan.ui.landscape

import androidx.compose.animation.core.animate
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.nerzouille.koan.ui.theme.Motion
import dev.nerzouille.koan.ui.theme.SheetTokens
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** lab/landscape, "Rail + drawer": the tab drawer, 0 away … 1 out over the page. Under the finger, then a spring. */
@Stable
class RailDrawerState(private val scope: CoroutineScope) {
    /** Read in layers and draw only. */
    var progress by mutableFloatStateOf(0f)
        private set
    var open by mutableStateOf(false)
        private set
    val shown by derivedStateOf { open || progress > 0f }
    private var job: Job? = null

    fun grab() {
        job?.cancel()
    }

    /** [by]: of the drawer's whole way, > 0 = out. */
    fun dragBy(by: Float) {
        progress = (progress + by).coerceIn(0f, 1f)
    }

    /** The finger lifts at [velocity] (ways per second). True when the drawer changed from in to out or back. */
    fun release(velocity: Float, fling: Float): Boolean {
        val was = open
        val far = if (was) progress < 1f - SheetTokens.COMMIT_FRACTION else progress > SheetTokens.COMMIT_FRACTION
        val to = when {
            velocity > fling -> true
            velocity < -fling -> false
            else -> was != far
        }
        settle(to, velocity)
        return to != was
    }

    fun settle(to: Boolean, velocity: Float = 0f) {
        open = to
        job?.cancel()
        job = scope.launch {
            animate(progress, if (to) 1f else 0f, velocity, Motion.Drawer) { v, _ -> progress = v.coerceIn(0f, 1f) }
        }
    }

    fun snapClosed() {
        job?.cancel()
        open = false
        progress = 0f
    }
}
