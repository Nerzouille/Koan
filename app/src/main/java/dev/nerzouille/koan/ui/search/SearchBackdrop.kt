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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import dev.nerzouille.koan.DeviceProfile
import dev.nerzouille.koan.ui.kit.bakeBlur
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.SearchCardTokens
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Behind the card stack: what is behind, blurred, under a light scrim (Android 12+), or a stronger
 * scrim alone (Android 11, or until the pixels arrive). A page is grabbed once when the sheet opens
 * ([grab]) and shrunk; the start page gives its own small copy ([shot], drawn from the top: it
 * covers the whole screen). Either is blurred once and dropped when the sheet closes: nothing is
 * blurred per frame. [progress]: the sheet's fade.
 */
@Composable
fun SearchBackdrop(
    open: Boolean,
    progress: () -> Float,
    grab: (suspend () -> Bitmap?)?,
    toTop: Boolean,
    shot: (suspend (shrink: Int) -> ImageBitmap?)? = null,
) {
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
            Bitmap.createScaledBitmap(page, (page.width / SHRINK).coerceAtLeast(1), (page.height / SHRINK).coerceAtLeast(1), true)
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
            .graphicsLayer { alpha = progress() },
    ) {
        if (image != null) {
            Image(
                image,
                contentDescription = null,
                contentScale = ContentScale.FillWidth,
                alignment = Alignment.TopCenter,
                filterQuality = FilterQuality.Low,
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (toTop || grab == null) Modifier else Modifier.windowInsetsPadding(WindowInsets.statusBars)),
            )
        }
        Box(Modifier.fillMaxSize().drawBehind { drawRect(scrim) })
    }
}

/** A CSS `blur()` (its value is the sigma) as Android's blur radius (sigma ≈ 0.577 × radius + 0.5). */
private fun cssToRadius(sigma: Float): Float = ((sigma - SIGMA_BIAS) / SIGMA_SCALE).coerceAtLeast(1f)

private const val SHRINK = 4
private const val SIGMA_BIAS = 0.5f
private const val SIGMA_SCALE = 0.57735f
