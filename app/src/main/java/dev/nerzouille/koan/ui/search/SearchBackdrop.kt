package dev.nerzouille.koan.ui.search

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import dev.nerzouille.koan.DeviceProfile
import dev.nerzouille.koan.ui.kit.Presence
import dev.nerzouille.koan.ui.kit.bakeBlur
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.SearchCardTokens
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Behind the card stack: what is behind, blurred, under a light scrim (Android 12+), or a stronger
 * scrim alone (Android 11, or until the pixels arrive). A page is grabbed once when the sheet opens
 * ([BehindSearch.grab]) and shrunk; the start page gives its own small copy ([BehindSearch.shot],
 * drawn from the top: it covers the whole screen). Either is blurred once and dropped when the
 * sheet closes: nothing is blurred per frame. [shown]: the sheet's fade.
 *
 * One for both orientations: the phone turned with the search open, the same picture fills the new
 * shape. Blurred this much nobody can tell, and a new one would mean a moment without any.
 */
@Composable
fun SearchBackdrop(
    open: Boolean,
    shown: Presence,
    behind: BehindSearch,
) {
    if (!shown.composed) return
    val grab = behind.grab
    val shot = behind.shot
    val cards = KoanTheme.colors.SearchCards
    val density = LocalDensity.current
    val blurLayer = rememberGraphicsLayer()
    val outLayer = rememberGraphicsLayer()
    // The page, shrunk: grabbed once per opening.
    var small by remember { mutableStateOf<ImageBitmap?>(null) }
    var baked by remember { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(open, grab != null, shot != null) {
        if (!open) {
            small = null
            baked = null
        }
        if (!open || !DeviceProfile.liveBlur) return@LaunchedEffect
        if (grab == null) {
            // The start page: already small (a quarter of the size, as below).
            small = shot?.invoke(SHRINK)
            return@LaunchedEffect
        }
        val page = grab() ?: return@LaunchedEffect
        // A quarter of the size blurs four times less far for the same look, much cheaper.
        small = withContext(Dispatchers.Default) {
            page.scale((page.width / SHRINK).coerceAtLeast(1), (page.height / SHRINK).coerceAtLeast(1))
        }.asImageBitmap()
    }
    LaunchedEffect(small) {
        val src = small ?: return@LaunchedEffect
        val sigma = with(density) { SearchCardTokens.BlurRadius.toPx() } / SHRINK
        baked = bakeBlur(src, cssToRadius(sigma), blurLayer, outLayer, density)
    }
    val image = baked
    val scrim = if (image != null) cards.blurScrim else cards.flatScrim
    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = shown.progress },
    ) {
        if (image != null) Picture(image, belowBar = !behind.toTop && grab != null)
        Box(Modifier.fillMaxSize().drawBehind { drawRect(scrim) })
    }
}

/** [image] where what it shows is ([belowBar]: under the status bar), or filling the screen once the phone has turned. */
@Composable
private fun Picture(image: ImageBitmap, belowBar: Boolean) {
    val orientation = LocalConfiguration.current.orientation
    val turned = remember(image) { orientation } != orientation
    Image(
        image,
        contentDescription = null,
        contentScale = if (turned) ContentScale.Crop else ContentScale.FillWidth,
        alignment = Alignment.TopCenter,
        filterQuality = FilterQuality.Low,
        modifier = Modifier
            .fillMaxSize()
            .then(if (belowBar && !turned) Modifier.windowInsetsPadding(WindowInsets.statusBars) else Modifier),
    )
}

/** A CSS `blur()` (its value is the sigma) as Android's blur radius (sigma ≈ 0.577 × radius + 0.5). */
private fun cssToRadius(sigma: Float): Float = ((sigma - SIGMA_BIAS) / SIGMA_SCALE).coerceAtLeast(1f)

private const val SHRINK = 4
private const val SIGMA_BIAS = 0.5f
private const val SIGMA_SCALE = 0.57735f
