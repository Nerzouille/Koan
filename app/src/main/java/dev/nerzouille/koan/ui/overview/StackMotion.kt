package dev.nerzouille.koan.ui.overview

import androidx.compose.ui.graphics.GraphicsLayerScope
import kotlin.math.min

/**
 * A very faint parallax while the finger drags the stack: the cards behind lag a little and catch
 * up once it lets go (StackState.dragVelocity, critically damped: no bounce). At rest nothing
 * changes. Only graphicsLayer properties. The card in front always follows the finger 1:1.
 *
 * Off by default: a Settings › Debug switch in dev, debug and staging builds, so the owner can
 * judge whether it adds anything; release builds follow [IN_RELEASE].
 */
object StackMotion {
    /** Release builds (no Debug switch). */
    const val IN_RELEASE = false

    /** How far back cards lag: this many seconds of the finger's speed, at most [MAX_LAG_SLOTS]. */
    const val LAG_SECONDS = 0.02f
    const val MAX_LAG_SLOTS = 0.06f

    val on: Boolean get() = if (StackLab.available) StackLab.parallax else IN_RELEASE

    /**
     * Card lag in slots at depth [d] for a drag at [velocity] px/s, [slotPx] px per slot: 0 for
     * the card in focus and the ones in front, growing to the full lag one card back.
     */
    fun lag(d: Float, velocity: Float, slotPx: Float): Float {
        if (d <= 0f || slotPx <= 0f) return 0f
        return (velocity / slotPx * LAG_SECONDS).coerceIn(-MAX_LAG_SLOTS, MAX_LAG_SLOTS) * min(d, 1f)
    }

    /** After the card's own layer: shifts [layer] by the lag ([topOf] maps depth to px). */
    fun apply(layer: GraphicsLayerScope, d: Float, velocity: Float, slotPx: Float, topOf: (Float) -> Float) =
        with(layer) {
            if (velocity == 0f) return@with
            val lag = lag(d, velocity, slotPx)
            if (lag != 0f) translationY += topOf(d + lag) - topOf(d)
        }
}
