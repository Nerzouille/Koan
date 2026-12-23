package dev.nerzouille.koan.ui.landscape

import androidx.compose.animation.Animatable
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector4D
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.lerp
import dev.nerzouille.koan.data.SidebarTint
import dev.nerzouille.koan.ui.kit.rememberAnimationsOff
import dev.nerzouille.koan.ui.overview.SpaceModel
import dev.nerzouille.koan.ui.overview.SpacePager
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.LandscapeTokens
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.floor

/** The panel's colour for a space's [accent]: opaque, flat. */
internal fun tintedPanel(accent: Color, panel: Color, dark: Boolean): Color =
    accent.copy(alpha = if (dark) LandscapeTokens.TINT_DARK else LandscapeTokens.TINT_LIGHT).compositeOver(panel)

private class Panel(val color: Animatable<Color, AnimationVector4D>) {
    /** The space the colour is for; null until the first one, which never animates. */
    var space: String? = null
}

/**
 * The colour while [pager] turns, from one space's ([colors]) to the next: under the finger, 1:1. A
 * space further away is reached straight from this one, without the colours in between.
 */
internal fun turningColor(pager: SpacePager, colors: List<Color>): Color {
    val from = pager.settled
    val to = pager.target
    val a = if (abs(to - from) > 1) from else floor(pager.pos).toInt()
    val b = if (abs(to - from) > 1) to else a + 1
    val last = colors.lastIndex
    return lerp(colors[a.coerceIn(0, last)], colors[b.coerceIn(0, last)], ((pager.pos - a) / (b - a)).coerceIn(0f, 1f))
}

/**
 * The panel's colour now, to read while drawing only. One colour, always on its way to one target:
 * a new switch starts from whatever shows, so fast ones never stack or flash. Only a change of space
 * while the sidebar is there animates: not the first one (app start, rotation: a new composition),
 * not a theme or settings change, nor a space whose own colour changes. [space] null: not known yet.
 * [tint] null: none (Private). With [SidebarTint.Always], a [pager] turning through [spaces] gives the colour itself ([turningColor]).
 */
@Composable
internal fun rememberPanelColor(
    space: SpaceModel?,
    tint: SidebarTint?,
    spaces: List<SpaceModel> = emptyList(),
    pager: SpacePager? = null,
): () -> Color {
    val palette = KoanTheme.colors
    val still = rememberAnimationsOff()
    val always = tint == SidebarTint.Always
    val tinted = space?.takeIf { tint != null }?.let { tintedPanel(it.colors.accent, palette.Dock, palette.isDark) }
    val rest = tinted?.takeIf { always } ?: palette.Dock
    val panel = remember(palette, tint, space == null) { Panel(Animatable(rest)) }
    val turn = pager.takeIf { always && space != null }
    val colors = remember(spaces, palette) { spaces.map { tintedPanel(it.colors.accent, palette.Dock, palette.isDark) } }
    LaunchedEffect(panel, space?.uuid, tinted) {
        val switched = panel.space != null && panel.space != space?.uuid
        panel.space = space?.uuid
        suspend fun to(color: Color, ms: Int) {
            if (still) panel.color.snapTo(color) else panel.color.animateTo(color, tween(ms))
        }
        if (switched && tinted != null && turn?.moving != true) {
            to(tinted, LandscapeTokens.TINT_IN_MS)
            if (always) return@LaunchedEffect
            delay(LandscapeTokens.TINT_HOLD_MS)
            to(rest, LandscapeTokens.TINT_OUT_MS)
        } else {
            panel.color.snapTo(rest)
        }
    }
    return { if (turn?.moving == true && colors.isNotEmpty()) turningColor(turn, colors) else panel.color.value }
}
