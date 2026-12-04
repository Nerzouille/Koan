package dev.nerzouille.koan.ui.browser

import android.graphics.BlurMaskFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.PathParser
import dev.nerzouille.koan.ui.kit.frameClock
import dev.nerzouille.koan.ui.kit.rememberAnimationsOff
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.PullTokens
import kotlinx.coroutines.flow.collectLatest
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Arc: an opaque backdrop fixed to the screen (from behind the status bar, [statusPx] above this
 * box, down to [PullTokens.ARC_HEIGHT_FRACTION] of [windowHeightPx] below it) that the page
 * uncovers as it slides down, like a card pulled off a surface, and a white K fixed just above the
 * trigger line ([kCenterY]): the page covers it at first and uncovers all of it at the trigger.
 * There the K "locks" (a pop; the haptic is the pull's tick); let go, it spins ([PullSpin]) and
 * always comes to rest upright.
 *
 * Drawn over the page, clipped to what lies outside the page's card shape (the band above it and
 * its two rounded top corners), since GeckoView's surface can't be clipped: the corners show the
 * backdrop, and the card's shadows, drawn on its rounded shape, show only outside it. Corners and
 * shadows grow with the pull and are gone at rest. "Remove animations": no pop, no spin.
 * Floats read at draw time only: nothing recomposes per frame.
 */
@Composable
fun PullBackdrop(state: PullRefresh, statusPx: Float, windowHeightPx: Float, modifier: Modifier = Modifier) {
    val dark = KoanTheme.colors.isDark
    val still = rememberAnimationsOff()
    val spin = remember { PullSpin() }
    val pop = remember { Animatable(1f) }
    SpinAndLock(state, still, spin, pop)
    Box(
        modifier
            .fillMaxSize()
            .drawWithCache {
                val k = koanK()
                val outside = Path()
                val top = -statusPx
                val bottom = windowHeightPx * PullTokens.ARC_HEIGHT_FRACTION
                val w = size.width
                val gradient = arcGradient(w, top, bottom, if (dark) arcDarkColors() else PullTokens.ArcLight)
                val ground = Paint().apply {
                    isDither = true
                    shader = gradient
                }
                // Behind the status bar: the same gradient, faded with the pull (no snap at the end).
                val strip = Paint().apply {
                    isDither = true
                    shader = gradient
                }
                val statusFade = PullTokens.StatusFade.toPx()
                val shadows = (if (dark) PullTokens.CardShadowsDark else PullTokens.CardShadowsLight).map { sh ->
                    ShadowPaint(sh.y.toPx(), sh.color.alpha, cssBlur(sh.blur.toPx()), sh.color)
                }
                val radius = PullTokens.CardRadius.toPx()
                val side = PullTokens.KSize.toPx()
                val gap = PullTokens.KGap.toPx()
                val line = PullTokens.CardHighlightWidth.toPx()
                val highlight = Path()
                onDrawBehind {
                    val p = state.pull.value
                    if (p <= 0.5f) return@onDrawBehind
                    val c = cardIn(p, state.restPx)
                    val r = radius * c
                    // The page scales down from its top centre: thin slivers of backdrop at its sides.
                    val inset = w * (1f - cardScale(p, state.triggerPx)) / 2f
                    val h = size.height
                    outside.outsideCard(top, h, w, p, r, inset)
                    clipPath(outside) {
                        val canvas = drawContext.canvas.nativeCanvas
                        strip.alpha = (MAX_ALPHA * (p / statusFade).coerceIn(0f, 1f)).toInt()
                        canvas.drawRect(0f, top, w, 0f, strip)
                        // Past the backdrop's own height (the slivers), its colours carry on.
                        canvas.drawRect(0f, 0f, w, h, ground)
                        // The card's shadows, on its rounded shape, light from above.
                        if (c > 0f) shadows.forEach { it.draw(canvas, inset, w - inset, p, r, h, c) }
                        // Fixed: only the page hides it.
                        val y = kCenterY(state.triggerPx, side, gap)
                        drawK(k, Offset(w / 2f, y), side * pop.value, spin.angle)
                    }
                    // Dark: a faint light line along the card's top edge, inside the corners.
                    if (dark && c > 0f) {
                        highlight.topEdge(inset, w - inset, p, r, line / 2f)
                        drawPath(highlight, PullTokens.CardHighlight, alpha = c, style = Stroke(line))
                    }
                }
            },
    )
}

/** Dark mode's colours: the calm set, or the bright one if [PullTokens.ARC_DARK_BRIGHT]. */
private fun arcDarkColors(): List<Color> =
    if (PullTokens.ARC_DARK_BRIGHT) PullTokens.ArcDarkBright else PullTokens.ArcDark

/**
 * A CSS linear gradient at [PullTokens.ARC_ANGLE_DEG] over the rect 0…[w] × [top]…[bottom]: its
 * line goes through the centre, long enough that the corners get the first and last colours.
 */
private fun arcGradient(w: Float, top: Float, bottom: Float, colors: List<Color>): Shader {
    val h = bottom - top
    val a = Math.toRadians(PullTokens.ARC_ANGLE_DEG.toDouble())
    val dx = sin(a).toFloat()
    val dy = -cos(a).toFloat()
    val half = (abs(w * dx) + abs(h * dy)) / 2f
    val cx = w / 2f
    val cy = top + h / 2f
    return LinearGradient(
        cx - dx * half, cy - dy * half, cx + dx * half, cy + dy * half,
        colors.map { it.toArgb() }.toIntArray(), PullTokens.ARC_STOPS, Shader.TileMode.CLAMP,
    )
}

