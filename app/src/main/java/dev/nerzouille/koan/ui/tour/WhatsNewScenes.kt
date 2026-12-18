// Drawn illustrations: their numbers are proportions of the picture and times in its loop.
@file:Suppress("MagicNumber")

package dev.nerzouille.koan.ui.tour

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import dev.nerzouille.koan.R
import dev.nerzouille.koan.ui.kit.animationsOff
import dev.nerzouille.koan.ui.kit.frameClock
import dev.nerzouille.koan.ui.theme.BrandTokens
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.TourTokens
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.sin

/**
 * The small animated picture above a highlight's title (in place of an icon tile), all the same
 * height so the cards line up: [TourHero.Refined] the K turning on its gradient tile,
 * [TourHero.Offline] the Wi-Fi coming back, [TourHero.Widget] the search widget crashing down,
 * [TourHero.Thanks] a contributor's picture. One clock read in layer and draw only.
 */
@Composable
fun HeroPicture(hero: TourHero) {
    Box(Modifier.fillMaxWidth().height(TourTokens.Hero), contentAlignment = Alignment.Center) {
        when (hero) {
            TourHero.Refined -> RefinedHero()
            TourHero.Offline -> OfflineHero()
            TourHero.Widget -> WidgetHero()
            TourHero.Thanks -> ThanksHero()
        }
    }
}

/** A looping clock (ms) read in draw only; animations off: [stillAt], still. */
@Composable
internal fun heroClock(loopMs: Float, stillAt: Float): () -> Float {
    val context = LocalContext.current
    val still = remember { animationsOff(context) }
    var clock by remember { mutableFloatStateOf(if (still) stillAt else 0f) }
    if (!still) LaunchedEffect(Unit) { frameClock { clock = (clock + it) % loopMs } }
    return { clock }
}

/** 0 before [start], 1 after [start] + [duration], eased in between. */
private fun phase(t: Float, start: Float, duration: Float, easing: Easing = FastOutSlowInEasing): Float =
    easing.transform(((t - start) / duration).coerceIn(0f, 1f))

/** 0 → 1 → 0 over [duration] from [start] (a half sine). */
private fun bump(t: Float, start: Float, duration: Float): Float {
    val x = (t - start) / duration
    return if (x <= 0f || x >= 1f) 0f else sin(x * PI.toFloat())
}

/** A diagonal band of light crossing the content once ([p] 0 … 1), on its own pixels only. */
internal fun DrawScope.shine(p: Float, strength: Float = 0.75f) {
    if (p <= 0.001f || p >= 0.999f) return
    val band = size.width * 0.4f
    val x = -band + (size.width + 2f * band) * p
    val w = Color.White
    drawRect(
        Brush.linearGradient(
            listOf(w.copy(alpha = 0f), w.copy(alpha = strength), w.copy(alpha = 0f)),
            start = Offset(x - band, 0f),
            end = Offset(x + band * 0.3f, size.height),
        ),
        blendMode = BlendMode.SrcAtop,
    )
}

// ---- Refined: the K turns once on its tile, then a shine crosses it ----

@Composable
private fun RefinedHero() {
    val clock = heroClock(3_800f, 3_000f)
    val dark = KoanTheme.colors.isDark
    Box(
        Modifier
            .size(TourTokens.HeroTile)
            .clip(RoundedCornerShape(TourTokens.HeroTileRadius))
            .drawBehind {
                drawRect(Brush.linearGradient(BrandTokens.Colors, Offset.Zero, Offset(size.width, size.height)))
                if (dark) drawRect(Color.Black, alpha = TourTokens.WELCOME_DIM_DARK)
                val r = size.minDimension * 0.45f
                drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.3f), Color.Transparent), center, r), r, center)
            },
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painterResource(R.drawable.koan_k),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize(0.62f)
                .graphicsLayer {
                    val t = clock()
                    rotationY = phase(t, 0f, 1_300f) * 360f
                    val lift = phase(t, 0f, 650f) - phase(t, 650f, 650f)
                    translationY = -lift * size.height * 0.06f
                    cameraDistance = 14f * density
                    compositingStrategy = CompositingStrategy.Offscreen
                }
                .drawWithContent {
                    drawContent()
                    shine(phase(clock(), 1_350f, 1_100f, LinearOutSlowInEasing))
                },
        )
    }
}

// ---- Offline: the Wi-Fi lights up again, arc by arc, on a warm glow ----

private val Amber = TourTokens.OfflineAmber
private val WarmPink = TourTokens.OfflinePink

