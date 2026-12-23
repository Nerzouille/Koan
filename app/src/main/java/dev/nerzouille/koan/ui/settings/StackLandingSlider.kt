package dev.nerzouille.koan.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.nerzouille.koan.ui.overview.StackLab
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.SettingsTokens
import java.util.Locale

/**
 * Debug: the stack's landing spring damping ratio, 0.7 (a visible give) to 1.0 (none), to tune by
 * finger. Saved at once; the next landing uses it.
 */
@Composable
internal fun StackLandingSlider(on: Boolean) {
    val palette = KoanTheme.colors
    val ratio = StackLab.landDamping
    Column(Modifier.fillMaxWidth()) {
        SettingsRow(
            null, "Stack landing damping", on,
            subtitle = "How the stack settles on a card: 0.7 gives a little, 1.0 not at all",
            value = String.format(Locale.ROOT, "%.2f", ratio),
        )
        Slider(
            value = ratio,
            onValueChange = { if (on) StackLab.landDamping(Math.round(it * 100f) / 100f) },
            valueRange = StackLab.LAND_DAMPING_MIN..1f,
            steps = 5,
            enabled = on,
            colors = SliderDefaults.colors(
                thumbColor = palette.Primary,
                activeTrackColor = palette.Primary,
                inactiveTrackColor = palette.TextDisabled,
            ),
            modifier = Modifier.padding(horizontal = SettingsTokens.RowInset),
        )
    }
}

/** Settings › Debug: one selector per Design lab switch (ui/kit/DesignLab.kt). */
@Composable
internal fun DesignLabRows(on: Boolean) {
    for (s in dev.nerzouille.koan.ui.kit.DesignLab.switches) {
        SettingsDivider()
        SettingsRow(null, s.title, on, subtitle = "Design lab · ${s.key}")
        val options = s.options.mapIndexed { i, label -> i to label }
        val lab = dev.nerzouille.koan.ui.kit.DesignLab
        Segmented(options, lab.option(s.key), on) { lab.select(s.key, it) }
    }
}
