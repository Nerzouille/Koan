package dev.nerzouille.koan.ui.browser

import android.graphics.Region
import android.view.View
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.LayoutDirection
import mozilla.components.browser.state.selector.selectedTab
import mozilla.components.browser.state.store.BrowserStore
import org.mozilla.geckoview.GeckoView

/**
 * Landscape: tells the page about the camera hole and the gesture bar (`env(safe-area-inset-*)`),
 * live, so a site made for them (`viewport-fit=cover`) keeps its own content clear while the page
 * runs under both.
 *
 * GeckoView does it itself on each layout (`GeckoDisplay.screenOriginChanged` and
 * `safeAreaInsetsChanged`), from [View.gatherTransparentRegion]: Compose's view holder answers that
 * call without passing it on, so inside Compose it never runs. [tellSafeArea] makes the call.
 * The insets are the whole window's, never adjusted here: Gecko takes off what lies outside the
 * page (the hole on the sidebar's side gives the page 0).
 *
 * Sent when the page moves or resizes, when the hole changes side (the same size on a small hole),
 * and as a tab comes up or loads: Gecko drops the call while a new tab's display isn't ready.
 * [on] false = portrait: sent once per tab as it comes up, so none keeps its landscape insets.
 */
@Composable
internal fun SafeAreaRelay(gecko: GeckoView?, store: BrowserStore, on: Boolean) {
    if (gecko == null) return
    val density = LocalDensity.current
    val left = WindowInsets.displayCutout.getLeft(density, LayoutDirection.Ltr)
    val right = WindowInsets.displayCutout.getRight(density, LayoutDirection.Ltr)
    val bar = WindowInsets.navigationBars.getBottom(density)
    val page by store.observeSlice(Unit) { s ->
        s.selectedTab?.let { Triple(it.id, it.content.loading, it.content.firstContentfulPaint) }
    }
    LaunchedEffect(gecko, on, left, right, bar, if (on) page else page?.first) { gecko.tellSafeArea() }
    DisposableEffect(gecko, on) {
        val moved = View.OnLayoutChangeListener { v, _, _, _, _, _, _, _, _ -> (v as GeckoView).tellSafeArea() }
        if (on) gecko.addOnLayoutChangeListener(moved)
        onDispose { gecko.removeOnLayoutChangeListener(moved) }
    }
}

/** After the layout under way: GeckoView reads its place on the screen. */
internal fun GeckoView.tellSafeArea() {
    post { if (isAttachedToWindow) gatherTransparentRegion(Region()) }
}
