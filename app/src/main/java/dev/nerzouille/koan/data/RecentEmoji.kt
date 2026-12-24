package dev.nerzouille.koan.data

import org.json.JSONArray

/** The emoji last picked for a space icon, newest first (Settings `space_recent_emoji`, a JSON array). */
object RecentEmoji {
    const val MAX = 27

    fun push(list: List<String>, emoji: String): List<String> = (listOf(emoji) + list.filter { it != emoji }).take(MAX)

    fun decode(raw: String?): List<String> = runCatching {
        val a = JSONArray(raw ?: return emptyList())
        List(a.length()) { a.getString(it) }
    }.getOrDefault(emptyList())

    fun encode(list: List<String>): String = JSONArray(list).toString()
}
