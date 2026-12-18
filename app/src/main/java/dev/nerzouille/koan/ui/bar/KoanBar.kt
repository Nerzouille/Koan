package dev.nerzouille.koan.ui.bar

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import dev.nerzouille.koan.DeviceProfile
import dev.nerzouille.koan.ui.kit.DragHandle
import dev.nerzouille.koan.ui.kit.rememberAnimationsOff
import dev.nerzouille.koan.ui.theme.BarTokens
import dev.nerzouille.koan.ui.theme.Motion
import dev.nerzouille.koan.ui.theme.BrandTokens
import dev.nerzouille.koan.ui.theme.DrawerTokens
import dev.nerzouille.koan.ui.theme.KoanPalette
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.search.FieldLayout
import dev.nerzouille.koan.ui.search.PickerMorph
import dev.nerzouille.koan.ui.theme.SheetTokens
import dev.nerzouille.koan.ui.topSafe
import dev.nerzouille.koan.ui.kit.rememberPresence
import kotlin.math.max
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

private const val OFFSCREEN_PX = 100_000

/**
 * The drawer's full height (px, above the bar's rows): the whole dock stays under
 * DrawerTokens.FULL_MAX_FRACTION of the window (#11, owner 2026-11-26), and below the status bar
 * ([topPx]). [dockPx]: the rows and what is under them. A taller space scrolls inside.
 */
internal fun drawerFullCap(windowPx: Float, topPx: Float, dockPx: Float): Float =
    minOf(windowPx - topPx, windowPx * DrawerTokens.FULL_MAX_FRACTION) - dockPx

/** Space the bar takes at the bottom (above the navigation bar), so screens can end above it. */
fun barZone(overview: Boolean): Dp =
    if (overview) {
        BarTokens.SwitcherRowHeight + BarTokens.AddressRowHeight + BarTokens.BottomMargin
    } else {
        BarTokens.AddressRowHeight + BarTokens.BottomMargin
    }

/**
 * The one bottom bar shared by the page view and the overview: the dock, its own surface (hairline
 * on top, soft upward shadow) with the address row and the page load line on its top edge. As the overview opens ([overview] 0 → 1, read only in draw/layer lambdas) it grows
 * upward and the workspace switcher appears on top; in the overview it grows further into the
 * essentials/pinned drawer. The morphs never relayout per frame: rows are laid out, the surface is drawn.
 *
 * Input: see [barGestures] (up = one level deeper, down = one level back, sideways = tabs or spaces).
 */
