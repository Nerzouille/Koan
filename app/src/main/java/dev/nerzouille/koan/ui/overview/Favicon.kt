package dev.nerzouille.koan.ui.overview

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import dev.nerzouille.koan.favicon.FaviconDiscovery
import dev.nerzouille.koan.favicon.IconStore
import dev.nerzouille.koan.search.displayHost
import dev.nerzouille.koan.ui.icons.ZenIcon
import dev.nerzouille.koan.ui.kit.TextScaleAtMost
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.LocalPrivateBrowsing
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.mapNotNull

/**
 * The one letter tile (docs/DESIGN_SYSTEM.md "Favicon"), shown until (or instead of) a real favicon,
 * the same everywhere: the site's first letter, white, on a muted tone picked from its host. The
 * colour is also used for the 8% tint of placeholder thumbnails.
 */
data class FaviconLook(val letters: String, val color: Color, val textColor: Color = Color.White)

/** Muted tones, picked by hash so a site always gets the same one. */
private val fallback = listOf(
    0xFF4F6D8F, 0xFF7A5C8E, 0xFF5E8C6A, 0xFF8E6A4F, 0xFF4F8A8B, 0xFF8B4F5E, 0xFF6B6F8F, 0xFF7F7A4A,
).map { Color(it) }

fun faviconLook(url: String): FaviconLook {
    // m.example.com and example.com are one site: same letter, same tone.
    val host = FaviconDiscovery.iconHost(displayHost(url))
    val name = host.split('.').let { if (it.size >= 2) it[it.size - 2] else it.firstOrNull().orEmpty() }
    val letter = name.firstOrNull()?.uppercase() ?: "•"
    return FaviconLook(letter, fallback[(host.hashCode() and 0x7fffffff) % fallback.size])
}

/**
 * A site's icon as it loads: [icon] null while the letter tile stands in, [reveal] its fade over it;
 * [instant] = it was in memory already, so there is no letter and nothing to animate.
 */
@Stable
class LoadedIcon(initial: IconStore.Icon?) {
    val instant = initial != null
    var icon by mutableStateOf(initial)
        internal set
    val reveal = Animatable(if (instant) 1f else 0f)
}

@Composable
fun rememberIcon(url: String, icon: String?): LoadedIcon {
    val private = LocalPrivateBrowsing.current
    val dark = KoanTheme.colors.isDark
    val key = remember(url, icon) { IconStore.keyFor(url, icon) }
    // A white icon can't be seen on light: the letter stays.
    fun IconStore.Icon.shows() = dark || !light
    val loaded = remember(key, dark) { LoadedIcon(key?.let { IconStore.cached(it) }?.takeIf { it.shows() }) }
    // Always there, never under a condition on the icon: setting it would drop the effect, and with
    // it the fade it still has to run (the letter then stays over a loaded icon).
    LaunchedEffect(loaded, private) {
        if (loaded.icon == null && key != null) loaded.icon = IconStore.load(url, icon, private)?.takeIf { it.shows() }
        // Also the rest of a fade cut short (private mode came or went).
        if (loaded.icon != null && loaded.reveal.value < 1f) loaded.reveal.animateTo(1f, tween(FADE_MS))
    }
    // A visit found a larger one (IconStore.visited): it takes the small one's place.
    LaunchedEffect(loaded, private) {
        if (private) return@LaunchedEffect
        IconStore.improved.filter { it == key }.mapNotNull(IconStore::cached).filter { it.shows() }.collect {
            loaded.icon = it
            if (loaded.reveal.value < 1f) loaded.reveal.animateTo(1f, tween(FADE_MS))
        }
    }
    return loaded
}

/**
 * How large an icon [px] wide is drawn in a [target] square: in full, or at its own size when it is
 * smaller. Scaled up (which blurs it) to [floor] at most, where a smaller icon would be a speck.
 */
internal fun sharpSize(target: Dp, px: Int, density: Float, floor: Dp = 0.dp): Dp =
    min(target, maxOf(floor, Dp(px / density)))

/**
 * A tab's icon: the Zen static icon if it has one, else the real favicon (synced inline by Zen or
 * fetched from the site), else a letter tile. An icon already in memory draws in the first frame;
 * one that has to load fades in over the letter tile, so cards never flash empty. A small one is drawn
 * no smaller than [floor].
 */
@Composable
fun Favicon(
    url: String,
    size: Dp,
    modifier: Modifier = Modifier,
    icon: String? = null,
    staticIcon: Boolean = false,
    floor: Dp = 0.dp,
) {
    if (staticIcon && !icon.isNullOrEmpty()) {
        Box(modifier.size(size), contentAlignment = Alignment.Center) {
            // One Koan can't draw: the site's own icon, or its letter.
            ZenIcon(icon, size, tint = KoanTheme.colors.TextPrimary) { Favicon(url, size, floor = floor) }
        }
        return
    }
    val site = rememberIcon(url, icon)
    val reveal = site.reveal
    val shape = RoundedCornerShape(size * 0.28f)
    val backing = KoanTheme.colors.IconBacking
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        val loaded = site.icon
        // Dark icons get a light tile on dark surfaces, like Zen's light sidebar gives them.
        val backed = loaded != null && loaded.dark && backing.isSpecified
        // Composed only when the icon was not in memory; the fade is a layer property, so loading
        // never recomposes per frame.
        if (!site.instant) {
            LetterTile(
                url, size, shape,
                Modifier.graphicsLayer { alpha = 1f - reveal.value; compositingStrategy = CompositingStrategy.ModulateAlpha },
            )
        }
        if (loaded != null) {
            val full = if (backed) size * BACKED_ICON else size
            val drawn = sharpSize(full, loaded.px, LocalDensity.current.density, floor)
            Box(
                Modifier
                    .size(if (backed) size else drawn)
                    .graphicsLayer { alpha = reveal.value; compositingStrategy = CompositingStrategy.ModulateAlpha }
                    .clip(if (backed) shape else RoundedCornerShape(drawn * 0.28f))
                    .then(if (backed) Modifier.background(backing) else Modifier),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    loaded.image,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    filterQuality = FilterQuality.Medium,
                    modifier = Modifier.size(drawn),
                )
            }
        }
    }
}

private const val FADE_MS = 140

/** A dark icon's share of its light backing. */
internal const val BACKED_ICON = 0.72f

@Composable
internal fun LetterTile(url: String, size: Dp, shape: RoundedCornerShape, modifier: Modifier) {
    val look = faviconLook(url)
    Box(
        modifier
            .size(size)
            .clip(shape)
            .background(look.color),
        contentAlignment = Alignment.Center,
    ) {
        TextScaleAtMost(1f) {
            Text(
                look.letters,
                color = look.textColor,
                fontSize = (size.value * 0.55f).sp,
                // The tile is the line: no extra leading pushes the letter off centre.
                lineHeight = (size.value * 0.55f).sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
        }
    }
}