@Composable
private fun OfflineHero() {
    val clock = heroClock(4_000f, 2_200f)
    val palette = KoanTheme.colors
    val idle = palette.TextSecondary.copy(alpha = 0.35f)
    Spacer(
        Modifier.size(TourTokens.HeroTile).drawWithCache {
            val warm = Brush.linearGradient(listOf(Amber, WarmPink), Offset(0f, size.height * 0.2f), Offset(size.width, size.height * 0.8f))
            val glowR = size.minDimension * 0.55f
            val center = Offset(size.width / 2f, size.height / 2f)
            val glow = Brush.radialGradient(
                listOf(Amber.copy(alpha = if (palette.isDark) 0.28f else 0.32f), WarmPink.copy(alpha = 0.12f), Color.Transparent),
                center,
                glowR,
            )
            val stroke = size.width * 0.075f
            val base = Offset(size.width / 2f, size.height * 0.68f)
            val radii = listOf(0.18f, 0.32f, 0.46f).map { it * size.width }
            onDrawBehind {
                val t = clock()
                val out = phase(t, 3_300f, 500f)
                drawCircle(glow, glowR, center, alpha = 1f - out * 0.6f)
                // The dot, then each arc: grey, then warm as it lights.
                val dot = phase(t, 300f, 250f) * (1f - out)
                drawCircle(idle, stroke * 0.7f, base)
                drawCircle(warm, stroke * 0.7f, base, alpha = dot)
                radii.forEachIndexed { i, r ->
                    val lit = phase(t, 600f + i * 300f, 280f) * (1f - out)
                    // The last arc lands with a little bounce.
                    val pop = if (i == radii.lastIndex) 1f + 0.12f * bump(t, 1_200f, 420f) else 1f
                    val topLeft = Offset(base.x - r * pop, base.y - r * pop)
                    val arcSize = Size(2f * r * pop, 2f * r * pop)
                    drawArc(idle, 225f, 90f, false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
                    drawArc(warm, 225f, 90f, false, topLeft, arcSize, alpha = lit, style = Stroke(stroke, cap = StrokeCap.Round))
                }
                // A small check: the page is back.
                val check = phase(t, 1_650f, 350f) * (1f - out)
                if (check > 0f) {
                    val c = Offset(size.width * 0.8f, size.height * 0.78f)
                    val r = size.width * 0.13f * (0.6f + 0.4f * check + 0.08f * bump(t, 1_650f, 500f))
                    drawCircle(warm, r, c, alpha = check)
                    val path = Path().apply {
                        moveTo(c.x - r * 0.42f, c.y + r * 0.02f)
                        lineTo(c.x - r * 0.1f, c.y + r * 0.34f)
                        lineTo(c.x + r * 0.45f, c.y - r * 0.3f)
                    }
                    drawPath(path, Color.White.copy(alpha = check), style = Stroke(r * 0.22f, cap = StrokeCap.Round))
                }
            }
        },
    )
}

// ---- Widget: the search widget crashes down, squashes, settles, then shines ----

private object Drop {
    const val LOOP = 4_400f
    const val FALL = 420f
    const val SHINE_AT = 1_500f
    const val SHINE = 900f
    const val OUT = 3_800f
    const val OUT_MS = 350f
}

@Composable
private fun WidgetHero() {
    val clock = heroClock(Drop.LOOP, 2_600f)
    val palette = KoanTheme.colors
    val dark = palette.isDark
    val k = painterResource(R.drawable.koan_k)
    val measurer = rememberTextMeasurer()
    Spacer(
        Modifier.fillMaxWidth(TourTokens.HERO_WIDGET_WIDTH).height(TourTokens.Hero).drawWithCache {
            val pillH = size.height * 0.36f
            val pillW = size.width
            val pillTop = size.height * 0.5f - pillH / 2f
            val hint = measurer.measure("Search or type URL", TextStyle(fontSize = (pillH * 0.27f).toSp(), color = palette.TextSecondary))
            val look = PillLook(
                fill = if (dark) TourTokens.ScenePillDark else Color.White,
                border = if (dark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f),
                glyph = palette.TextSecondary,
                hint = hint,
                k = k,
            )
            val pill = Path().apply { addRoundRect(RoundRect(0f, 0f, pillW, pillH, CornerRadius(pillH / 2f))) }
            val dust = listOf(-1f to 0.6f, -1f to 1f, 1f to 0.7f, 1f to 1.1f, -1f to 0.35f, 1f to 0.4f)
            onDrawBehind {
                val t = clock()
                val out = phase(t, Drop.OUT, Drop.OUT_MS)
                // Falling: gravity (ease in), from above the picture to the floor.
                val fall = (t / Drop.FALL).coerceIn(0f, 1f).let { it * it }
                val landed = t >= Drop.FALL
                val since = t - Drop.FALL
                // After the hit: a damped bounce, a dip and a wobble. The dip scales both axes the same
                // way: the pill holds the K, which is never stretched (koan-identity §5).
                val bounce = if (landed) abs(sin(since / 150f)) * exp(-since / 220f) * pillH * 0.35f else 0f
                val squash = if (landed) 0.22f * exp(-since / 90f) else 0f
                val tilt = if (landed) sin(since / 70f) * 4f * exp(-since / 260f) else -3f
                val y = if (landed) pillTop - bounce else -pillH * 1.6f + (pillTop + pillH * 1.6f) * fall
                val alpha = (if (landed) 1f else 0.4f + 0.6f * fall) * (1f - out)
                val floor = pillTop + pillH
                // The shadow on the floor, darker as it gets closer.
                val near = if (landed) 1f - bounce / (pillH * 0.35f + 1f) * 0.4f else fall
                drawOval(
                    Color.Black.copy(alpha = (if (dark) 0.35f else 0.14f) * near * (1f - out)),
                    Offset(pillW * (0.5f - 0.45f * near), floor + pillH * 0.05f),
                    Size(pillW * 0.9f * near, pillH * 0.22f),
                )
                if (landed) dustPuff(dust, since, pillW, pillH, floor, palette.TextSecondary)
                translate(0f, y) {
                    rotate(tilt, Offset(pillW / 2f, pillH)) {
                        scale(1f - squash * 0.5f, 1f - squash * 0.5f, Offset(pillW / 2f, pillH)) {
                            widgetPill(pill, look, pillW, pillH, alpha)
                            clipPath(pill) { shine(phase(t, Drop.SHINE_AT, Drop.SHINE, LinearOutSlowInEasing), 0.6f) }
                        }
                    }
                }
            }
        },
    )
}

/** Dust puffing out sideways on impact, [since] ms after it, gone after 700 ms. */
private fun DrawScope.dustPuff(dust: List<Pair<Float, Float>>, since: Float, w: Float, h: Float, floor: Float, color: Color) {
    if (since >= 700f) return
    val d = since / 700f
    dust.forEach { (side, speed) ->
        val x = w / 2f + side * (w * 0.42f + w * 0.18f * speed * d)
        drawCircle(color.copy(alpha = 0.35f * (1f - d)), h * 0.07f * (1f + d), Offset(x, floor - h * 0.08f * speed * d))
    }
}

private class PillLook(val fill: Color, val border: Color, val glyph: Color, val hint: TextLayoutResult, val k: Painter)

/** The widget's bar, as on the home screen: the K, "Search or type URL", the mic and the QR icon. */
private fun DrawScope.widgetPill(pill: Path, look: PillLook, w: Float, h: Float, alpha: Float) {
    drawPath(pill, look.fill, alpha = alpha)
    drawPath(pill, look.border, alpha = alpha, style = Stroke(1.5f))
    val kSize = h * 0.52f
    translate(h * 0.32f, (h - kSize) / 2f) { with(look.k) { draw(Size(kSize, kSize), alpha = alpha) } }
    drawText(look.hint, topLeft = Offset(h * 0.32f + kSize + h * 0.24f, (h - look.hint.size.height) / 2f), alpha = alpha)
    val glyph = look.glyph.copy(alpha = alpha)
    val stroke = Stroke(h * 0.045f)
    val cy = h / 2f
    val micX = w - h * 1.25f
    drawRoundRect(glyph, Offset(micX - h * 0.07f, cy - h * 0.2f), Size(h * 0.14f, h * 0.26f), CornerRadius(h * 0.07f), style = stroke)
    drawLine(glyph, Offset(micX, cy + h * 0.1f), Offset(micX, cy + h * 0.2f), stroke.width)
    val qx = w - h * 0.6f
    val q = h * 0.16f
    drawRoundRect(glyph, Offset(qx - q, cy - q), Size(q * 2f, q * 2f), CornerRadius(q * 0.35f), style = stroke)
    drawRect(glyph, Offset(qx - q * 0.35f, cy - q * 0.35f), Size(q * 0.7f, q * 0.7f))
}