@Composable
fun KoanBar(
    overviewOpen: Boolean,
    overview: () -> Float,
    bar: BarGestures,
    loading: Boolean,
    /** The page load's progress 0…1, read only by the load line's animation (it changes every tick). */
    loadProgress: () -> Float,
    /** Page view: how far the dock has slid down as the page scrolls (px); read in a layer. */
    dockHide: () -> Float,
    /** Page view: a field in the page has the keyboard, the dock is not drawn (read in a layer). */
    dockAway: () -> Boolean,
    drawerContent: @Composable (Modifier) -> Unit,
    switcher: @Composable (Modifier) -> Unit,
    address: @Composable (Modifier) -> Unit,
    modifier: Modifier = Modifier,
    /** Private ↔ normal: 0 normal … 1 private, the dock's colour crossfading with the flip (draw only). */
    privateMix: () -> Float = { -1f },
    /**
     * Page view, the New search sheet open: 0 … 1, the dock becomes a tray resting on the keyboard
     * (top corners concentric with the field pill, the cards' surface, edge and shadow). Read in draw only.
     */
    tray: () -> Float = { 0f },
    /** "@": the engine picker's card joining the tray ([PickerMorph]); read in draw only. */
    picker: PickerMorph? = null,
    /**
     * A one-line strip the dock grows by at its top, on the same surface (the update reminder): above
     * the search row in the page dock, above the space chip in the overview. It rises and leaves with
     * the dock's own motion while [stripOpen] changes; never relaid out per frame.
     */
    strip: (@Composable (Modifier) -> Unit)? = null,
    stripOpen: Boolean = false,
    /** Page view: how far the dock has slid away, 0 … 1, so a strip on top of it hides with it (layer). */
    dockHidden: () -> Float = { 0f },
) {
    val view = LocalView.current
    val drawer = bar.drawer
    val palette = KoanTheme.colors
    val line = rememberLoadLine(loading, loadProgress)
    // The dock rises with the keyboard as a layer, in step with its slide (no relayout per frame).
    val keyboard = rememberKeyboardSlide()
    val navigationBars = WindowInsets.navigationBars

    // The drawer's caps from the window: compact keeps the whole dock under ~55% of the screen,
    // full under ~75% (#11), and never above the status bar.
    val density = LocalDensity.current
    val windowPx = LocalWindowInfo.current.containerSize.height.toFloat()
    with(density) {
        val rows = (BarTokens.SwitcherRowHeight + BarTokens.AddressRowHeight).toPx()
        val below = WindowInsets.navigationBars.getBottom(density) + BarTokens.BottomMargin.toPx()
        val top = WindowInsets.topSafe.getTop(density) + SheetTokens.FullTopGap.toPx()
        drawer.compactCapPx = windowPx * SheetTokens.COMPACT_MAX_FRACTION - rows - below
        drawer.fullCapPx = drawerFullCap(windowPx, top, rows + below)
        drawer.minStepPx = SheetTokens.MinDetentStep.toPx()
        bar.scrub.minStepPx = BarTokens.ScrubStepMin.toPx()
        bar.scrub.maxStepPx = BarTokens.ScrubStepMax.toPx()
        bar.scrub.edgePx = BarTokens.ScrubEdge.toPx()
    }
    val gestures = Modifier.barGestures(bar, view)
    // The strip is laid out at its full height, at the top of the rows, while it shows or leaves; until
    // it has risen, what is above it (the drawer, the surface's edge) is held down by what is still to
    // come (layer only). The rows under it never move.
    val stripPresence = rememberPresence(strip != null && stripOpen, Motion.DockSettle)
    val stripLaidOut = strip != null && stripPresence.composed
    fun Density.stripHold(): Float = if (stripLaidOut) BarTokens.StripHeight.toPx() * (1f - stripPresence.progress) else 0f
    // The switcher row shows in the overview, and over the page while scrubbing spaces.
    fun row() = maxOf(overview(), bar.scrub.shown)
    // The dock surface's top edge (draw only).
    fun Density.dockTop(row: Float): Float =
        (if (overviewOpen) drawer.sheetTop() else 0f) + BarTokens.SwitcherRowHeight.toPx() * (1f - row) + stripHold()

    Box(
        modifier
            .fillMaxWidth()
            .graphicsLayer {
                // A strip on top makes the page dock taller: it slides away by that much more as it hides.
                val stripExtra = if (stripLaidOut) BarTokens.StripHeight.toPx() * stripPresence.progress * dockHidden() else 0f
                translationY = (if (overviewOpen) 0f else dockHide() + stripExtra) - keyboard.rise(navigationBars.getBottom(density))
                // Its shadow would show above the keyboard.
                alpha = if (!overviewOpen && dockAway()) 0f else 1f
            },
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .drawWithCache {
                    val normalDock = (if (palette.isDark) KoanPalette.Dark else KoanPalette.Light).Dock
                    val privateDock = (if (palette.isDark) KoanPalette.Night else KoanPalette.Dusk).Dock
                    val shadowPx = BarTokens.DockShadowHeight.toPx()
                    val noBlurShadowPx = DrawerTokens.NoBlurShadowHeight.toPx()
                    val path = Path()
                    val trayPaths = TrayPaths()
                    val cards = palette.SearchCards
                    onDrawBehind {
                        val d = drawer.progress
                        val row = row()
                        val top = dockTop(row)
                        // The search tray, never in the overview.
                        val t = (tray() * (1f - row)).coerceIn(0f, 1f)
                        // The tray's top corners go square as the "@" picker merges onto it.
                        val merged = if (picker != null && t > 0f && picker.drawn()) picker.joined() else 0f
                        // Square under a page, rounded in the overview, a little more as the drawer.
                        val r = BarTokens.DockRadius.toPx() * row * (1f - d) + DrawerTokens.TopRadius.toPx() * d +
                            FieldLayout.TrayRadius.toPx() * t * (1f - merged)
                        // Soft shadow cast upward over the content (page or cards), attached to the
                        // surface's edge: no hairline between them. It wraps the rounded corners.
                        if (t < 1f) drawRect(
                            Brush.verticalGradient(0f to Color.Transparent, 1f to palette.DockShadow, startY = top - shadowPx, endY = top + r),
                            topLeft = Offset(0f, top - shadowPx),
                            size = Size(size.width, shadowPx + r),
                            alpha = 1f - t,
                        )
                        // No blur behind the drawer (Android 11): a taller, softer shadow sets it apart instead.
                        if (!DeviceProfile.liveBlur && d > 0.01f) {
                            drawRect(
                                Brush.verticalGradient(0f to Color.Transparent, 1f to palette.DrawerShadowNoBlur.copy(alpha = palette.DrawerShadowNoBlur.alpha * d), startY = top - noBlurShadowPx, endY = top + r),
                                topLeft = Offset(0f, top - noBlurShadowPx),
                                size = Size(size.width, noBlurShadowPx + r),
                            )
                        }
                        val mix = privateMix()
                        val dock = if (mix in 0f..1f) lerp(normalDock, privateDock, mix) else palette.Dock
                        // The tray's top edge comes down to FieldGap above the field.
                        val trayTop = top + FieldLayout.TrayInset.toPx() * t
                        dockPath(path, trayTop, r)
                        if (t > 0f) {
                            drawSearchTray(trayPaths, path, trayTop, r, lerp(dock, cards.card, t), cards, t, picker)
                        } else {
                            drawPath(path, dock)
                        }
                    }
                }
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = BarTokens.BottomMargin),
        ) {
            if (overviewOpen) {
                drawerContent(
                    (if (drawer.open) Modifier.barGestures(bar, view, drawerArea = true) else Modifier)
                        .graphicsLayer { translationY = stripHold() }
                        .layout { measurable, constraints ->
                        val p = measurable.measure(constraints)
                        layout(p.width, p.height) {
                            // Fully closed, the (invisible) sheet still takes its height so drags know
                            // their distance, but sits off-screen: its pinned list must never catch the
                            // touches meant for the stack behind it. Placement only, no recomposition.
                            val shown = drawer.open || drawer.height > 0f
                            p.place(if (shown) 0 else -OFFSCREEN_PX, 0)
                        }
                    },
                )
            }
            Column {
                if (stripLaidOut && strip != null) {
                    strip(
                        Modifier
                            .height(BarTokens.StripHeight)
                            // Over the (empty) switcher row it sits on in the page dock: its taps first.
                            .zIndex(1f)
                            .graphicsLayer {
                                // On the dock's top edge: over the space chip in the overview, over the
                                // search row in the page dock; it rises with that edge and fades in on it.
                                val p = stripPresence.progress
                                alpha = p * p
                                translationY = BarTokens.SwitcherRowHeight.toPx() * (1f - row()) + stripHold()
                            },
                    )
                }
                Box(
                    (if (overviewOpen) gestures else Modifier)
                        .height(BarTokens.SwitcherRowHeight)
                        .graphicsLayer {
                            val p = maxOf(overview(), bar.scrub.shown)
                            alpha = ((p - 0.35f) / 0.65f).coerceIn(0f, 1f)
                            compositingStrategy = CompositingStrategy.ModulateAlpha
                            translationY = (1f - p) * BarTokens.MorphSlide.toPx()
                        },
                ) {
                    switcher(Modifier.fillMaxSize())
                    if (overviewOpen) {
                        DrawerHandle(onClick = drawer::toggle, modifier = Modifier.align(Alignment.TopCenter))
                    }
                }
                // The same handler instance in both screens: a drag that opens the overview keeps going.
                address(Modifier.height(BarTokens.AddressRowHeight).then(gestures))
            }
        }
        // Page load line on the dock's top edge, page view only. Its own layer: the shimmer runs every
        // frame of a load and must not re-record the dock and its rows.
        Box(
            Modifier
                .matchParentSize()
                .graphicsLayer()
                .drawWithCache {
                    val brushes = LoadLineBrushes(size.width, BarTokens.ShimmerWidth.toPx())
                    onDrawBehind {
                        val row = row()
                        val a = line.alpha.value * (1f - row)
                        if (a > 0.01f) drawLoadLine(dockTop(row), line, a, brushes)
                    }
                },
        )
    }
}

