package dev.nerzouille.koan.search

/** What the field holds, for the card stack: each kind has its own order of cards. */
enum class QueryKind {
    /** Nothing typed yet (the page's address still shows) or the field cleared. */
    Empty,

    /** Words to search, or a host being typed ("git"). */
    Word,

    /** Something that reads as an address: no space and a ".", "/" or ":" in it. */
    Address,

    /** "@yt cats": one engine, once. */
    Shortcut,

    /** "@tabs docs": only there. */
    Scope,

    /** "@" or "@wi": choosing an engine or a scope (the picker). */
    Picking,
}

fun queryKind(typed: String, edited: Boolean, parsed: Parsed): QueryKind = when {
    !edited || typed.isBlank() -> QueryKind.Empty
    parsed.picking -> QueryKind.Picking
    parsed.shortcut != null -> QueryKind.Shortcut
    parsed.scope != null -> QueryKind.Scope
    isAddressLike(typed.trim()) -> QueryKind.Address
    else -> QueryKind.Word
}

fun isAddressLike(text: String): Boolean = text.none { it.isWhitespace() } && text.any { it == '.' || it == '/' || it == ':' }

/** One card of the stack. [key] stays the same while its content changes (no fade on each key). */
sealed interface StackCard {
    val key: String
}

/**
 * The card on the field: what Enter does. [Page]: the completed page (Enter opens it, switching to
 * its tab); [Url]: the typed address; [Search]: a search on [label]; [Copied]: the link copied.
 */
data class TopHit(
    val kind: Kind,
    val title: String,
    val subtitle: String,
    /** What a tap loads ([Kind.Page] opens [hit] instead). */
    val url: String,
    /** The site whose favicon shows. */
    val icon: String,
    val hit: Hit? = null,
) : StackCard {
    /** [Prompt]: an engine chosen, nothing typed yet ("Type to search YouTube"); Enter does nothing. */
    enum class Kind { Page, Url, Search, Copied, Prompt }

    override val key: String get() = "top"
}

/** The space's essentials (the start page's own grid), furthest from the field: tabs to open in one tap. */
data object EssentialsCard : StackCard {
    override val key: String get() = "essentials"
}

/** A group of rows: pages ([hits]) or an engine's suggestions ([suggestions]). */
data class StackSection(
    val kind: Kind,
    val hits: List<Hit> = emptyList(),
    val suggestions: List<String> = emptyList(),
) : StackCard {
    /** [Continue]: the tab under the start page, to go back to. */
    enum class Kind { Suggestions, Tabs, History, Bookmarks, Recent, Continue, Scope }

    override val key: String get() = kind.name
}

/** Everything the stack is made from. */
class StackInput(
    val kind: QueryKind,
    /** What was typed, without the completion. */
    val typed: String,
    val parsed: Parsed,
    val results: Results,
    val suggestions: List<String>,
    /** Open tabs by most recent use (not the one on screen), for the empty field. */
    val recent: List<Hit>,
    /** A link just copied, offered while nothing is typed. */
    val copied: String?,
    val copiedHost: String = "",
    val engine: SearchEngine,
    /**
     * What Enter opens right now: what was typed plus the completion the field shows ("" or the
     * same as [typed] when none shows). The page goes on the field only when it is this completion.
     */
    val fieldText: String = typed,
    /** The start page: the tab it covers, to go back to (none once it's gone). */
    val continueTab: Hit? = null,
    /** The start page: the space's essentials come first, furthest from the field. */
    val essentials: Boolean = false,
)

/**
 * The cards for what is typed, nearest the field first (the best result on the field). Empty
 * groups are left out.
 * - Empty: the copied link, then [RECENT_LIMIT] recent tabs; on the start page, then the tab it
 *   covers (Continue) and the space's essentials. A copied link that is the Continue tab is left out.
 * - Word: the completed page, else a search on the engine; its suggestions; open tabs, history,
 *   bookmarks.
 * - Address: the completed page, else the address itself; open tabs, history, bookmarks.
 * - Shortcut: a search there, then its suggestions (nothing typed yet: "Search YouTube" alone).
 * - Scope: that source's rows. Picking: nothing (the picker shows instead).
 */
