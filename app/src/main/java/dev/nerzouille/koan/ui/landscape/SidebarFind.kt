package dev.nerzouille.koan.ui.landscape

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imeAnimationTarget
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import dev.nerzouille.koan.ui.bar.FindCount
import dev.nerzouille.koan.ui.bar.FindInput
import dev.nerzouille.koan.ui.bar.FindUi
import dev.nerzouille.koan.ui.icons.KoanIcons
import dev.nerzouille.koan.ui.kit.KoanIconButton
import dev.nerzouille.koan.ui.kit.blockTouches
import dev.nerzouille.koan.ui.theme.BarTokens
import dev.nerzouille.koan.ui.theme.LandscapeTokens
import kotlinx.coroutines.flow.first

/**
 * Find in page, in the tools' place: the address pill is its field (query, count, ✕), previous and
 * next stand where the tab counter and ⋯ were. Neutral, as the rest of the panel. The sidebar opens
 * for it ([SidebarState.openForFind]): it comes in with that motion.
 */
@Composable
internal fun FindTools(state: SidebarState, find: FindUi) {
    val ink = LocalSidebarInk.current
    Row(
        Modifier
            .size(ToolsPlace.pillWidth, BarTokens.IconTouch)
            .graphicsLayer {
                shape = PillShape(state.open)
                clip = true
            }
            .background(ink.field)
            .graphicsLayer { alpha = part(state.open, LandscapeTokens.GLYPH_GONE, 1f) }
            .padding(start = BarTokens.FieldPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FindInput(find, ink.hint, Modifier.weight(1f))
        FindCount(find.count, ink.hint)
        KoanIconButton(
            KoanIcons.Close, find.onClose, BarTokens.IconTouch, LandscapeTokens.SearchGlyph, ink.glyph,
            contentDescription = "Close find",
        )
    }
    Step(state, KoanIcons.ArrowUp, "Previous match", ToolsPlace::tabsX) { find.onNext(false) }
    Step(state, KoanIcons.ChevronDown, "Next match", ToolsPlace::moreX) { find.onNext(true) }
}

@Composable
private fun Step(state: SidebarState, icon: ImageVector, label: String, x: (Float) -> Dp, onClick: () -> Unit) {
    Box(
        Modifier.graphicsLayer {
            alpha = part(state.open, LandscapeTokens.TABS_FROM, 1f)
            translationX = x(state.open).toPx()
        },
    ) {
        KoanIconButton(
            icon, onClick, BarTokens.IconTouch, LandscapeTokens.Glyph, LocalSidebarInk.current.glyph,
            contentDescription = label,
        )
    }
}

/** The keyboard is up or on its way up; false as soon as it starts going down. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun keyboardComing(): Boolean = WindowInsets.imeAnimationTarget.getBottom(LocalDensity.current) > 0

/**
 * What is under find's field (the tabs, the space row): faded out while [gone], so only the panel's
 * colour is left, and back after. It stays composed, and keeps its scroll; it can't be touched.
 */
@Composable
internal fun GoneWhile(gone: Boolean, modifier: Modifier, content: @Composable ColumnScope.() -> Unit) {
    val shown = animateFloatAsState(if (gone) 0f else 1f, tween(LandscapeTokens.FIND_FADE_MS), label = "under find")
    Box(modifier) {
        Column(
            Modifier.fillMaxSize().graphicsLayer { alpha = shown.value }.then(if (gone) Modifier.clearAndSetSemantics { } else Modifier),
            content = content,
        )
        if (gone) Box(Modifier.matchParentSize().blockTouches())
    }
}

/** The sidebar opens for [find] and goes back to how it was; collapsing it meanwhile closes find. */
@Composable
internal fun FindInSidebar(state: SidebarState, find: FindUi?) {
    val finding = find != null
    val close by rememberUpdatedState(find?.onClose)
    LaunchedEffect(state, finding) {
        state.openForFind(finding)
        if (!finding) return@LaunchedEffect
        snapshotFlow { state.expanded }.first { !it }
        close?.invoke()
    }
}
