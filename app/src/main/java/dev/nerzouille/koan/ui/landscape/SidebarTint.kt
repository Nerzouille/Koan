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
import dev.nerzouille.koan.ui.kit.rememberAnimationsOff
import dev.nerzouille.koan.ui.overview.SpaceModel
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.LandscapeTokens
import kotlinx.coroutines.delay

/** The panel's colour under [tint] for a space's [accent]: opaque, flat. */
internal fun tintedPanel(accent: Color, panel: Color, tint: SpaceTint, dark: Boolean): Color =
    accent.copy(alpha = tint.alpha(dark)).compositeOver(panel)

private class Panel(val color: Animatable<Color, AnimationVector4D>) {
    /** The space the colour is for; null until the first one, which never animates. */
    var space: String? = null
}

/**
 * The panel's colour now, to read while drawing only. One colour, always on its way to one target:
 * a new switch starts from whatever shows, so fast ones never stack or flash. Only a change of space
 * while the sidebar is there animates: not the first one (app start, rotation: a new composition),
 * not a theme or lab change, nor a space whose own colour changes. [space] null: not known yet.
 */
@Composable
internal fun rememberPanelColor(space: SpaceModel?, tint: SpaceTint): () -> Color {
    val palette = KoanTheme.colors
    val still = rememberAnimationsOff()
    val tinted = space?.takeIf { tint != SpaceTint.Off }?.let { tintedPanel(it.colors.accent, palette.Dock, tint, palette.isDark) }
    val rest = tinted?.takeIf { tint.always } ?: palette.Dock
    val panel = remember(palette, tint, space == null) { Panel(Animatable(rest)) }
    LaunchedEffect(panel, space?.uuid, tinted) {
        val switched = panel.space != null && panel.space != space?.uuid
        panel.space = space?.uuid
        suspend fun to(color: Color, ms: Int) {
            if (still) panel.color.snapTo(color) else panel.color.animateTo(color, tween(ms))
        }
        if (switched && tinted != null) {
            to(tinted, LandscapeTokens.TINT_IN_MS)
            if (tint.always) return@LaunchedEffect
            delay(LandscapeTokens.TINT_HOLD_MS)
            to(rest, LandscapeTokens.TINT_OUT_MS)
        } else {
            panel.color.snapTo(rest)
        }
    }
    return { panel.color.value }
}
