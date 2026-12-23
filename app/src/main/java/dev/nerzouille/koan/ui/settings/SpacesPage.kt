package dev.nerzouille.koan.ui.settings

import androidx.compose.ui.draw.drawBehind
import dev.nerzouille.koan.ui.theme.SpaceColors
import dev.nerzouille.koan.ui.theme.KoanPalette
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animate
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.zIndex
import dev.nerzouille.koan.ui.icons.KoanIcons
import dev.nerzouille.koan.ui.icons.ZenIcon
import dev.nerzouille.koan.ui.kit.KoanHaptics
import dev.nerzouille.koan.ui.kit.ListReorder
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.Motion
import dev.nerzouille.koan.ui.theme.SettingsTokens
import dev.nerzouille.koan.ui.theme.SpacesTokens
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * One space as Settings › Spaces and its edit sheet show it. [gradient]: as Room stores it (ARGB
 * longs); [theme]: the whole theme JSON as Zen syncs it, if any ([dev.nerzouille.koan.data.SpaceTheme]).
 */
@Immutable
data class SpaceItem(
    val uuid: String,
    val name: String,
    val icon: String,
    val gradient: List<Long>,
    val zen: Boolean,
    val tabs: Int,
    val theme: String? = null,
) {
    /** The space's accent, pill and ink in [palette] (docs/DESIGN_SYSTEM.md "Space colours"). */
    fun colors(palette: KoanPalette) = SpaceColors.of(gradient.map { Color(it.toInt()) }, palette)
}

/** Settings › Spaces: the list and what it does. Editing happens on the space sheet (the caller's). */
@Immutable
class SpacesUi(
    val items: List<SpaceItem>,
    /** Makes a space ([SpaceIcons.newName]) and opens its sheet. */
    val onNew: () -> Unit,
    val onOpen: (uuid: String) -> Unit,
    /** Every space's uuid in its new order. */
    val onReorder: (List<String>) -> Unit,
)

/**
 * The space edit sheet (docs/DESIGN_SYSTEM.md "Edit sheet"): every change applies at once, no
 * Save. [spaces]: all of them, for the strip on top; [canDelete]: not the last space.
 */
@Immutable
class SpaceEditUi(
    val item: SpaceItem,
    val spaces: List<SpaceItem>,
    val canDelete: Boolean,
    /** The emoji last picked for a space icon, newest first (the Icon tab's "Recent"). */
    val recentEmoji: List<String>,
    /** The switcher on top: edit another space in the same sheet. */
    val onSwitch: (uuid: String) -> Unit,
    /** The name as typed; the caller keeps the old one while it's empty ([SpaceIcons.nameToSave]). */
    val onRename: (String) -> Unit,
    val onIcon: (String) -> Unit,
    /** One of Zen's presets as a Zen theme; null for "None" (no gradient, the default accent). */
    val onTheme: (dev.nerzouille.koan.data.SpaceTheme?) -> Unit,
    /** Asks first; Undo in the toast. */
    val onDelete: () -> Unit,
    /** The strip's "+": makes a space ([SpaceIcons.newName]) and edits it here; null: no "+". */
    val onNew: (() -> Unit)? = null,
)

/**
 * Settings › Spaces (docs/DESIGN_SYSTEM.md "Settings page"): every space in the phone's order
 * (the switcher's), Zen's and the phone's alike. Tap one for its sheet, hold and drag to reorder,
 * "New space" at the end.
 */
@Composable
internal fun SpacesPage(ui: SpacesUi, on: Boolean, onBack: () -> Unit) {
    SettingsPageFrame("Spaces", on, onBack) {
        SettingsSection("Switcher order")
        ReorderableSpaces(ui, on) { ui.onOpen(it.uuid) }
        SettingsDivider()
        SettingsRow(KoanIcons.Plus, "New space", on, onClick = ui.onNew)
        SettingsFootnote(
            "Hold a space and drag it to change the order. A space from Zen changes in Zen; its place here is the phone's own.",
        )
    }
}

/** Settings' row into Settings › Spaces (nothing when [ui] is null). */
@Composable
internal fun SpacesEntry(ui: SpacesUi?, on: Boolean, onOpen: () -> Unit) {
    if (ui == null) return
    SettingsRow(KoanIcons.Spaces, "Spaces", on, value = ui.items.size.toString(), chevron = true, onClick = onOpen)
    SettingsDivider()
}

/**
 * The list's drag state: the lifted row ([from], [dragPx]), each row's slide (rows) and landing
 * offset (px), and the dropped order until Room has it ([pending]). Kept together so a drop
 * changes them all in one snapshot: no frame with a row at its new place and its old offset.
 */
@Stable
private class SpacesReorder(private val scope: CoroutineScope) {
    var pending by mutableStateOf<List<String>?>(null)
    var from by mutableIntStateOf(-1)
    var dragPx by mutableFloatStateOf(0f)
    var rowPx by mutableFloatStateOf(0f)
    val shifts = mutableStateMapOf<String, Float>()
    val landing = mutableStateMapOf<String, Float>()

    /** Bumped for the dropped row only: its touch state (the pressed highlight held since the long press) starts fresh. */
    val drops = mutableStateMapOf<String, Int>()

    fun target(count: Int) = ListReorder.target(from, dragPx, rowPx, count)

