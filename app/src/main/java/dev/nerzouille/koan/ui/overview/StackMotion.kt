package dev.nerzouille.koan.ui.overview

import androidx.compose.ui.graphics.GraphicsLayerScope
import kotlin.math.abs
import kotlin.math.min

/**
 * Stack motion (beta.3): while the finger drags the stack, the cards behind lag a little
 * (parallax) and the card in focus tilts back with the finger's speed, like a sheet of card
 * moving through air. Both ease back to flat once the finger lets go (StackState.dragVelocity,
 * critically damped: no bounce). At rest nothing changes. Only graphicsLayer properties.
 *
 * Revived from the 2026-11 Motion feel (removed in 15621c6) with its tuned values. On in dev,
 * debug and staging builds, with a switch in Settings › Debug; release builds follow [IN_RELEASE].
 */
object StackMotion {
    /** Release builds (no Debug switch): flip once the owner has felt it on the phone. */
    const val IN_RELEASE = false

    /** How far back cards lag: this many seconds of the finger's speed, at most [MAX_LAG_SLOTS]. */
    const val LAG_SECONDS = 0.05f
    const val MAX_LAG_SLOTS = 0.25f

    /** The front card's tilt: [TILT]° at [FULL_SPEED] dp/s, never past [TILT_MAX]°. */
    const val TILT = 3f
    const val TILT_MAX = 4f
    const val FULL_SPEED = 2000f

    /** Dragging down tilts the top edge away (negative rotationX). */
    const val TILT_SIGN = -1f

    /** The layer's camera distance for the tilt, × density (the layer's unit is 72 px). */
    const val CAMERA = 12f

    val on: Boolean get() = if (StackLab.available) StackLab.motion else IN_RELEASE

    /**
     * Card lag in slots at depth [d] for a drag at [velocity] px/s, [slotPx] px per slot: 0 for
     * the card in focus and the ones in front, growing to the full lag one card back.
     */
    fun lag(d: Float, velocity: Float, slotPx: Float): Float {
        if (d <= 0f || slotPx <= 0f) return 0f
        return (velocity / slotPx * LAG_SECONDS).coerceIn(-MAX_LAG_SLOTS, MAX_LAG_SLOTS) * min(d, 1f)
    }

    /** Tilt in degrees at depth [d]: full on the card in focus, none one card away. */
    fun tilt(d: Float, velocity: Float, density: Float): Float {
        val near = 1f - abs(d)
        if (near <= 0f || density <= 0f) return 0f
        val speed = (velocity / density / FULL_SPEED).coerceIn(-1f, 1f)
        return TILT_SIGN * speed * min(TILT, TILT_MAX) * near
    }

    /** After the card's own layer: shifts [layer] by the lag ([topOf] maps depth to px) and tilts it. */
    fun apply(layer: GraphicsLayerScope, d: Float, velocity: Float, slotPx: Float, density: Float, topOf: (Float) -> Float) =
        with(layer) {
            if (velocity == 0f) return@with
            val lag = lag(d, velocity, slotPx)
            if (lag != 0f) translationY += topOf(d + lag) - topOf(d)
            val t = tilt(d, velocity, density)
            if (t != 0f) {
                rotationX = t
                cameraDistance = CAMERA * density
            }
        }
}
