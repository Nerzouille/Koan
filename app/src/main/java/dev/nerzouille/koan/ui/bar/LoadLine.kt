package dev.nerzouille.koan.ui.bar

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import dev.nerzouille.koan.ui.kit.rememberAnimationsOff
import dev.nerzouille.koan.ui.theme.BarTokens
import dev.nerzouille.koan.ui.theme.BrandTokens
import kotlin.math.max
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/** Page load line: progress, fade and the shimmer that runs along it while it waits. */
@Stable
internal class LoadLine {
    val progress = Animatable(0f)
    val alpha = Animatable(0f)
    val shimmer = Animatable(0f)
}

private val ProgressEasing = CubicBezierEasing(0.2f, 0.8f, 0.3f, 1f)

/**
 * Smooth, never backwards: a new load starts from the left, the line eases towards the engine's
 * progress, shimmers while waiting, and on completion runs to the end and fades out.
 */
@Composable
internal fun rememberLoadLine(loading: Boolean, progress: () -> Float): LoadLine {
    val line = remember { LoadLine() }
    val target by rememberUpdatedState(progress)
    // Remove animations: no shimmer loop (it would jump every frame); the line still shows progress.
    val noMotion = rememberAnimationsOff()
    LaunchedEffect(loading) {
        if (loading) {
            if (line.alpha.value < 0.05f) line.progress.snapTo(0f)
            launch { line.alpha.animateTo(1f, tween(BarTokens.PROGRESS_FADE_MS / 2)) }
            if (!noMotion) launch {
                while (true) {
                    line.shimmer.snapTo(0f)
                    line.shimmer.animateTo(1f, tween(BarTokens.SHIMMER_MS, easing = LinearEasing))
                }
            }
            snapshotFlow { target() }.collectLatest { p ->
                val to = max(p, BarTokens.PROGRESS_START).coerceAtLeast(line.progress.value)
                line.progress.animateTo(to, tween(BarTokens.PROGRESS_MS, easing = ProgressEasing))
            }
        } else {
            line.progress.animateTo(1f, tween(BarTokens.PROGRESS_FINISH_MS))
            line.alpha.animateTo(0f, tween(BarTokens.PROGRESS_FADE_MS))
        }
    }
    return line
}

/** The load line's brushes, built once per size: the full-width brand gradient and the shimmer streak. */
internal class LoadLineBrushes(val width: Float, val shimmerPx: Float) {
    val brand = Brush.horizontalGradient(BrandTokens.Colors, startX = 0f, endX = width)
    val shimmer = Brush.horizontalGradient(
        listOf(Color.Transparent, Color.White.copy(alpha = BarTokens.SHIMMER_ALPHA), Color.Transparent),
        startX = 0f, endX = shimmerPx,
    )
}

/** The brand gradient: Koan is working. It spans the filled part, so the blue end leads. */
internal fun DrawScope.drawLoadLine(top: Float, line: LoadLine, alpha: Float, brushes: LoadLineBrushes) {
    val w = size.width * line.progress.value
    if (w < 1f || brushes.width <= 0f) return
    val h = BarTokens.ProgressHeight.toPx()
    val glow = BarTokens.ProgressGlow.toPx()
    // The gradient over the filled part: the full-width brush squeezed to w (no new shader per frame).
    // A soft glow: two wider, fainter passes of the same gradient under the line.
    scale(scaleX = w / brushes.width, scaleY = 1f, pivot = Offset.Zero) {
        val full = brushes.width
        val soft = alpha * BarTokens.PROGRESS_GLOW_ALPHA
        drawRect(brushes.brand, topLeft = Offset(0f, top + h / 2f - glow / 2f), size = Size(full, glow), alpha = soft * OUTER_GLOW)
        drawRect(brushes.brand, topLeft = Offset(0f, top + (h - glow / 2f) / 2f), size = Size(full, glow / 2f), alpha = soft)
        drawRect(brushes.brand, topLeft = Offset(0f, top), size = Size(full, h), alpha = alpha)
    }
    // Shimmer: a lighter streak sweeping the filled part.
    val shimmerPx = brushes.shimmerPx
    val x = line.shimmer.value * (w + shimmerPx) - shimmerPx
    clipRect(right = w) {
        translate(left = x) {
            drawRect(brushes.shimmer, topLeft = Offset(0f, top), size = Size(shimmerPx, h), alpha = alpha)
        }
    }
}

/** The load line along the bottom edge of a page with no dock (beside the landscape sidebar). */
@Composable
internal fun PageLoadLine(loading: Boolean, progress: () -> Float, modifier: Modifier = Modifier) {
    val line = rememberLoadLine(loading, progress)
    Box(
        modifier
            .fillMaxWidth()
            .height(BarTokens.ProgressHeight)
            .graphicsLayer()
            .drawWithCache {
                val brushes = LoadLineBrushes(size.width, BarTokens.ShimmerWidth.toPx())
                onDrawBehind {
                    val a = line.alpha.value
                    if (a > SHOWN) drawLoadLine(0f, line, a, brushes)
                }
            },
    )
}

private const val SHOWN = 0.01f

/** The wider glow, of the inner one's strength. */
private const val OUTER_GLOW = 0.35f
