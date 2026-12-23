package dev.nerzouille.koan.ui.sheet

import android.view.View
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Constraints
import dev.nerzouille.koan.ui.kit.KoanHaptics
import dev.nerzouille.koan.ui.kit.awaitSlop
import dev.nerzouille.koan.ui.kit.dragUntilUp
import dev.nerzouille.koan.ui.theme.BarTokens
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.SheetTokens
import dev.nerzouille.koan.ui.topSafePadding

/**
 * A sheet's place in landscape when it belongs to the sidebar (the ⋯ menu): a panel as tall as the
 * screen, sliding out from under the sidebar's edge. The same [SheetState] and pages as
 * [KoanSheet]; the sheet's height stands for how far the panel is out. Its pages scroll on their
 * own. A tap beside it (the sidebar too), a drag back towards the sidebar or Back closes it.
 */
@Composable
fun <T : Any> SidePanel(
    state: SheetState,
    nav: SheetNav<T>,
    area: OverlayArea,
    page: @Composable ColumnScope.(T, SheetPageScope) -> Unit,
) {
    val windowPx = LocalWindowInfo.current.containerSize.height
    state.compactCapPx = windowPx.toFloat()
    state.fullCapPx = windowPx.toFloat()
    state.minStepPx = windowPx.toFloat()
    val shown by remember(state) { derivedStateOf { state.open || state.height > 0f } }
    LaunchedEffect(shown) { if (!shown) nav.reset() }
    LaunchedEffect(state, windowPx) { state.refit(intArrayOf(windowPx), 0) }
    if (!shown) return

    BackHandler { if (!nav.pop()) state.animateTo(Detent.Closed) }
    val view = LocalView.current
    val palette = KoanTheme.colors
    Box(
        Modifier
            .fillMaxSize()
            .drawBehind {
                val edge = area.sidebar().toPx()
                drawRect(palette.SheetScrim, Offset(edge, 0f), Size(size.width - edge, size.height), alpha = state.progress)
            }
            .panelDrags(state, view, area)
            .fromSidebar(area, palette.DockShadow),
    ) {
        Box(
            Modifier
                .panelWidth(area)
                .graphicsLayer { translationX = area.sidebar().toPx() - (1f - state.progress) * size.width }
                .background(palette.Dock),
        ) {
            nav.pages.forEachIndexed { i, p ->
                key(i, p) {
                    val back = remember(nav) { { nav.pop(); Unit } }
                    Column(
                        Modifier
                            .fillMaxSize()
                            .graphicsLayer { pushed(i, nav.pos) }
                            .background(palette.Dock)
                            .verticalScroll(rememberScrollState())
                            .topSafePadding()
                            .navigationBarsPadding()
                            .padding(top = SheetTokens.Gap),
                    ) { page(p, SheetPageScope(interactive = state.open && i == nav.depth, onBack = back)) }
                }
            }
        }
    }
}

/** The panel's width: [SheetTokens.PanelWidth], or what the sidebar leaves. */
private fun Modifier.panelWidth(area: OverlayArea): Modifier = layout { measurable, constraints ->
    val width = minOf(SheetTokens.PanelWidth.roundToPx(), constraints.maxWidth - area.left.roundToPx())
    val p = measurable.measure(Constraints.fixed(width, constraints.maxHeight))
    layout(width, constraints.maxHeight) { p.place(0, 0) }
}

/** Seen only past the sidebar's edge, which casts its shadow on the panel. */
private fun Modifier.fromSidebar(area: OverlayArea, shadow: Color): Modifier = drawWithContent {
    val edge = area.sidebar().toPx()
    clipRect(left = edge) {
        this@drawWithContent.drawContent()
        val end = edge + BarTokens.DockShadowHeight.toPx()
        drawRect(Brush.horizontalGradient(listOf(shadow, Color.Transparent), edge, end), Offset(edge, 0f), Size(end - edge, size.height))
    }
}

/** Sideways, the panel follows the finger 1:1 and lands open or closed; up and down is its pages' own scroll. */
private fun Modifier.panelDrags(state: SheetState, view: View, area: OverlayArea): Modifier =
    if (!state.open) this else pointerInput(state, area) {
        val fling = SheetTokens.FlingVelocity.toPx()
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            val tracker = VelocityTracker()
            tracker.addPosition(down.uptimeMillis, down.position)
            val edge = area.sidebar().toPx()
            val beside = down.position.x !in edge..edge + SheetTokens.PanelWidth.toPx()
            val start = awaitSlop(down.id, tracker)
            if (start == null) {
                if (beside) state.animateTo(Detent.Closed)
                return@awaitEachGesture
            }
            if (!start.horizontal) return@awaitEachGesture

            // The sheet's engine works in heights: the screen's height stands for the panel's width.
            val scale = -size.height / SheetTokens.PanelWidth.toPx()
            state.grab()
            state.dragBy(start.change.positionChange().x * scale)
            start.change.consume()
            var released = false
            try {
                val v = dragUntilUp(down.id, tracker) { state.dragBy(it.x * scale) }.x
                released = true
                if (state.release(v * scale, fling)) KoanHaptics.tick(view)
            } finally {
                if (!released) state.release(0f, fling)
            }
        }
    }
