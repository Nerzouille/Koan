package dev.nerzouille.koan.ui.browser

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import dev.nerzouille.koan.ui.theme.PullTokens
import kotlin.math.abs
import kotlin.math.exp
import kotlin.random.Random

/**
 * The K's turn while the page reloads: [speed] (°/s).
 * Let go: a flick ([flick]) that slows down on its own. While the page still loads: small pushes
 * at uneven intervals, like the load line's shimmer, each one slowing down again and never back
 * to the flick's speed. Then [upright]: it coasts on to a full turn, slowing from the speed it had
 * to a stop, so the K always rests upright (a new pull does the same before anything else).
 * [angle] is read at draw time only.
 */
@Stable
class PullSpin(private val random: Random = Random.Default) {
    var speed by mutableFloatStateOf(0f)
        private set
    var angle by mutableFloatStateOf(0f)
        private set

    /** Time to the next push while loading (ms); none until the flick has slowed. */
    private var untilPush = 0f

    /** On its way upright ([upright]): from this angle, this far, over this long, this far in (ms). */
    private var easing: Upright? = null
    private var easedMs = 0f

    /** It still turns (spinning, or on its way upright). */
    val moving: Boolean get() = speed > 0f || easing != null

    /** Upright and still. */
    val atRest: Boolean get() = !moving && angle == 0f

    fun flick() {
        easing = null
        speed = PullTokens.K_FLICK_DEG_PER_S
        untilPush = nextPushIn() + PullTokens.K_FIRST_PUSH_DELAY_MS
    }

    /**
     * No more pushes: it coasts on to a full turn and stops there, upright. [quick] (a new pull):
     * there within [PullTokens.K_UPRIGHT_MS] whatever its speed, so it's upright once uncovered.
     */
    fun upright(quick: Boolean = false) {
        if (atRest) return
        easing = if (quick) planQuick(angle, speed) else plan(angle, speed)
        easedMs = 0f
    }

    /** The K and the blobs go still (remove animations, or nothing to show). */
    fun stop() {
        speed = 0f
        easing = null
    }

    /** Covered again: the K back upright, for the next pull. */
    fun reset() {
        stop()
        angle = 0f
    }

    /** [dtMs] later; [loading]: the page still loads, so pushes keep coming. */
    fun step(dtMs: Float, loading: Boolean) {
        val e = easing
        if (e != null) {
            val before = e.at(easedMs / e.ms)
            easedMs = (easedMs + dtMs).coerceAtMost(e.ms)
            val u = easedMs / e.ms
            val now = e.at(u)
            angle = if (u >= 1f) 0f else ((e.from + now) % FULL_TURN + FULL_TURN) % FULL_TURN
            speed = if (u >= 1f) 0f else abs(now - before) / dtMs.coerceAtLeast(1f) * MS_PER_S
            if (u >= 1f) easing = null
            return
        }
        speed = decayed(speed, dtMs)
        if (loading) {
            untilPush -= dtMs
            if (untilPush <= 0f) {
                speed = pushed(speed, random.nextFloat())
                untilPush = nextPushIn()
            }
        }
        val turn = speed * dtMs / MS_PER_S
        angle = (angle + turn) % FULL_TURN
    }

    private fun nextPushIn(): Float =
        PullTokens.K_PUSH_MIN_MS + random.nextFloat() * (PullTokens.K_PUSH_MAX_MS - PullTokens.K_PUSH_MIN_MS)

    /**
     * A way to upright: from [from]°, [turn]° on (negative: back), over [ms], leaving at [speed] °/s
     * and stopping at the end (a Hermite curve: no jolt at either end, never past [turn]).
     */
    data class Upright(val from: Float, val turn: Float, val ms: Float, val speed: Float = 0f) {
        /** How far it has turned [u] (0…1) of the way. */
        fun at(u: Float): Float {
            val t = u.coerceIn(0f, 1f)
            val toEnd = -2f * t * t * t + 3f * t * t
            val leave = t * t * t - 2f * t * t + t
            return toEnd * turn + leave * speed * ms / MS_PER_S
        }
    }

    companion object {
        /**
         * How it gets upright from [angle]° at [speed] °/s. Turning fast enough: on forward to the
         * first full turn past where it would coast to, easing out from that very speed (no jolt).
         * Slow or still: to the nearest full turn, either way, in [PullTokens.K_UPRIGHT_MS].
         */
        fun plan(angle: Float, speed: Float): Upright {
            val a = ((angle % FULL_TURN) + FULL_TURN) % FULL_TURN
            if (speed < PullTokens.K_UPRIGHT_SLOW) {
                val turn = if (a > FULL_TURN / 2f) FULL_TURN - a else -a
                return Upright(a, turn, PullTokens.K_UPRIGHT_MS)
            }
            val coast = speed * PullTokens.K_DECAY_MS / MS_PER_S
            var turn = (FULL_TURN - a) % FULL_TURN
            while (turn < coast) turn += FULL_TURN
            // As long as a plain ease-out from [speed] would take (2 × turn / speed), never so long it crawls.
            val ms = (2f * turn / speed * MS_PER_S).coerceAtMost(PullTokens.K_UPRIGHT_MAX_MS)
            return Upright(a, turn, ms, speed)
        }

        /**
         * A new pull: upright within [PullTokens.K_UPRIGHT_MS]. Slow or still: the nearest full turn.
         * Faster: on forward from its speed to the first full turn at least speed × time / 2 away (so
         * the curve never goes past it).
         */
        fun planQuick(angle: Float, speed: Float): Upright {
            if (speed < PullTokens.K_UPRIGHT_SLOW) return plan(angle, speed)
            val a = ((angle % FULL_TURN) + FULL_TURN) % FULL_TURN
            val ms = PullTokens.K_UPRIGHT_MS
            var turn = (FULL_TURN - a) % FULL_TURN
            while (turn < speed * ms / MS_PER_S / 2f) turn += FULL_TURN
            return Upright(a, turn, ms, speed)
        }

        /** [speed] after [dtMs]: it slows like a wheel, exponentially. */
        fun decayed(speed: Float, dtMs: Float): Float = speed * exp(-dtMs / PullTokens.K_DECAY_MS)

        /** A push ([r] 0…1 picks its size), small, never past [PullTokens.K_PUSH_CAP]. */
        fun pushed(speed: Float, r: Float): Float {
            val push = PullTokens.K_PUSH_MIN + r * (PullTokens.K_PUSH_MAX - PullTokens.K_PUSH_MIN)
            return (speed + push).coerceAtMost(maxOf(speed, PullTokens.K_PUSH_CAP))
        }

        private const val MS_PER_S = 1000f
        private const val FULL_TURN = 360f
    }
}