    /** Each row's offset while nothing is lifted (sliding aside, or easing into its slot after a drop). */
    fun offset(uuid: String) = (shifts[uuid] ?: 0f) * rowPx + (landing[uuid] ?: 0f)

    /** Slides the row at [i] aside for the lifted one; a frame left over from before a drop never undoes its reset. */
    suspend fun slide(uuid: String, i: Int, to: Int) {
        if (from < 0) return
        animate(shifts[uuid] ?: 0f, ListReorder.shift(i, from, to).toFloat(), animationSpec = Motion.CardSlot) { v, _ ->
            if (from >= 0) shifts[uuid] = v
        }
    }

    /** All in one snapshot: the new order, no slides, the dropped row where the finger left it, easing in from there. */
    fun drop(uuid: String, order: List<SpaceItem>, onReorder: (List<String>) -> Unit) {
        val start = from
        val end = target(order.size)
        val residual = dragPx - (end - start) * rowPx
        if (end != start) {
            val moved = ListReorder.moved(order, start, end).map { it.uuid }
            pending = moved
            onReorder(moved)
        }
        landing[uuid] = residual
        scope.launch { animate(residual, 0f, animationSpec = Motion.Drop) { v, _ -> landing[uuid] = v } }
        cancel(uuid)
    }

    fun cancel(uuid: String) {
        shifts.clear()
        from = -1
        dragPx = 0f
        drops[uuid] = (drops[uuid] ?: 0) + 1
    }
}

@Composable
private fun ReorderableSpaces(ui: SpacesUi, on: Boolean, onOpen: (SpaceItem) -> Unit) {
    val view = LocalView.current
    val palette = KoanTheme.colors
    val scope = rememberCoroutineScope()
    val drag = remember { SpacesReorder(scope) }
    // Room's own list (its names and icons) in the dropped order until Room has that order too:
    // its writes in between never show (ListReorder.shown).
    val (order, stillPending) = ListReorder.shown(ui.items, drag.pending) { it.uuid }
    if (stillPending != drag.pending) drag.pending = stillPending
    // A row's gesture starts at its first touch and outlives recompositions: it reads the order
    // through this, never the one from when it started (a later drag would lift the wrong row).
    val current by rememberUpdatedState(order)
    val currentUi by rememberUpdatedState(ui)
    val from = drag.from
    val to = if (from >= 0) drag.target(order.size) else -1
    order.forEachIndexed { i, item ->
        key(item.uuid) {
            val lifted = i == from
            val lift = remember { Animatable(0f) }
            LaunchedEffect(from, to) { drag.slide(item.uuid, i, to) }
            LaunchedEffect(lifted) { lift.animateTo(if (lifted) 1f else 0f, if (lifted) Motion.Lift else Motion.Drop) }
            Column(
                Modifier
                    .zIndex(if (lifted || lift.value > 0f) 1f else 0f)
                    .onSizeChanged { drag.rowPx = it.height.toFloat() }
                    .graphicsLayer {
                        translationY = if (lifted) drag.dragPx else drag.offset(item.uuid)
                        val s = 1f + SpacesTokens.LIFT_SCALE * lift.value
                        scaleX = s
                        scaleY = s
                        shadowElevation = SpacesTokens.LiftShadow.toPx() * shadowPart(lift.value)
                        shape = RoundedCornerShape(SettingsTokens.RowRadius)
                    }
                    // Opaque while it has a shadow (a see-through row shows its shadow through it as a grey
                    // ring), then fading out: nothing stays behind the row once it lands.
                    .drawBehind { if (lift.value > 0f) drawRect(palette.Base, alpha = backgroundPart(lift.value)) }
                    .pointerInput(item.uuid, on) {
                        if (!on) return@pointerInput
                        detectDragGesturesAfterLongPress(
                            onDragStart = {
                                drag.from = current.indexOfFirst { it.uuid == item.uuid }
                                drag.dragPx = 0f
                                KoanHaptics.hold(view)
                            },
                            onDrag = { change, amount ->
                                change.consume()
                                val before = drag.target(current.size)
                                drag.dragPx += amount.y
                                if (drag.target(current.size) != before) KoanHaptics.tick(view)
                            },
                            onDragEnd = { drag.drop(item.uuid, current, currentUi.onReorder) },
                            onDragCancel = { drag.cancel(item.uuid) },
                        )
                    },
            ) {
                key(drag.drops[item.uuid] ?: 0) {
                    SettingsRow(
                        null, item.name, on,
                        value = if (item.zen) "From Zen" else tabsLabel(item.tabs),
                        chevron = true,
                        leading = {
                            ZenIcon(item.icon.ifBlank { SpaceIcons.DEFAULT }, SettingsTokens.RowGlyph, tint = item.colors(palette).accent)
                        },
                        onClick = { onOpen(item) },
                    )
                }
                if (i < order.lastIndex) SettingsDivider()
            }
        }
    }
}

/** A lifted row's shadow, by lift: all gone by half-way down, while its background is still opaque. */
internal fun shadowPart(lift: Float) = ((lift - HALF) / HALF).coerceIn(0f, 1f)

/** A lifted row's background, by lift: opaque until its shadow is gone ([shadowPart]), then fading out. */
internal fun backgroundPart(lift: Float) = (lift / HALF).coerceIn(0f, 1f)

private const val HALF = 0.5f

private fun tabsLabel(n: Int) = when (n) {
    0 -> "No tabs"
    1 -> "1 tab"
    else -> "$n tabs"
}
