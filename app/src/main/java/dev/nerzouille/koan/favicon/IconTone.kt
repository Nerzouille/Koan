package dev.nerzouille.koan.favicon

import android.graphics.Bitmap
import android.graphics.Color

/**
 * How an icon stands out from what is behind it. [dark]: mostly dark, average luminance of its opaque
 * pixels below ~0.25; not a full dark square with something light drawn on it (most touch icons), which
 * shows by itself. [light]: next to nothing in it but white.
 */
internal class IconTone(val dark: Boolean, val light: Boolean)

internal fun Bitmap.tone(): IconTone {
    val px = argbPixels()
    var sum = 0.0
    var n = 0
    var light = 0
    var white = 0
    for (c in px) {
        if (Color.alpha(c) < OPAQUE) continue
        val l = (0.2126 * ((c shr 16) and 0xFF) + 0.7152 * ((c shr 8) and 0xFF) + 0.0722 * (c and 0xFF)) / 255.0
        sum += l
        if (l > LIGHT) light++
        if (l > WHITE) white++
        n++
    }
    val drawnSquare = n >= px.size * FULL_SHARE && light >= n * LIGHT_SHARE
    return IconTone(dark = n > 0 && sum / n < DARK && !drawnSquare, light = n > 0 && white >= n * WHITE_SHARE)
}

/** Alpha from which a pixel counts. */
private const val OPAQUE = 128
private const val DARK = 0.25
private const val LIGHT = 0.5
private const val LIGHT_SHARE = 0.03
/** A square icon, rounded corners allowed for. */
private const val FULL_SHARE = 0.9
/** All white but for a few stray pixels. */
private const val WHITE = 0.9
private const val WHITE_SHARE = 0.98
