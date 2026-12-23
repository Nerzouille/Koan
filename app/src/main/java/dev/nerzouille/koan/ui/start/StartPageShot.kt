package dev.nerzouille.koan.ui.start

import androidx.compose.runtime.Stable
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection

/**
 * The start page as it was last drawn, for the search backdrop to blur behind the results: Koan's
 * own content, so no web snapshot is needed. The start page draws through [content] (recording
 * costs what drawing does); [take] makes one small copy when the results open, nothing per frame.
 */
@Stable
class StartPageShot {
    internal var content: GraphicsLayer? = null
    internal var small: GraphicsLayer? = null
    internal var density: Density? = null

    /** How many times the start page was recorded since [content] was bound. */
    internal var recorded = 0

    /** The start page [shrink] times smaller, or null if it has not been drawn within [FRAMES_TO_WAIT] frames. */
    suspend fun take(shrink: Int): ImageBitmap? {
        val c = content
        val out = small
        val d = density
        if (c == null || out == null || d == null) return null
        // The results open in the frame that first draws the start page: a copy taken then is
        // empty on a device (the recording has not reached the screen yet). So the copy waits for
        // a first recording, then one more frame: by then that recording has been shown.
        repeat(FRAMES_TO_WAIT) { if (recorded == 0) withFrameNanos { } }
        if (recorded > 0) withFrameNanos { }
        val size = c.size
        return if (recorded == 0 || size == IntSize.Zero) {
            null
        } else {
            val target = IntSize((size.width / shrink).coerceAtLeast(1), (size.height / shrink).coerceAtLeast(1))
            out.record(d, LayoutDirection.Ltr, target) {
                scale(1f / shrink, 1f / shrink, pivot = Offset.Zero) { drawLayer(c) }
            }
            out.toImageBitmap()
        }
    }
}

/** Draws through [shot]'s layer, so the start page can be copied as drawn. */
internal fun Modifier.drawInto(shot: StartPageShot): Modifier = drawWithContent {
    val layer = shot.content
    if (layer == null) {
        drawContent()
    } else {
        layer.record { this@drawWithContent.drawContent() }
        shot.recorded++
        drawLayer(layer)
    }
}

/** The start page shows at once with the results: its first draw is a frame or two away at most. */
private const val FRAMES_TO_WAIT = 10
