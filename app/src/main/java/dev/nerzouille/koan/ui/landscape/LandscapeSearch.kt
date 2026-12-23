package dev.nerzouille.koan.ui.landscape

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imeAnimationTarget
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsEndWidth
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.windowInsetsStartWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import dev.nerzouille.koan.ui.bar.AddressInput
import dev.nerzouille.koan.ui.kit.Presence
import dev.nerzouille.koan.ui.search.SearchActions
import dev.nerzouille.koan.ui.search.SearchBackdrop
import dev.nerzouille.koan.ui.search.SearchField
import dev.nerzouille.koan.ui.theme.BarTokens
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.LandscapeTokens

/**
 * Search in landscape: the sidebar's pill leaves it, grows and lands at the top of the screen, its
 * results in one row under it, all in the 144dp a keyboard leaves (docs/DESIGN_SYSTEM.md "Landscape
 * search"). [shown]: 0 the pill … 1 the field, both ways; it follows [open]. On the start page the
 * keyboard put away closes it back into the pill while [editing] goes on, Back then leaves the page.
 */
@Composable
internal fun LandscapeSearch(
    shown: Presence,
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
    private: Boolean = false,
) {
    BackHandler(enabled = editing && !open, onBack = onCancel)
    if (!shown.composed) return
    Box(Modifier.fillMaxSize()) {
        SearchBackdrop(open, { shown.progress }, behind.grab, behind.toTop, behind.shot)
        CameraColumns(sidebar.panel, sidebar.onRight) { shown.progress }
        if (open) Box(Modifier.fillMaxSize().pointerInput(actions) { detectTapGestures { actions.cancel() } })
        Column(
            Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                .padding(top = LandscapeTokens.SearchGap),
            verticalArrangement = Arrangement.spacedBy(LandscapeTokens.SearchGap),
        ) {
            AddressInput(
                initial = address.takeUnless { it == "about:blank" }.orEmpty(),
                field = field,
                complete = input.search::complete,
                completedTitle = { input.search.results.top?.title },
                onSubmit = onSubmit,
                // The keyboard put away on the start page takes the focus with it: not a cancel.
                onCancel = { if (!field.keyboardAway) onCancel() },
                modifier = Modifier.padding(horizontal = LandscapeTokens.SearchGap),
                active = open,
                morph = { shown.progress },
                from = sidebar::pill,
                surface = KoanTheme.colors.SearchCards.card,
            )
            val items = if (field.current) searchItems(field, input, actions) else emptyList()
            SearchCardRow(
                items, enabled = open, private = private, height = searchCardHeight(),
                modifier = Modifier.graphicsLayer {
                    // Once the sidebar under them has nearly gone: never text over text.
                    alpha = ((shown.progress - CARDS_FROM) / (1f - CARDS_FROM)).coerceIn(0f, 1f)
                    translationY = (shown.progress - 1f) * BarTokens.MorphSlide.toPx()
                },
            )
        }
    }
}

/**
 * The column beside the camera hole keeps the sidebar's colour while the rest of it is gone: there
 * already on the sidebar's side, coming in with the search on the other one.
 */
@Composable
private fun BoxScope.CameraColumns(color: () -> Color, onRight: Boolean, shown: () -> Float) {
    val hole = WindowInsets.displayCutout
    val column = Modifier.fillMaxHeight()
    val there = Modifier.drawBehind { drawRect(color()) }
    val coming = Modifier.drawBehind { drawRect(color(), alpha = shown().coerceIn(0f, 1f)) }
    Box(column.align(Alignment.CenterStart).windowInsetsStartWidth(hole).then(if (onRight) coming else there))
    Box(column.align(Alignment.CenterEnd).windowInsetsEndWidth(hole).then(if (onRight) there else coming))
}

/** The cards' height over the keyboard: less than usual when a tall one leaves less room, both lines still in. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun searchCardHeight(): Dp = with(LocalDensity.current) {
    // Where the keyboard is going, not where it is: the row is laid out once.
    val keyboard = WindowInsets.imeAnimationTarget.getBottom(this).toDp()
    searchCardHeight(LocalWindowInfo.current.containerSize.height.toDp() - keyboard)
}

/** [over]: what the keyboard leaves of the window. The field, the cards, and the gaps around them fit in it. */
internal fun searchCardHeight(over: Dp): Dp =
    (over - BarTokens.FieldHeight - LandscapeTokens.SearchGap * SEARCH_GAPS)
        .coerceIn(LandscapeTokens.SearchCardMinHeight, LandscapeTokens.SearchCardHeight)

/** Over the field, under it, under the cards. */
private const val SEARCH_GAPS = 3

/** How far in the field is when the cards start to show. */
private const val CARDS_FROM = 0.6f
