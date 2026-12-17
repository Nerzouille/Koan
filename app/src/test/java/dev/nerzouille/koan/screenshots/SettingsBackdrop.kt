package dev.nerzouille.koan.screenshots

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.nerzouille.koan.ui.settings.settingsWash
import dev.nerzouille.koan.ui.theme.KoanTheme

/** A settings page as SettingsScreen shows it: on Base, under the brand wash. */
@Composable
fun SettingsBackdrop(content: @Composable () -> Unit) {
    val palette = KoanTheme.colors
    Box(Modifier.fillMaxSize().background(palette.Base).settingsWash(palette.isDark)) { content() }
}
