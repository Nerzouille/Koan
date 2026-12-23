package dev.nerzouille.koan.ui.landscape

import dev.nerzouille.koan.search.displayHost
import dev.nerzouille.koan.search.Hit
import dev.nerzouille.koan.search.Parsed
import dev.nerzouille.koan.search.Scope
import dev.nerzouille.koan.search.SearchEngine
import dev.nerzouille.koan.search.Shortcut
import dev.nerzouille.koan.search.Source
import dev.nerzouille.koan.search.StackCard
import dev.nerzouille.koan.search.StackInput
import dev.nerzouille.koan.search.StackSection
import dev.nerzouille.koan.search.TopHit
import dev.nerzouille.koan.search.buildStack
import dev.nerzouille.koan.search.parseQuery
import dev.nerzouille.koan.search.queryKind
import dev.nerzouille.koan.ui.search.CopiedLink
import dev.nerzouille.koan.ui.search.SearchActions
import dev.nerzouille.koan.ui.search.SearchField
import dev.nerzouille.koan.ui.search.SearchState
import dev.nerzouille.koan.ui.search.pickMatch
import dev.nerzouille.koan.ui.search.pickerTyped

/** One result in landscape search: no groups or headers, there is no height for them. */
internal class SearchItem(
    val key: String,
    val title: String,
    val detail: String,
    /** The site whose favicon shows; null = the search glyph. */
    val site: String?,
    val open: () -> Unit,
)

/** What the items are made from, besides the field. */
class SearchItemsInput(
    val search: SearchState,
    val engine: SearchEngine,
    val shortcuts: List<Shortcut>,
    val copied: CopiedLink?,
    val continueTab: Hit?,
)

/**
 * The portrait stack's cards ([buildStack]) as one flat list: what Enter does, one open tab that
 * matches, web suggestions, then the rest in portrait's order. Only three show at once here, so a
 * page is there once, whatever it was found in ("@tabs" lists every tab).
 * "@": the engines and scopes to choose from.
 */
internal fun searchItems(field: SearchField, input: SearchItemsInput, actions: SearchActions): List<SearchItem> {
    pickerTyped(field, input.shortcuts)?.let { return pickerItems(it, input.shortcuts, actions) }
    val parsed = parseQuery(field.typed, input.shortcuts)
    val stack = buildStack(
        StackInput(
            queryKind(field.typed, field.edited, parsed), field.typed, parsed, input.search.results, input.search.suggestions,
            input.search.recent, input.copied?.url, input.copied?.host.orEmpty(), input.engine, field.text, input.continueTab,
        ),
    )
    val once = OncePerPage(allTabs = parsed.scope != null)
    return stack.sortedBy(::rowPlace).flatMap { items(it.keeping(once::keep), parsed, input, actions) }.distinctBy { it.key }
}

/** Lets each address through once, and a single open tab unless [allTabs]. */
private class OncePerPage(private val allTabs: Boolean) {
    private val seen = mutableSetOf<String>()
    private var tab = false

    fun keep(hit: Hit): Boolean {
        val isTab = hit.source == Source.Tab
        val extraTab = isTab && tab && !allTabs
        if (extraTab || !seen.add(hit.url.substringBefore('#').trimEnd('/'))) return false
        tab = tab || isTab
        return true
    }
}

private fun StackCard.keeping(keep: (Hit) -> Boolean): StackCard {
    if (this is StackSection) return copy(hits = hits.filter(keep))
    // What Enter does always stays; the same page is not listed again after it.
    if (this is TopHit) hit?.let(keep)
    return this
}

private fun rowPlace(card: StackCard): Int = when {
    card is TopHit -> 0
    card !is StackSection -> OTHERS
    card.kind == StackSection.Kind.Tabs -> 1
    card.suggestions.isNotEmpty() -> 2
    else -> OTHERS
}

private fun items(card: StackCard, parsed: Parsed, input: SearchItemsInput, actions: SearchActions): List<SearchItem> = when (card) {
    is TopHit -> listOf(topItem(card, parsed.rest.trim(), actions))
    is StackSection -> card.hits.map { pageItem(it, actions) } +
        card.suggestions.map { suggestionItem(it, parsed.shortcut, input.engine, actions) }
    // The sidebar has them.
    else -> emptyList()
}

/** A search shows what is searched first: "Search DuckDuckGo for “…" would leave no room for it in a card. */
private fun topItem(top: TopHit, query: String, actions: SearchActions): SearchItem {
    val search = top.kind == TopHit.Kind.Search
    return SearchItem("top", if (search) query else top.title, if (search) "Search ${top.subtitle}" else top.subtitle, top.icon) {
        val hit = top.hit.takeIf { top.kind == TopHit.Kind.Page }
        when {
            hit != null -> actions.open(hit)
            top.kind != TopHit.Kind.Prompt -> actions.search(top.url)
        }
    }
}

private fun pageItem(hit: Hit, actions: SearchActions): SearchItem {
    val host = displayHost(hit.url)
    return SearchItem("${hit.source}:${hit.url}", hit.title.ifBlank { host }, host, hit.url) { actions.open(hit) }
}

private fun suggestionItem(text: String, shortcut: Shortcut?, engine: SearchEngine, actions: SearchActions) = SearchItem(
    key = "suggestion:$text",
    title = text,
    detail = "",
    site = null,
) { actions.search(shortcut?.searchUrl(text) ?: engine.searchUrl(text)) }

private fun pickerItems(typed: String, shortcuts: List<Shortcut>, actions: SearchActions): List<SearchItem> {
    val engines = shortcuts.filter { pickMatch(typed, it.key, it.label) }
        .map { s -> SearchItem("@${s.key}", s.label, "@${s.key}", s.home) { actions.pick("@${s.key} ") } }
    val scopes = Scope.entries.filter { pickMatch(typed, it.key, it.label) }
        .map { s -> SearchItem("@${s.key}", s.label, "@${s.key}", null) { actions.pick("@${s.key} ") } }
    return engines + scopes
}

/** Last in the row: history, bookmarks and the rest. */
private const val OTHERS = 3
