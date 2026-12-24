package dev.nerzouille.koan.favicon

import android.graphics.Bitmap

/** Inclusive pixel bounds of an icon's visible part. */
internal data class OpaqueBounds(val left: Int, val top: Int, val right: Int, val bottom: Int) {
    val width get() = right - left + 1
    val height get() = bottom - top + 1
}

/** A bitmap's ARGB pixels, row by row. */
internal fun Bitmap.argbPixels(): IntArray = IntArray(width * height).also { getPixels(it, 0, width, 0, 0, width, height) }

/** Bounds of the pixels that are not (nearly) transparent in [px] (a [w]×[h] ARGB image); null if there are none. */
internal fun opaqueBounds(px: IntArray, w: Int, h: Int): OpaqueBounds? {
    var l = w; var t = h; var r = -1; var b = -1
    for (y in 0 until h) for (x in 0 until w) {
        if ((px[y * w + x] ushr ALPHA_SHIFT) > VISIBLE_ALPHA) {
            if (x < l) l = x
            if (x > r) r = x
            if (y < t) t = y
            if (y > b) b = y
        }
    }
    return if (r < 0) null else OpaqueBounds(l, t, r, b)
}

/** The longer side of a bitmap's visible part, as a share of its own: under 1, it has a see-through margin. */
internal fun Bitmap.visibleShare(): Float {
    val content = opaqueBounds(argbPixels(), width, height) ?: return 1f
    return maxOf(content.width, content.height).toFloat() / maxOf(width, height)
}

/** Nothing to see in it: every pixel see-through (some sites serve such a favicon). */
internal fun Bitmap.isBlank(): Boolean = opaqueBounds(argbPixels(), width, height) == null

/** Alpha at or below this counts as transparent (anti-aliasing haze around a padded icon). */
private const val VISIBLE_ALPHA = 16
private const val ALPHA_SHIFT = 24
