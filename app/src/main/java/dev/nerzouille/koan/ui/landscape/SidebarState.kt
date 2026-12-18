package dev.nerzouille.koan.ui.landscape

import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.lerp
import dev.nerzouille.koan.ui.overview.CardModel
import dev.nerzouille.koan.ui.theme.LandscapeTokens
import dev.nerzouille.koan.ui.theme.Motion
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Landscape draft (Design lab `landscape`, docs/design/LANDSCAPE_SPEC.md): the sidebar's state.
 * [open] 0 = collapsed (66dp), 1 = expanded (272dp), on the dock's bar morph spring; read in
 * layers and draw only. [moving] is true for the whole motion, so the page resizes once.
 */
@Stable
class SidebarState(private val scope: CoroutineScope, startExpanded: Boolean = false) {
    var expanded by mutableStateOf(startExpanded)
        private set
    var moving by mutableStateOf(false)
        private set
    private val anim = Animatable(if (startExpanded) 1f else 0f)
    val open: Float get() = anim.value

    /** The tab whose preview card shows (long press), and the top of its row on the screen (px). */
    var preview by mutableStateOf<CardModel?>(null)
    var previewRowTop = 0f

    fun toggle() {
        expanded = !expanded
        scope.launch {
            moving = true
            try {
                anim.animateTo(if (expanded) 1f else 0f, Motion.Overview)
            } finally {
                moving = false
            }
        }
    }

    /** The panel's width now. */
    fun width(): Dp = lerp(LandscapeTokens.CollapsedWidth, LandscapeTokens.ExpandedWidth, open)

    /** The width the page leaves room for: the narrow one while moving, so it resizes once (at the start or end). */
    val pageInset: Dp get() = if (expanded && !moving) LandscapeTokens.ExpandedWidth else LandscapeTokens.CollapsedWidth
}