@Composable
private fun DrawerHandle(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier
            .width(BarTokens.HandleWidth * 2)
            .height(BarTokens.HandleTouch)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick),
        contentAlignment = Alignment.TopCenter,
    ) {
        DragHandle()
    }
}

private fun DrawScope.dockPath(path: Path, top: Float, r: Float) = path.apply {
    rewind()
    val radius = CornerRadius(r)
    addRoundRect(
        RoundRect(
            left = 0f, top = top, right = size.width, bottom = size.height,
            topLeftCornerRadius = radius, topRightCornerRadius = radius,
        ),
    )
}

/** Page load line: progress, fade and the shimmer that runs along it while it waits. */
@Stable
private class LoadLine {
    val progress = Animatable(0f)
    val alpha = Animatable(0f)
    val shimmer = Animatable(0f)
}

private val ProgressEasing = CubicBezierEasing(0.2f, 0.8f, 0.3f, 1f)

/**
 * Smooth, never backwards: a new load starts from the left, the line eases towards the engine's
 * progress, shimmers while waiting, and on completion runs to the end and fades out.
 */
@Composable
private fun rememberLoadLine(loading: Boolean, progress: () -> Float): LoadLine {
    val line = remember { LoadLine() }
    val target by rememberUpdatedState(progress)
    // Remove animations: no shimmer loop (it would jump every frame); the line still shows progress.
    val noMotion = rememberAnimationsOff()
    LaunchedEffect(loading) {
        if (loading) {
            if (line.alpha.value < 0.05f) line.progress.snapTo(0f)
            launch { line.alpha.animateTo(1f, tween(BarTokens.PROGRESS_FADE_MS / 2)) }
            if (!noMotion) launch {
                while (true) {
                    line.shimmer.snapTo(0f)
                    line.shimmer.animateTo(1f, tween(BarTokens.SHIMMER_MS, easing = LinearEasing))
                }
            }
            snapshotFlow { target() }.collectLatest { p ->
                val to = max(p, BarTokens.PROGRESS_START).coerceAtLeast(line.progress.value)
                line.progress.animateTo(to, tween(BarTokens.PROGRESS_MS, easing = ProgressEasing))
            }
        } else {
            line.progress.animateTo(1f, tween(BarTokens.PROGRESS_FINISH_MS))
            line.alpha.animateTo(0f, tween(BarTokens.PROGRESS_FADE_MS))
        }
    }
    return line
}

