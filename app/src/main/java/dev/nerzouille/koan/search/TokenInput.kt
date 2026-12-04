package dev.nerzouille.koan.search

/**
 * The address field with a search shortcut as a token (Claude Design's board): "@yt" completed by a
 * space becomes a chip ([token], a shortcut key) at the start of the field, followed by the
 * [query] being typed. The rest of Koan still reads the whole text ([full]: "@yt cats").
 */
data class TokenInput(val token: String?, val query: String) {
    /** What the field means: "@yt cats", or the query alone without a token. */
    val full: String get() = if (token == null) query else "@$token $query"

    /** The field's text changed to [text]: "@yt " (a known key and a space) turns into a token. */
    fun typed(text: String, keys: Collection<String>): TokenInput = when {
        token != null -> copy(query = text)
        else -> splitToken(text, keys)?.let { (key, rest) -> TokenInput(key, rest) } ?: TokenInput(null, text)
    }

    /** Backspace on an empty query takes the token away: back to a plain search. Null: nothing to do. */
    fun backspace(): TokenInput? = if (token != null && query.isEmpty()) TokenInput(null, "") else null

    /**
     * The picker (or a suggestion's arrow) put [text] in the field. "@wiki " alone while a token is
     * set switches engine and keeps the query; "@yt cats " sets both; anything else is plain text.
     */
    fun set(text: String, keys: Collection<String>): TokenInput {
        val split = splitToken(text, keys)
            ?: return TokenInput(null, if (token != null && text.startsWith("@")) text + query else text)
        val (key, rest) = split
        return if (token != null && rest.isEmpty()) TokenInput(key, query) else TokenInput(key, rest)
    }
}

/** "@yt cats" → ("yt", "cats") when "yt" is one of [keys] (any case) and a space follows it. */
fun splitToken(text: String, keys: Collection<String>): Pair<String, String>? {
    val m = TOKEN.find(text.trimStart()) ?: return null
    return keys.firstOrNull { it.equals(m.groupValues[1], ignoreCase = true) }?.let { key -> key to m.groupValues[2] }
}

/** "@" + a word, one space, then the rest (anything, spaces included). */
private val TOKEN = Regex("^@(\\S+) (.*)$", RegexOption.DOT_MATCHES_ALL)
