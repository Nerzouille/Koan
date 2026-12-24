package dev.nerzouille.koan.favicon

import org.json.JSONObject
import java.net.URI

/**
 * An icon this wide (px) is sharp in every list and Essential (36dp at 3.5px per dp); under it, a
 * better one is worth looking for. Icons are never drawn larger than their own size.
 */
const val LARGE_ICON_PX = 128

/**
 * The icons a site lists in its web app manifest (`<link rel="manifest">`): often the only large
 * ones when the page itself declares just a 16 or 32px favicon.
 */
internal object ManifestIcons {
    private const val TARGET_PX = IconStore.MAX_PX
    private val size = Regex("([1-9][0-9]*)x[1-9][0-9]*", RegexOption.IGNORE_CASE)

    private class Entry(val url: String, val px: Int, val maskable: Boolean)

    /**
     * Absolute urls, best first: the closest to [TARGET_PX] from above, then the largest under it.
     * A maskable icon has wide margins meant to be cut, so a plain one goes first; a monochrome one
     * is only a silhouette, never used.
     */
    fun parse(json: String, manifest: URI): List<String> {
        val icons = runCatching { JSONObject(json).optJSONArray("icons") }.getOrNull() ?: return emptyList()
        return (0 until icons.length()).mapNotNull { icons.optJSONObject(it)?.let { o -> entry(o, manifest) } }
            .sortedWith(
                compareBy<Entry> { it.maskable }
                    .thenBy { it.px < TARGET_PX }
                    .thenBy { kotlin.math.abs(it.px - TARGET_PX) },
            )
            .map { it.url }
            .distinct()
    }

    private fun entry(icon: JSONObject, manifest: URI): Entry? {
        val purposes = icon.optString("purpose").lowercase().split(' ').filter { it.isNotEmpty() }
        val url = icon.optString("src").trim()
            .takeIf { it.isNotEmpty() && purposes != listOf("monochrome") }
            ?.let { runCatching { manifest.resolve(it) }.getOrNull() }
            ?.takeIf { it.scheme == "https" || it.scheme == "http" }
            ?: return null
        val sizes = icon.optString("sizes")
        val widths = size.findAll(sizes).map { it.groupValues[1].toInt() }
        val px = if (sizes.equals("any", ignoreCase = true)) TARGET_PX else widths.maxOrNull() ?: 0
        return Entry(url.toString(), px, maskable = purposes.isNotEmpty() && "any" !in purposes)
    }
}
