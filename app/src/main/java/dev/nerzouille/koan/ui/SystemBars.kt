package dev.nerzouille.koan.ui

import android.view.Window
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat

/*
 * "Hide status bar" (Settings > Display): the page and the overview take the status bar's row,
 * right up to the camera. Everything else (sheets, settings, sign-in) keeps clear of the camera
 * cutout instead, so it looks the same with or without the status bar.
 */

/** The top of the screen nothing may cover: the status bar when shown, else the camera cutout. */
val WindowInsets.Companion.topSafe: WindowInsets
    @Composable get() = statusBars.union(displayCutout).only(WindowInsetsSides.Top)

/** Padding for [WindowInsets.Companion.topSafe]. */
@Composable
fun Modifier.topSafePadding(): Modifier = windowInsetsPadding(WindowInsets.topSafe)

/** The navigation bar when it stands on a side (3 buttons, landscape): nothing to read or touch goes under it, web pages included. */
val WindowInsets.Companion.sideBars: WindowInsets
    @Composable get() = navigationBars.only(WindowInsetsSides.Horizontal)

/** The sides of the screen Koan's own content keeps clear of: [sideBars] and the camera cutout. Colours run under both. */
val WindowInsets.Companion.sideSafe: WindowInsets
    @Composable get() = navigationBars.union(displayCutout).only(WindowInsetsSides.Horizontal)

/** Koan draws under see-through system bars. */
fun Window.behindBars() = WindowCompat.enableEdgeToEdge(this)

/**
 * The system bars' icons, dark on the light theme. Never with activity's own enableEdgeToEdge
 * ([behindBars] instead): it sets the first style it was given again each time the phone turns, so
 * these were white on white after a turn (2026-12-24).
 */
fun Window.barIcons(dark: Boolean) {
    WindowCompat.getInsetsController(this, decorView).apply {
        isAppearanceLightStatusBars = !dark
        isAppearanceLightNavigationBars = !dark
    }
}
