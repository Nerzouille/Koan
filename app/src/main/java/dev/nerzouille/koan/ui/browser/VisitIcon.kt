package dev.nerzouille.koan.ui.browser

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import dev.nerzouille.koan.engine.Components
import dev.nerzouille.koan.favicon.IconStore
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import mozilla.components.browser.state.selector.findTab
import mozilla.components.browser.state.state.ContentState
import mozilla.components.lib.state.ext.flow

/**
 * Asks the site of the page on screen for a larger icon, if the tab's is small (docs/PRIVACY.md): only
 * while the page is there, loaded, with Koan in front. [target] null: no page on screen. Leaving it
 * (another tab, the overview, another app) cancels the search.
 */
@Composable
fun VisitIcon(components: Components, target: CoverTarget?) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val id = target?.id
    val icon = target?.icon
    LaunchedEffect(id, icon, lifecycle) {
        if (id == null) return@LaunchedEffect
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            components.store.flow().map { it.findTab(id)?.content?.let(::visitedUrl) }.distinctUntilChanged().collectLatest { url ->
                if (url != null && !components.errorPages.isShowing(id)) IconStore.visited(url, icon)
            }
        }
    }
}

/** The page's address once it is loaded and painted; null before that, and always for a private tab. */
internal fun visitedUrl(content: ContentState): String? =
    content.url.takeIf { !content.private && !content.loading && content.firstContentfulPaint }
