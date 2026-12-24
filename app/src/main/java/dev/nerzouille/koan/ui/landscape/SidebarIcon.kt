package dev.nerzouille.koan.ui.landscape

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.min
import dev.nerzouille.koan.favicon.LARGE_ICON_PX
import dev.nerzouille.koan.ui.icons.ZenIcon
import dev.nerzouille.koan.ui.overview.BACKED_ICON
import dev.nerzouille.koan.ui.overview.CardModel
import dev.nerzouille.koan.ui.overview.LetterTile
import dev.nerzouille.koan.ui.overview.LoadedIcon
import dev.nerzouille.koan.ui.overview.rememberIcon
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.LandscapeTokens

/**
 * How large an icon [px] wide is drawn in a [target] square. From [LARGE_ICON_PX] up: in full to 32dp,
 * past that scaled up by [LandscapeTokens.MAX_STRETCH] at most. Under it: at its own size, so it stays
 * sharp, but never under [LandscapeTokens.SMALL_ICON_MIN] of the square (a 16px icon would be a 6dp
 * speck; that far, it is scaled up).
 */
internal fun sharpSize(target: Dp, px: Int, density: Float): Dp =
    if (px >= LARGE_ICON_PX) {
        min(target, maxOf(LandscapeTokens.SharpIcon, Dp(px * LandscapeTokens.MAX_STRETCH / density)))
    } else {
        min(target, maxOf(target * LandscapeTokens.SMALL_ICON_MIN, Dp(px / density)))
    }

/**
 * A site's icon in the sidebar: bare, one rounded square whatever the site gives, nothing behind it.
 * Laid out at [box] and brought to [size] in the layer (read there: it changes without a recomposition
 * or a relayout). The one exception to "nothing behind": a dark see-through icon in dark theme gets
 * its square filled light ([backing] false: the caller's own tile does it, so never two shapes).
 */
@Composable
internal fun SidebarIcon(
    card: CardModel,
    box: Dp,
    size: () -> Dp,
    loaded: LoadedIcon = rememberIcon(card.url, card.icon.takeUnless { card.staticIcon }),
    backing: Boolean = true,
    /** What can be seen of the icon measures [size]: its see-through margin is let out, a small source scaled up. */
    exact: Boolean = false,
) {
    val full = Modifier.graphicsLayer {
        val s = size() / box
        scaleX = s
        scaleY = s
    }
    val glyph = card.icon?.takeIf { card.staticIcon && it.isNotEmpty() }
    if (glyph != null) {
        ZenIcon(glyph, box, tint = KoanTheme.colors.TextPrimary, modifier = full) {
            // One Koan can't draw: the site's own icon, or its letter.
            SidebarIcon(card.copy(icon = null, staticIcon = false), box, size, exact = exact)
        }
        return
    }
    val shape = RoundedCornerShape(box * LandscapeTokens.ICON_CORNER)
    val reveal = loaded.reveal
    Box(Modifier.size(box), contentAlignment = Alignment.Center) {
        if (!loaded.instant) {
            Box(full.graphicsLayer { alpha = 1f - reveal.value; compositingStrategy = CompositingStrategy.ModulateAlpha }) {
                LetterTile(card.url, box, shape, Modifier)
            }
        }
        val icon = loaded.icon ?: return@Box
        val fill = KoanTheme.colors.IconBacking.takeIf { backing && icon.dark && it.isSpecified }
        Box(
            Modifier
                .size(box)
                .graphicsLayer {
                    alpha = reveal.value
                    compositingStrategy = CompositingStrategy.ModulateAlpha
                    // On its light square, the square keeps the full size and the icon shrinks in it.
                    val drawn = when {
                        fill != null -> size()
                        exact -> size() / icon.visible
                        else -> sharpSize(size(), icon.px, density)
                    }
                    val s = drawn / box
                    scaleX = s
                    scaleY = s
                }
                .clip(shape)
                .then(if (fill != null) Modifier.background(fill) else Modifier),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                icon.image,
                contentDescription = null,
                filterQuality = FilterQuality.Medium,
                modifier = if (fill == null) {
                    Modifier.fillMaxSize()
                } else {
                    Modifier.size(box * BACKED_ICON).graphicsLayer {
                        val target = size() * BACKED_ICON
                        val s = sharpSize(target, icon.px, density) / target
                        scaleX = s
                        scaleY = s
                    }
                },
            )
        }
    }
}
