package dev.nerzouille.koan.ui.kit

import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection

/**
 * [src] blurred once by [radiusPx] into a new image (Android 12+: RenderEffect), through two
 * layers the caller keeps: nothing is blurred per frame afterwards.
 */
suspend fun bakeBlur(src: ImageBitmap, radiusPx: Float, blur: GraphicsLayer, out: GraphicsLayer, density: Density): ImageBitmap {
    val size = IntSize(src.width, src.height)
    // Clamp, not Decal: Decal fades the edges to transparent and the page underneath (often a white
    // site) showed through as light strips on the left and right.
    blur.renderEffect = BlurEffect(radiusPx, radiusPx, TileMode.Clamp)
    blur.record(density, LayoutDirection.Ltr, size) { drawImage(src) }
    // A layer's own effect applies when it is drawn, so draw it into a second one to keep the blur.
    out.record(density, LayoutDirection.Ltr, size) { drawLayer(blur) }
    return out.toImageBitmap()
}
