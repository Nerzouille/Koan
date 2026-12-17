package dev.nerzouille.koan.data

/**
 * Parsers for files exported by other browsers (Settings › Import): a passwords CSV (Chrome,
 * Firefox, most password managers) and a bookmarks HTML file (the Netscape format every browser
 * exports). Plain Kotlin, no dependency. Nothing here logs or keeps what it reads.
 */
object ImportParsers {
    /** `&#x…;` entities are hexadecimal. */
    private const val HEX = 16

    /** One login read from a CSV. [toString] never shows the password. */
    class CsvLogin(val origin: String, val username: String, val password: String) {
        override fun toString() = "CsvLogin(origin=$origin, <redacted>)"
    }

    /** What a passwords CSV held: the logins Koan can use, and how many rows it couldn't. */
    class PasswordsFile(val logins: List<CsvLogin>, val unusable: Int)

    class HtmlBookmark(val url: String, val title: String)

    /** What a bookmarks file held: http(s) bookmarks, in file order, and the rest skipped. */
    class BookmarksFile(val bookmarks: List<HtmlBookmark>, val unusable: Int)

    /** Thrown for a file that isn't a passwords CSV at all (no url / password column). */
    class NotAPasswordsFile : Exception("not a passwords CSV")

    /**
     * Chrome: name,url,username,password,note. Firefox: url,username,password,httpRealm,… Others
     * name their columns "login_uri", "website", "login", "user"… The header decides; a row without
     * a usable site or password counts as unusable.
     */
    fun passwordsCsv(text: String): PasswordsFile {
        val rows = csvRows(text.removePrefix("\uFEFF"))
        val header = rows.firstOrNull()?.map { it.trim().lowercase() }.orEmpty()
        fun col(vararg names: String) = names.firstNotNullOfOrNull { n -> header.indexOf(n).takeIf { it >= 0 } }
        val url = col("url", "login_uri", "website", "origin", "hostname", "web site")
        val pass = col("password", "login_password", "pass")
        if (url == null || pass == null) throw NotAPasswordsFile()
        val user = col("username", "login_username", "login", "user", "email")
        var unusable = 0
        val logins = rows.drop(1).filter { r -> r.any { it.isNotBlank() } }.mapNotNull { r ->
            val origin = r.getOrNull(url)?.let(LoginStore::originOf)
            val password = r.getOrNull(pass).orEmpty()
            if (origin == null || password.isEmpty()) {
                unusable++
                null
            } else {
                CsvLogin(origin, user?.let { r.getOrNull(it) }.orEmpty(), password)
            }
        }
        return PasswordsFile(logins, unusable)
    }

    /** RFC 4180 rows: quoted fields may hold commas, quotes ("") and line breaks. */
    fun csvRows(text: String): List<List<String>> {
        val rows = ArrayList<List<String>>()
        var row = ArrayList<String>()
        val field = StringBuilder()
        var quoted = false
        var i = 0
        while (i < text.length) {
            val c = text[i]
            when {
                quoted && c == '"' && text.getOrNull(i + 1) == '"' -> { field.append('"'); i++ }
                quoted && c == '"' -> quoted = false
                quoted -> field.append(c)
                c == '"' && field.isEmpty() -> quoted = true
                c == ',' -> { row.add(field.toString()); field.clear() }
                c == '\r' && text.getOrNull(i + 1) == '\n' -> Unit
                c == '\n' || c == '\r' -> { row.add(field.toString()); field.clear(); rows.add(row); row = ArrayList() }
                else -> field.append(c)
            }
            i++
        }
        if (field.isNotEmpty() || row.isNotEmpty()) {
            row.add(field.toString())
            rows.add(row)
        }
        return rows
    }

    private val anchor = Regex(
        """<a\s[^>]*?href\s*=\s*("([^"]*)"|'([^']*)')[^>]*>(.*?)</a>""",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL),
    )
    private val tag = Regex("<[^>]+>")

    /** Every `<A HREF>` of a bookmarks export; folders are flattened, non-web links skipped. */
    fun bookmarksHtml(text: String): BookmarksFile {
        var unusable = 0
        val seen = HashSet<String>()
        val bookmarks = anchor.findAll(text).mapNotNull { m ->
            val href = unescape(m.groupValues[2].ifEmpty { m.groupValues[3] }).trim()
            val scheme = href.substringBefore(':', "").lowercase()
            if (scheme != "http" && scheme != "https") {
                unusable++
                return@mapNotNull null
            }
            if (!seen.add(href)) return@mapNotNull null
            val title = unescape(m.groupValues[4].replace(tag, "")).trim()
            HtmlBookmark(href, title.ifEmpty { href })
        }.toList()
        return BookmarksFile(bookmarks, unusable)
    }

    private val entity = Regex("&(#x[0-9a-fA-F]+|#[0-9]+|amp|lt|gt|quot|apos|nbsp);")

    /** A numeric entity's character, or null when it isn't a Unicode code point (&#99999999;). */
    private fun codePoint(n: Int?): String? = n?.takeIf(Character::isValidCodePoint)?.let { String(Character.toChars(it)) }

    fun unescape(s: String): String = entity.replace(s) { m ->
        val e = m.groupValues[1]
        when {
            e.startsWith("#x") -> codePoint(e.substring(2).toIntOrNull(HEX)) ?: m.value
            e.startsWith("#") -> codePoint(e.substring(1).toIntOrNull()) ?: m.value
            e == "amp" -> "&"
            e == "lt" -> "<"
            e == "gt" -> ">"
            e == "quot" -> "\""
            e == "apos" -> "'"
            else -> " "
        }
    }
}