fun buildStack(input: StackInput): List<StackCard> {
    val r = input.results
    val cards = ArrayList<StackCard>()
    when (input.kind) {
        QueryKind.Picking -> Unit
        QueryKind.Empty -> {
            val back = input.continueTab
            // Not the tab Continue goes back to: it would be offered twice.
            input.copied?.takeIf { back == null || !sameAddress(it, back.url) }
                ?.let { cards += TopHit(TopHit.Kind.Copied, "Open link you copied", input.copiedHost, it, it) }
            cards.section(StackSection.Kind.Recent, hits = input.recent.filter { it.url != back?.url }.take(RECENT_LIMIT))
            back?.let { cards.section(StackSection.Kind.Continue, hits = listOf(it)) }
            if (input.essentials) cards += EssentialsCard
        }
        QueryKind.Shortcut -> cards.shortcut(input)
        QueryKind.Scope -> cards.section(StackSection.Kind.Scope, hits = (r.openTabs + r.history + r.bookmarks).take(SCOPE_LIMIT))
        QueryKind.Word, QueryKind.Address -> cards.typed(input)
    }
    return cards
}

/** The same address, a trailing slash or capitals aside (as the clipboard check compares a page). */
private fun sameAddress(a: String, b: String): Boolean = a.trimEnd('/').equals(b.trimEnd('/'), ignoreCase = true)

/** "@yt cats": a search there, then its suggestions; "@yt " alone: what to do next, never nothing. */
private fun MutableList<StackCard>.shortcut(input: StackInput) {
    val s = input.parsed.shortcut ?: return
    val rest = input.parsed.rest
    if (rest.isEmpty()) {
        add(TopHit(TopHit.Kind.Prompt, "Search ${s.label}", "Type to search ${s.label}", "", s.home))
        return
    }
    add(TopHit(TopHit.Kind.Search, "Search ${s.label} for “$rest”", s.label, s.searchUrl(rest), s.home))
    section(StackSection.Kind.Suggestions, suggestions = input.suggestions.take(SUGGESTION_LIMIT))
}

/** A word or an address: what Enter does on the field, then the groups (no engine for an address). */
private fun MutableList<StackCard>.typed(input: StackInput) {
    val r = input.results
    val typed = input.typed.trim()
    val engine = input.engine
    // The same test as Go (KoanRoot.submitSearch): the field shows this page's completion now.
    val page = r.top?.takeIf { top -> completion(typed, top)?.equals(input.fieldText.trim(), ignoreCase = true) == true }
    add(
        when {
            page != null -> {
                val title = page.title.ifBlank { displayHost(page.url) }
                TopHit(TopHit.Kind.Page, title, bareUrl(page.url), page.url, page.url, page)
            }
            input.kind == QueryKind.Address -> resolveInput(typed, engine).let { url ->
                TopHit(TopHit.Kind.Url, bareUrl(url), "Open address", url, url)
            }
            else -> TopHit(TopHit.Kind.Search, "Search ${engine.label} for “$typed”", engine.label, engine.searchUrl(typed), engine.home)
        },
    )
    val shown = page?.let { pageKey(it.url) }
    fun List<Hit>.rest() = filter { pageKey(it.url) != shown }.take(PAGE_LIMIT)
    if (input.kind == QueryKind.Word) {
        val others = input.suggestions.filter { !it.equals(typed, ignoreCase = true) }
        section(StackSection.Kind.Suggestions, suggestions = others.take(SUGGESTION_LIMIT))
    }
    section(StackSection.Kind.Tabs, hits = r.openTabs.rest())
    section(StackSection.Kind.History, hits = r.history.rest())
    section(StackSection.Kind.Bookmarks, hits = r.bookmarks.rest())
}

private fun MutableList<StackCard>.section(
    kind: StackSection.Kind,
    hits: List<Hit> = emptyList(),
    suggestions: List<String> = emptyList(),
) {
    if (hits.isNotEmpty() || suggestions.isNotEmpty()) add(StackSection(kind, hits, suggestions))
}

const val SUGGESTION_LIMIT = 3
const val RECENT_LIMIT = 2
private const val PAGE_LIMIT = 2
