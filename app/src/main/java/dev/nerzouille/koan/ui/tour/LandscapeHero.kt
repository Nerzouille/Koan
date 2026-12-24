// A drawn illustration: its numbers are proportions of the picture and times in its loop.
@file:Suppress("MagicNumber")

package dev.nerzouille.koan.ui.tour

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.util.lerp
import dev.nerzouille.koan.R
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.TourTokens

private object Turn {
    const val LOOP = 5_200f
    const val AT = 900f
    const val BACK_AT = 4_000f
    const val MS = 750f

    /** Animations off: held sideways, the sidebar out. */
    const val STILL = 2_500f
}

/** The phone turns on its side: the bar at its bottom becomes the sidebar on its left, the K stays upright. */
@Composable
internal fun LandscapeHero() {
    val clock = heroClock(Turn.LOOP, Turn.STILL)
    val palette = KoanTheme.colors
    val k = painterResource(R.drawable.koan_k)
    Spacer(
        Modifier.size(TourTokens.Hero).drawWithCache {
            val h = size.height * 0.94f
            val w = h * 0.5f
            val body = RoundRect(0f, 0f, w, h, CornerRadius(w * 0.17f))
            val outline = Path().apply { addRoundRect(body) }
            val line = Stroke(w * 0.035f)
            onDrawBehind {
                val t = clock()
                val turned = ease(t - Turn.AT) - ease(t - Turn.BACK_AT)
                rotate(90f * turned) {
                    translate((size.width - w) / 2f, (size.height - h) / 2f) {
                        clipPath(outline) {
                            drawRect(palette.Card, size = Size(w, h))
                            bar(w, h, turned, palette.BarField, palette.TextSecondary)
                        }
                        drawPath(outline, palette.TextPrimary, style = line)
                        // The page's middle, over the bar.
                        val at = Offset(w / 2f, (h - barDepth(h, turned)) / 2f)
                        val mark = w * 0.5f
                        rotate(-90f * turned, at) {
                            translate(at.x - mark / 2f, at.y - mark / 2f) { with(k) { draw(Size(mark, mark)) } }
                        }
                    }
                }
            }
        },
    )
}

private fun ease(since: Float): Float = FastOutSlowInEasing.transform((since / Turn.MS).coerceIn(0f, 1f))

private fun barDepth(h: Float, turned: Float): Float = h * lerp(0.15f, 0.3f, turned)

/** The bar along the phone's bottom edge: its address pill upright, the sidebar's rows once [turned]. */
private fun DrawScope.bar(w: Float, h: Float, turned: Float, fill: Color, ink: Color) {
    val depth = barDepth(h, turned)
    val top = h - depth
    drawRect(fill, Offset(0f, top), Size(w, depth))
    val pill = w * 0.1f
    drawRoundRect(
        ink, Offset(w * 0.18f, top + (depth - pill) / 2f), Size(w * 0.64f, pill), CornerRadius(pill / 2f),
        alpha = 0.5f * (1f - turned),
    )
    // Rows of the sidebar: across the phone's short side, so they read left to right once turned.
    repeat(ROWS) { i ->
        val x = w * (0.2f + 0.2f * i)
        val long = depth * if (i == 0) 0.62f else 0.5f
        drawRoundRect(
            ink, Offset(x - pill / 2f, h - depth * 0.18f - long), Size(pill, long), CornerRadius(pill / 2f),
            alpha = (if (i == 0) 0.8f else 0.4f) * turned,
        )
    }
}

private const val ROWS = 4
