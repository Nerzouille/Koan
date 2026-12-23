package dev.nerzouille.koan.ui.landscape

import android.graphics.Bitmap
import androidx.compose.ui.graphics.ImageBitmap

/** Under test (Design lab `landscape_search`, same order): where the field and its results go. */
internal enum class SearchPlace {
    /** The field on the keyboard, a row of cards above it. */
    RowAbove,

    /** The field on the keyboard, on the left; the list on the right, the whole height. */
    Beside,

    /** The field where the sidebar's search pill is; the list over the page, the whole height. */
    Sidebar,
}

/** What [LandscapeSearch] blurs behind it: see SearchBackdrop. */
internal class BehindSearch(
    val grab: (suspend () -> Bitmap?)?,
    val toTop: Boolean,
    val shot: (suspend (shrink: Int) -> ImageBitmap?)?,
)
