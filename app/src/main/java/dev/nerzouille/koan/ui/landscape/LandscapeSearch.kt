package dev.nerzouille.koan.ui.landscape

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import dev.nerzouille.koan.ui.bar.AddressInput
import dev.nerzouille.koan.ui.kit.DesignLab
import dev.nerzouille.koan.ui.kit.rememberPresence
import dev.nerzouille.koan.ui.search.FieldLayout
import dev.nerzouille.koan.ui.search.SearchActions
import dev.nerzouille.koan.ui.search.SearchBackdrop
import dev.nerzouille.koan.ui.search.SearchField
import dev.nerzouille.koan.ui.theme.BarTokens
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.LandscapeTokens
import dev.nerzouille.koan.ui.theme.Motion
import dev.nerzouille.koan.ui.theme.SearchCardTokens

/**
 * Search in landscape: beside the sidebar and the camera, in the 144dp a keyboard leaves. The
 * portrait card stack needs twice that (docs/DESIGN_SYSTEM.md "Landscape search"). [open]: the
 * results show; the field stays while [editing] (the start page with its keyboard put away).
 */
@Composable
internal fun LandscapeSearch(
    editing: Boolean,
    open: Boolean,
    address: String,
    sidebar: SidebarState,
    field: SearchField,
    input: SearchItemsInput,
    actions: SearchActions,
    onSubmit: (String) -> Unit,
    onCancel: () -> Unit,
    behind: BehindSearch,
    place: SearchPlace = SearchPlace.entries[DesignLab.option(DesignLab.LANDSCAPE_SEARCH)],
) {
    val shown = rememberPresence(editing, Motion.SearchScrim)
    if (place == SearchPlace.Sidebar) ExpandedWhile(editing, sidebar)
    if (!shown.composed) return
    val items = if (open && field.current) searchItems(field, input, actions) else emptyList()
    val entry = @Composable { modifier: Modifier ->
        AddressInput(
            initial = address.takeUnless { it == "about:blank" }.orEmpty(),
            field = field,
            complete = input.search::complete,
            completedTitle = { input.search.results.top?.title },
            onSubmit = onSubmit,
            onCancel = onCancel,
            modifier = modifier,
            active = editing,
        )
    }
    val fade = Modifier.graphicsLayer { alpha = shown.progress }
    Box(Modifier.besideSidebar(sidebar)) {
        SearchBackdrop(open, { shown.progress }, behind.grab, behind.toTop, behind.shot)
        if (open) Box(Modifier.fillMaxSize().pointerInput(actions) { detectTapGestures { actions.cancel() } })
        Box(fade.fillMaxSize().aboveKeyboard()) {
            when (place) {
                SearchPlace.RowAbove -> RowAbove(items, entry)
                SearchPlace.Beside -> Beside(items, entry)
                SearchPlace.Sidebar -> if (items.isNotEmpty()) SearchList(items, up = false, RectangleShape, Modifier.fillMaxWidth())
            }
        }
    }
    if (place == SearchPlace.Sidebar) {
        // Exactly over the pill (LandscapeSidebar), as wide.
        Box(fade.padding(start = LandscapeTokens.EdgeInset + sidebar.cutoutExtra, top = LandscapeTokens.TopGap)) {
            // Opaque under it: the field's own grey lets the pill's host through.
            val width = LandscapeTokens.ExpandedWidth - LandscapeTokens.EdgeInset - BarTokens.IconTouch
            entry(Modifier.width(width).background(KoanTheme.colors.Dock, CircleShape))
        }
    }
}

@Composable
private fun BoxScope.RowAbove(items: List<SearchItem>, entry: @Composable (Modifier) -> Unit) {
    Column(Modifier.align(Alignment.BottomCenter)) {
        SearchCardRow(items, Modifier.padding(bottom = LandscapeTokens.SearchRowGap))
        Tray { entry(Modifier.fillMaxWidth()) }
    }
}

@Composable
private fun Beside(items: List<SearchItem>, entry: @Composable (Modifier) -> Unit) {
    Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.Bottom) {
        Box(Modifier.weight(LandscapeTokens.SEARCH_FIELD_SHARE)) { Tray { entry(Modifier.fillMaxWidth()) } }
        val corner = RoundedCornerShape(topStart = SearchCardTokens.Radius, bottomStart = SearchCardTokens.Radius)
        Box(Modifier.weight(1f - LandscapeTokens.SEARCH_FIELD_SHARE).fillMaxHeight(), contentAlignment = Alignment.BottomStart) {
            if (items.isNotEmpty()) SearchList(items, up = true, corner, Modifier.fillMaxWidth())
        }
    }
}

/** The field's surface, resting on the keyboard as in portrait ([FieldLayout]). */
@Composable
private fun Tray(content: @Composable () -> Unit) {
    val shape = RoundedCornerShape(topStart = FieldLayout.TrayRadius, topEnd = FieldLayout.TrayRadius)
    Box(
        Modifier
            .background(KoanTheme.colors.SearchCards.card, shape)
            .pointerInput(Unit) { detectTapGestures { } }
            .padding(FieldLayout.Gap),
    ) { content() }
}

/** Clear of the keyboard and the camera, in layout: the keyboard's inset is never read in composition. */
@Composable
private fun Modifier.aboveKeyboard(): Modifier = this
    .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime).only(WindowInsetsSides.Bottom))
    .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.End))

/** The sidebar expands for its field, and goes back to how it was. */
@Composable
private fun ExpandedWhile(editing: Boolean, sidebar: SidebarState) {
    val widened = remember { booleanArrayOf(false) }
    LaunchedEffect(editing) {
        if (editing && !sidebar.expanded) {
            widened[0] = true
            sidebar.toggle()
        } else if (!editing && widened[0]) {
            widened[0] = false
            if (sidebar.expanded) sidebar.toggle()
        }
    }
}
