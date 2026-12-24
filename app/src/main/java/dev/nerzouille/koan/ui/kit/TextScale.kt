package dev.nerzouille.koan.ui.kit

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

/**
 * [content]'s text follows the phone's font size up to [max] only: for a place that can't grow (a
 * tab card's header, the tab counter in its square), where larger text would be cut. Everywhere
 * else heights are minimums and text grows freely.
 */
@Composable
internal fun TextScaleAtMost(max: Float, content: @Composable () -> Unit) {
    val density = LocalDensity.current
    val capped = if (density.fontScale <= max) density else Density(density.density, max)
    CompositionLocalProvider(LocalDensity provides capped, content = content)
}
