package dev.nerzouille.koan.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import dev.nerzouille.koan.ui.bar.SpaceScrub
import dev.nerzouille.koan.ui.bar.WorkspaceSwitcher
import dev.nerzouille.koan.ui.icons.KoanIcons
import dev.nerzouille.koan.ui.kit.KoanHaptics
import dev.nerzouille.koan.ui.kit.KoanIconButton
import dev.nerzouille.koan.ui.overview.SpaceModel
import dev.nerzouille.koan.ui.overview.SpacePager
import dev.nerzouille.koan.ui.theme.BarTokens
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.SheetTokens
import dev.nerzouille.koan.ui.theme.SpacesTokens

/**
 * The dock's space switcher ([WorkspaceSwitcher]) on top of the space sheet, with the dock's own
 * glide ([SpaceScrub]: slide space by space, a tick each, the switch on release) and taps. Its
 * selection is the edited space: a glide or tap switches which space the sheet edits, never the
 * active space. Centred when it fits, the selection kept centred when it doesn't (the switcher's
 * own layout). A "+" at its end makes a space and edits it here ([SpaceEditUi.onNew]).
 */
@Composable
internal fun SheetSpaceSwitcher(ui: SpaceEditUi, interactive: Boolean) {
    val palette = KoanTheme.colors
    val scope = rememberCoroutineScope()
    val view = LocalView.current
    val density = LocalDensity.current
    val index = ui.spaces.indexOfFirst { it.uuid == ui.item.uuid }.coerceAtLeast(0)
    val pager = remember { SpacePager(index, scope) }
    val scrub = remember { SpaceScrub(scope) }
    pager.count = ui.spaces.size
    with(density) {
        scrub.minStepPx = BarTokens.ScrubStepMin.toPx()
        scrub.maxStepPx = BarTokens.ScrubStepMax.toPx()
        scrub.edgePx = BarTokens.ScrubEdge.toPx()
    }
    // The sheet opened on, or switched to, another space from outside (a tap lands as a target first).
    LaunchedEffect(index) { if (pager.target != index) pager.snapTo(index) }
    val latest by rememberUpdatedState(ui)
    LaunchedEffect(pager) {
        snapshotFlow { pager.target }.collect { t ->
            latest.spaces.getOrNull(t)?.uuid?.takeIf { it != latest.item.uuid }?.let(latest.onSwitch)
        }
    }
    val models = ui.spaces.map { it.model(palette) }
    Row(
        Modifier
            .fillMaxWidth()
            .height(SpacesTokens.StripHeight)
            .clip(RoundedCornerShape(SheetTokens.GroupRadius))
            .background(palette.GroupedRow),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val glide = if (interactive) Modifier.glide(pager, scrub) { KoanHaptics.tick(view) } else Modifier
        val end = if (ui.onNew == null) SpacesTokens.StripPadding else 0.dp
        Box(Modifier.weight(1f).fillMaxHeight().then(glide)) {
            WorkspaceSwitcher(
                models, pager, enabled = interactive,
                modifier = Modifier.fillMaxSize().padding(start = SpacesTokens.StripPadding, end = end),
                pos = { if (scrub.shown > 0f) scrub.pos else pager.pos },
                from = { if (scrub.shown > 0f) scrub.index else pager.settled },
                to = { if (scrub.shown > 0f) scrub.index else pager.target },
            )
        }
        // "+": a new space, edited here at once (creating otherwise lives in Settings › Spaces).
        ui.onNew?.let { onNew ->
            KoanIconButton(
                KoanIcons.Plus, onNew, touch = SpacesTokens.StripHeight, glyph = SheetTokens.RowGlyph,
                tint = palette.TextSecondary, interactive = interactive, contentDescription = "New space",
            )
        }
    }
}

/** A sideways slide on the strip: the dock's scrub, from the first move (no hold: the strip is only a switcher). */
internal fun Modifier.glide(pager: SpacePager, scrub: SpaceScrub, tick: () -> Unit) = pointerInput(pager, scrub) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        val slop = awaitHorizontalTouchSlopOrCancellation(down.id) { change, _ -> change.consume() } ?: return@awaitEachGesture
        scrub.begin(pager.settled, pager.count, slop.position.x, size.width.toFloat())
        horizontalDrag(slop.id) { change ->
            if (scrub.dragBy(change.positionChange().x)) tick()
            change.consume()
        }
        scrub.end()?.let { pager.snapTo(it) }
    }
}

private fun SpaceItem.model(palette: dev.nerzouille.koan.ui.theme.KoanPalette) = SpaceModel(
    uuid = uuid,
    name = name,
    icon = icon,
    gradient = gradient.map { Color(it.toInt()) },
    colors = colors(palette),
    essentials = emptyList(),
    pinned = emptyList(),
    stack = emptyList(),
    zen = zen,
)
