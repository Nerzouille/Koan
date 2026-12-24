package dev.nerzouille.koan.ui.search

import dev.nerzouille.koan.privacy.PrivateBookmark
import dev.nerzouille.koan.privacy.PrivateBookmarks
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import dev.nerzouille.koan.data.KoanDao
import dev.nerzouille.koan.data.SpaceWithTabs
import dev.nerzouille.koan.search.Hit
import dev.nerzouille.koan.search.Results
import dev.nerzouille.koan.search.SearchEngine
import dev.nerzouille.koan.search.Shortcut
import dev.nerzouille.koan.search.Source
import dev.nerzouille.koan.search.Suggestions
import dev.nerzouille.koan.search.completion
import dev.nerzouille.koan.search.parseQuery
import dev.nerzouille.koan.search.rank
import dev.nerzouille.koan.ui.overview.SpaceModel
import kotlinx.coroutines.delay

/** The sheet's content for what is typed in [SearchField]. */
@Stable
class SearchState {
    var results by mutableStateOf(Results())
        internal set
    var suggestions by mutableStateOf<List<String>>(emptyList())
        internal set

    /** Whose suggestions they are (the chips' label). */
    var suggestionsFrom by mutableStateOf("")
        internal set

    /** Their engine's site, for its favicon next to the label. */
    var suggestionsHome by mutableStateOf("")
        internal set

    /** Open tabs by most recent use (not the one on screen), for the card stack's empty field. */
    var recent by mutableStateOf<List<Hit>>(emptyList())
        internal set

    /** The completion the field shows for [typed] (from the latest results). */
    fun complete(typed: String): String? = completion(typed, results.top)
}

/**
 * Searches as the owner types: open tabs in every space (not the one on screen), local history
 * and bookmarks (Room), and the engine's suggestions (the default one, or the "@" shortcut's) a
 * moment after typing pauses.
 */
@Composable
fun rememberSearch(
    field: SearchField,
    dao: KoanDao,
    spaces: List<SpaceWithTabs>,
    models: List<SpaceModel>,
    currentTabId: String?,
    engine: SearchEngine,
    shortcuts: List<Shortcut>,
    suggest: Boolean,
    /** Private: no history is read (bookmarks and the private tabs in [spaces] only). */
    private: Boolean = false,
    /** Private's own bookmarks, suggested only while [private] (before the normal ones). */
    privateMarks: List<PrivateBookmark> = emptyList(),
): SearchState {
    val state = remember { SearchState() }
    val latestSpaces by rememberUpdatedState(spaces)
    val latestModels by rememberUpdatedState(models)
    val current by rememberUpdatedState(currentTabId)
    val latestShortcuts by rememberUpdatedState(shortcuts)
    val latestPrivateMarks by rememberUpdatedState(privateMarks)
    LaunchedEffect(field.typed, field.edited, private) {
        val parsed = parseQuery(field.typed, latestShortcuts)
        if (!field.edited || field.typed.isBlank()) {
            state.recent = openTabs(latestSpaces, latestModels, current)
                .sortedByDescending { it.lastUsed }
                .take(dev.nerzouille.koan.search.RECENT_LIMIT)
        }
        if (!field.edited || parsed.picking || parsed.shortcut != null) {
            state.results = Results()
            return@LaunchedEffect
        }
        // Let a burst of typing settle first.
        delay(QUERY_DELAY_MS)
        val q = parsed.rest
        val (visits, marks) = localHits(dao, q, private, latestPrivateMarks)
        val tabs = openTabs(latestSpaces, latestModels, current)
        state.results = rank(q, tabs, visits, marks, parsed.scope)
        field.refresh(state::complete)
    }
    // Suggestions run on their own: local results never wait for them, a failure just shows none.
    LaunchedEffect(field.typed, field.edited, engine, shortcuts, suggest) {
        val parsed = parseQuery(field.typed, shortcuts)
        val shortcut = parsed.shortcut
        // "@yt koan": YouTube's own; a plain search: the default engine's; a scope: none.
        val url = when {
            !suggest || !field.edited || parsed.picking || parsed.scope != null -> null
            shortcut != null -> shortcut.suggestUrl(parsed.rest)
            else -> engine.suggestUrl(parsed.rest)
        }
        if (url == null) {
            state.suggestions = emptyList()
            return@LaunchedEffect
        }
        delay(SUGGEST_DELAY_MS)
        state.suggestions = Suggestions.fetch(parsed.rest, url)
        state.suggestionsFrom = shortcut?.label ?: engine.label
        state.suggestionsHome = shortcut?.home ?: engine.home
    }
    return state
}

/**
 * Every open web page tab in every space as a hit, except [current] (the one on screen). Two tabs
 * on the same page in one space show once ([onePerPage]).
 */
private fun openTabs(spaces: List<SpaceWithTabs>, models: List<SpaceModel>, current: String?): List<Hit> =
    onePerPage(spaces.flatMapIndexed { i, s ->
        val model = models.getOrNull(i)
        (s.stack.flatMap { it.tabs } + s.pinnedTabs + s.essentials)
            .filter { it.url.startsWith("http") && it.koanTabId != current }
            .distinctBy { it.koanTabId }
            .map { t ->
                Hit(
                    t.url, t.title, Source.Tab, lastUsed = t.lastAccessed,
                    payload = TabTarget(i, t.koanTabId, model?.name ?: s.space.name, model?.icon ?: s.space.icon),
                )
            }
    })

/**
 * One row per page and space: the most recently used tab of those on the same page in the same
 * space. The same page in another space stays (its space chip tells them apart).
 */
internal fun onePerPage(tabs: List<Hit>): List<Hit> {
    val kept = tabs.groupBy { it.url to (it.payload as? TabTarget)?.spaceIndex }
        .values.mapTo(HashSet()) { same -> same.maxBy { it.lastUsed } }
    return tabs.filter { it in kept }
}

private const val QUERY_DELAY_MS = 40L
private const val SUGGEST_DELAY_MS = 180L
private const val LIMIT = 40

/**
 * History and bookmark hits for [q]. Private reads no history, and its own bookmarks come first;
 * normal mode never sees Private's bookmarks.
 */
internal suspend fun localHits(dao: KoanDao, q: String, private: Boolean, privateMarks: List<PrivateBookmark>): Pair<List<Hit>, List<Hit>> {
    // The database narrows on the first word; ranking checks every word.
    val first = q.substringBefore(' ')
    val visits = if (private) emptyList() else (if (q.isEmpty()) dao.recentVisits(LIMIT) else dao.searchVisits(first, LIMIT))
        .map { Hit(it.url, it.title, Source.History, visits = it.visitCount, lastUsed = it.lastVisit) }
    val own = if (!private) emptyList() else PrivateBookmarks.search(privateMarks, first, LIMIT)
        .map { Hit(it.url, it.title, Source.Bookmark, lastUsed = it.createdAt) }
    val marks = (own + (if (q.isEmpty()) dao.recentBookmarks(LIMIT) else dao.searchBookmarks(first, LIMIT))
        .map { Hit(it.url, it.title, Source.Bookmark, lastUsed = it.createdAt) })
        .distinctBy { it.url }
    return visits to marks
}
