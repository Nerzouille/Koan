package dev.nerzouille.koan.ui.landscape

import android.graphics.Bitmap
import androidx.compose.ui.graphics.ImageBitmap

/** What [LandscapeSearch] blurs behind it: see SearchBackdrop. */
internal class BehindSearch(
    val grab: (suspend () -> Bitmap?)?,
    val toTop: Boolean,
    val shot: (suspend (shrink: Int) -> ImageBitmap?)?,
)