/** A CSS blur ([blurPx], sigma = blur / 2) as a [BlurMaskFilter] radius (sigma ≈ 0.577 × radius + 0.5). */
private fun cssBlur(blurPx: Float): Float = ((blurPx / 2f - BLUR_SIGMA_BIAS) / BLUR_SIGMA_SCALE).coerceAtLeast(MIN_BLUR)

private const val BLUR_SIGMA_BIAS = 0.5f
private const val BLUR_SIGMA_SCALE = 0.57735f
private const val MIN_BLUR = 0.5f

/** One of the card's shadows: its rounded shape moved [y] px, blurred, its colour faded in with the pull. */
private class ShadowPaint(private val y: Float, private val alpha: Float, blur: Float, color: Color) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color.toArgb()
        maskFilter = BlurMaskFilter(blur, BlurMaskFilter.Blur.NORMAL)
    }

    fun draw(canvas: android.graphics.Canvas, left: Float, right: Float, p: Float, r: Float, height: Float, c: Float) {
        paint.alpha = (alpha * c * MAX_ALPHA).toInt()
        canvas.drawRoundRect(left, p + y, right, p + y + height, r, r, paint)
    }
}

private const val MAX_ALPHA = 255f

/** The K's turn with the phases, and its pop when the pull locks. "Remove animations": neither. */
@Composable
private fun SpinAndLock(state: PullRefresh, still: Boolean, spin: PullSpin, pop: Animatable<Float, *>) {
    LaunchedEffect(state, still) {
        if (still) return@LaunchedEffect
        snapshotFlow { state.phase }.collectLatest { phase ->
            when (phase) {
                // Let go: the flick, then pushes while it loads.
                PullPhase.Refreshing -> {
                    spin.flick()
                    frameClock { dt -> spin.step(dt, loading = true) }
                }
                // Loaded, or handed to the load line: it coasts on to a full turn, upright.
                PullPhase.Settling -> uprightNow(spin, quick = false)
                // A new pull: upright again before anything else, quickly.
                PullPhase.Pulling -> uprightNow(spin, quick = true)
                // Covered: still, for the next pull.
                PullPhase.Idle -> spin.reset()
            }
        }
    }
    // The lock: past the trigger under the finger, a pop (once per crossing, not when grabbed past it).
    LaunchedEffect(state, still) {
        if (still) return@LaunchedEffect
        var was = Lock(pulling = false, past = false)
        snapshotFlow { Lock(state.phase == PullPhase.Pulling, state.pull.value >= state.triggerPx) }.collectLatest { now ->
            val crossed = now.pulling && was.pulling && now.past && !was.past
            was = now
            if (crossed) {
                pop.animateTo(PullTokens.K_LOCK_POP, tween(PullTokens.K_LOCK_UP_MS))
                pop.animateTo(1f, PullTokens.KLockBack)
            }
        }
    }
}

/** Turns [spin] upright (from wherever and however fast it turns), frame by frame, then returns. */
private suspend fun uprightNow(spin: PullSpin, quick: Boolean) {
    if (spin.atRest) return
    spin.upright(quick)
    var last = withFrameNanos { it }
    while (spin.moving) {
        withFrameNanos { now ->
            spin.step((now - last) / NANOS_PER_MS, loading = false)
            last = now
        }
    }
}

private const val NANOS_PER_MS = 1_000_000f

/** Under the finger (Pulling) and past the trigger, as of the last frame. */
private data class Lock(val pulling: Boolean, val past: Boolean)

/** The white K ([path], in its 108-unit icon viewport) centred on [center], [side] px across, turned [angle]°. */
private fun DrawScope.drawK(path: Path, center: Offset, side: Float, angle: Float) {
    val s = side / K_SPAN
    translate(center.x - K_CENTER.x * s, center.y - K_CENTER.y * s) {
        scale(s, s, pivot = Offset.Zero) {
            rotate(angle, pivot = K_CENTER) { drawPath(path, Color.White) }
        }
    }
}

/** The K of Koan's icon (res/drawable/ic_launcher_monochrome.xml, branding/koan-k-monochrome.svg). */
internal fun koanK(): Path = PathParser().parsePathString(K_PATH).toPath()

/** The K's own box in the 108-unit viewport: about 24 → 83 across, 29 → 83 down. */
private val K_CENTER = Offset(54f, 55f)
private const val K_SPAN = 60f

private const val K_PATH =
    "M24.63,48.24 A4.70,4.70 0 0 1 33.20,44.39 Q40.19,58.52 47.18,72.66 A5.88,5.88 0 1 1 36.47,77.47 " +
        "Q30.55,62.85 24.63,48.24Z M42.77,58.20 A3.09,3.09 0 0 1 38.13,54.16 Q47.61,41.60 57.09,29.03 " +
        "A5.29,5.29 0 1 1 65.05,35.96 Q53.91,47.08 42.77,58.20Z M43.46,62.37 A3.97,3.97 0 0 1 44.21,54.56 " +
        "Q59.51,53.75 74.82,52.95 A8.52,8.52 0 1 1 73.22,69.73 Q58.34,66.05 43.46,62.37Z " +
        "M36.70,58.52 A2.94,2.94 0 1 1 42.58,58.52 A2.94,2.94 0 1 1 36.70,58.52Z"