/** The load line's brushes, built once per size: the full-width brand gradient and the shimmer streak. */
private class LoadLineBrushes(val width: Float, val shimmerPx: Float) {
    val brand = Brush.horizontalGradient(BrandTokens.Colors, startX = 0f, endX = width)
    val shimmer = Brush.horizontalGradient(
        listOf(Color.Transparent, Color.White.copy(alpha = BarTokens.SHIMMER_ALPHA), Color.Transparent),
        startX = 0f, endX = shimmerPx,
    )
}

/** The brand gradient: Koan is working. It spans the filled part, so the blue end leads. */
private fun DrawScope.drawLoadLine(top: Float, line: LoadLine, alpha: Float, brushes: LoadLineBrushes) {
    val w = size.width * line.progress.value
    if (w < 1f || brushes.width <= 0f) return
    val h = BarTokens.ProgressHeight.toPx()
    val glow = BarTokens.ProgressGlow.toPx()
    // The gradient over the filled part: the full-width brush squeezed to w (no new shader per frame).
    // A soft glow: two wider, fainter passes of the same gradient under the line.
    scale(scaleX = w / brushes.width, scaleY = 1f, pivot = Offset.Zero) {
        val full = brushes.width
        drawRect(brushes.brand, topLeft = Offset(0f, top + h / 2f - glow / 2f), size = Size(full, glow), alpha = alpha * BarTokens.PROGRESS_GLOW_ALPHA * 0.35f)
        drawRect(brushes.brand, topLeft = Offset(0f, top + h / 2f - glow / 4f), size = Size(full, glow / 2f), alpha = alpha * BarTokens.PROGRESS_GLOW_ALPHA)
        drawRect(brushes.brand, topLeft = Offset(0f, top), size = Size(full, h), alpha = alpha)
    }
    // Shimmer: a lighter streak sweeping the filled part.
    val shimmerPx = brushes.shimmerPx
    val x = line.shimmer.value * (w + shimmerPx) - shimmerPx
    clipRect(right = w) {
        translate(left = x) {
            drawRect(brushes.shimmer, topLeft = Offset(0f, top), size = Size(shimmerPx, h), alpha = alpha)
        }
    }
}
