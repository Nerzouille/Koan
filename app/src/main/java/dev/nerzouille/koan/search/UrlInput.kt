package dev.nerzouille.koan.search


private val KNOWN_SCHEMES = listOf(
    "http:", "https:", "about:", "file:", "view-source:", "data:", "mailto:", "tel:",
    "moz-extension:", "resource:",
)
private val HOST_LIKE = Regex(
    // domain.tld[:port][/...], localhost[:port][/...] or an IPv4 address
    "^(localhost|([a-z0-9-]+\\.)+[a-z][a-z0-9-]*|\\d{1,3}(\\.\\d{1,3}){3})(:\\d{1,5})?([/?#].*)?$",
    RegexOption.IGNORE_CASE,
)

/** Turns what the user typed into a URL to load: the URL itself, or a search on [engine]. */
fun resolveInput(raw: String, engine: SearchEngine = SearchEngine.DuckDuckGo): String {
    val text = raw.trim()
    if (text.isEmpty()) return "about:blank"
    if (text.any { it.isWhitespace() }) return engine.searchUrl(text)
    if (KNOWN_SCHEMES.any { text.startsWith(it, ignoreCase = true) }) return text
    if (HOST_LIKE.matches(text)) return "https://$text"
    // An app's own link (weixin://…, alipays://…, intent://…): opened by its app (ExternalLinks).
    if (APP_LINK.matches(text)) return text
    return engine.searchUrl(text)
}

private val APP_LINK = Regex("^[a-z][a-z0-9+.-]{1,30}://\\S+$", RegexOption.IGNORE_CASE)

/**
 * Text shared to Koan or a web search from another app: a link inside it opens as is, anything
 * else is searched.
 */
fun resolveShared(text: String, engine: SearchEngine): String {
    val link = WEB_LINK.find(text)?.value
    return link ?: resolveInput(text, engine)
}

private val WEB_LINK = Regex("https?://\\S+", RegexOption.IGNORE_CASE)

/**
 * What another app may open in Koan (a link, shared or selected text): never Koan's own files or
 * an engine page. `file:`, `javascript:`, `data:`, `view-source:`, `about:`, `resource:`,
 * `moz-extension:`, `chrome:`, `jar:`, `blob:` and `content:` from outside are refused, as Firefox
 * and Chrome do: a link with one opens nothing ([url] null), shared or selected text is searched.
 * Typed text in Koan's own field still opens them ([resolveInput]).
 */
fun fromOtherApp(text: String, kind: OtherAppKind, engine: SearchEngine): String? {
    val target = when (kind) {
        OtherAppKind.Link -> text.trim()
        OtherAppKind.Shared -> resolveShared(text, engine)
        OtherAppKind.Selected -> resolveInput(text, engine)
    }
    if (!refusedFromOtherApps(target)) return target
    return if (kind == OtherAppKind.Link) null else engine.searchUrl(text.trim())
}

/** How the text came from the other app ([fromOtherApp]). */
enum class OtherAppKind { Link, Shared, Selected }

internal fun refusedFromOtherApps(url: String): Boolean {
    val scheme = url.trim().substringBefore(':', missingDelimiterValue = "").lowercase()
    return scheme in REFUSED_FROM_APPS
}

private val REFUSED_FROM_APPS = setOf(
    "file", "javascript", "data", "view-source", "about", "resource", "moz-extension", "chrome", "jar", "blob", "content",
)

/**
 * Whether the phone can load [url]. Zen tabs can point at things only the desktop has (a local
 * file, a browser-internal page): those keep their placeholder instead of a blank page.
 */
fun loadsOnPhone(url: String): Boolean {
    val scheme = url.substringBefore(':', missingDelimiterValue = "").lowercase()
    return scheme in PHONE_SCHEMES
}

private val PHONE_SCHEMES = setOf("http", "https", "about", "data", "view-source", "blob")


/** What the address pill shows when not editing: the bare host, no scheme, no "www.". */
fun displayHost(url: String): String {
    if (url.isBlank() || url == "about:blank") return ""
    val scheme = url.substringBefore(':', missingDelimiterValue = "")
    // about:, data:, … show as-is (a data: page may contain "://" further on).
    if (scheme.isEmpty() || !url.startsWith("$scheme://")) return if (scheme == "data") "data:" else url
    val afterScheme = url.substring(scheme.length + 3)
    val authority = afterScheme.substringBefore('/').substringBefore('?').substringBefore('#').substringAfter('@')
    // An IPv6 literal keeps its brackets and colons: "[::1]:8080" → "[::1]".
    val host = if (authority.startsWith('[')) authority.substringBefore(']') + "]" else authority.substringBefore(':')
    return host.removePrefix("www.")
}
