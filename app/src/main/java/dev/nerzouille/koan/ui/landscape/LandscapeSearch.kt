package dev.nerzouille.koan.ui.landscape

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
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
                items, enabled = open, private = private,
                Modifier.graphicsLayer {
                    // Once the sidebar under them has nearly gone: never text over text.
                    alpha = ((shown.progress - CARDS_FROM) / (1f - CARDS_FROM)).coerceIn(0f, 1f)
                    translationY = (shown.progress - 1f) * BarTokens.MorphSlide.toPx()
                },
            )
        }
    }
}

/** How far in the field is when the cards start to show. */
private const val CARDS_FROM = 0.6f
