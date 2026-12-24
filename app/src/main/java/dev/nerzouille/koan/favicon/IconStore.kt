package dev.nerzouille.koan.favicon

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import dev.nerzouille.koan.sync.ZenRoomMapper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Favicons for cards, rows and tiles. Three sources, in order:
 * - icons Zen synced inline (`data:` URLs): normalised to ≤ [MAX_PX] PNG files at sync time, so
 *   showing one is a plain file decode and Room only holds a short key;
 * - the site's own favicon, fetched by Z-Sync's [FaviconLoader] (its own disk cache);
 * - nothing: callers draw a letter tile.
 *
 * Decoded icons live in a small memory cache; [cached] is synchronous so a composable that finds its
 * icon there draws it in the first frame (no pop-in on recomposition or page switches).
 */
object IconStore {
    /** The largest icon drawn (48dp, the landscape sidebar) at 3.5–4 px per dp. */
    const val MAX_PX = 192
    private const val FILE_VERSION = 3
    /** Files up to this version were scaled up to [MAX_PX]; shown until the next sync writes them again. */
    private const val UPSCALED_VERSION = 2

    /**
     * A decoded icon. [dark] = mostly dark pixels (GitHub's black octocat…): it would vanish on
     * Koan's dark surfaces, so it is drawn on a light backing.
     */
    class Icon(
        val image: ImageBitmap,
        val dark: Boolean,
        /** How much of the image its visible part spans (its longer side): under 1, the source has a see-through margin. */
        val visible: Float = 1f,
        /** White on see-through: it would leave a hole on a light surface. */
        val light: Boolean = false,
    ) {
        /** The source's own size, never scaled up: how large it can be drawn and stay sharp. */
        val px: Int get() = maxOf(image.width, image.height)
    }

    private var dir: File? = null

    private val memory = object : LruCache<String, Icon>(16 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Icon) = (value.image.width * value.image.height * 4).coerceAtLeast(1)
    }

    fun initialize(context: Context) {
        if (dir != null) return
        dir = File(context.filesDir, "icons").apply { mkdirs() }
        FaviconLoader.initialize(context)
    }

    /** Memory key for a tab icon: the inline key, or the site's key. Null = no icon possible. */
    fun keyFor(url: String, icon: String?): String? =
        icon?.takeIf { it.startsWith(ZenRoomMapper.INLINE_ICON_PREFIX) }
            ?: FaviconResolver.cacheKey(url)

    fun cached(key: String): Icon? = memory.get(key)

    /**
     * Pages of open private tabs (Components sets it). Their icons come only from what the phone
     * already has: never fetched, never asked of a logo service, never written to the icon index.
     */
    @Volatile var isPrivatePage: (String) -> Boolean = { false }

    /**
     * Loads (and caches) a tab's icon off the main thread. Null if it has none. [private] (or a page
     * of an open private tab): only an icon already on the phone ([FaviconLoader.cachedOnly]).
     */
    suspend fun load(url: String, icon: String?, private: Boolean = false): Icon? {
        val key = keyFor(url, icon) ?: return null
        memory.get(key)?.let { return it }
        if (private || isPrivatePage(url)) {
            return withContext(Dispatchers.IO) {
                val bitmap = key.takeIf { it.startsWith(ZenRoomMapper.INLINE_ICON_PREFIX) }
                    ?.let(::storedInline)
                    ?: FaviconLoader.cachedOnly(url)?.let(::normalized)
                bitmap?.let(::iconOf)
            }
        }
        return withContext(Dispatchers.IO) {
            val bitmap = if (key.startsWith(ZenRoomMapper.INLINE_ICON_PREFIX)) {
                val inline = storedInline(key)
                when {
                    // Synced inline icon not on disk (cleared storage): try the site instead.
                    inline == null -> FaviconLoader.image(url)?.let(::normalized)
                    // Zen's are often 16 or 32px: the site's own larger one if the phone already
                    // has it. Never fetched for this: only a visit asks the site ([visited]).
                    maxOf(inline.width, inline.height) < LARGE_ICON_PX || inline.isBlank() ->
                        FaviconLoader.cachedOnly(url)?.let(::normalized)?.takeIf { it.width > inline.width || inline.isBlank() } ?: inline
                    else -> inline
                }
            } else {
                FaviconLoader.image(url)?.let(::normalized)
            }
            bitmap?.let(::iconOf)?.also { memory.put(key, it) }
        }
    }

    /** Keys whose icon just got larger ([visited]): the ones on screen take it. */
    private val _improved = MutableSharedFlow<String>(extraBufferCapacity = 16)
    val improved: SharedFlow<String> = _improved

    /**
     * The normal tab [url] is on screen, its page loaded: if its icon is small, asks the site for its
     * largest one. Cancelled when the user leaves, and then nothing more is requested.
     */
    suspend fun visited(url: String, icon: String?) {
        if (isPrivatePage(url)) return
        val now = load(url, icon)?.px ?: 0
        val larger = if (now >= LARGE_ICON_PX) null else withContext(Dispatchers.IO) {
            FaviconLoader.visited(url) { isActive }?.let(::normalized)?.let(::iconOf)
        }
        if (larger == null || larger.px <= now) return
        for (key in setOfNotNull(keyFor(url, icon), keyFor(url, null))) {
            memory.put(key, larger)
            _improved.tryEmit(key)
        }
    }

    /** Decodes [refs] (url to icon) into memory ahead of time, e.g. right after startup or a sync. */
    suspend fun prewarm(refs: List<Pair<String, String?>>) {
        for ((url, icon) in refs.distinctBy { keyFor(it.first, it.second) }) {
            val key = keyFor(url, icon) ?: continue
            if (memory.get(key) != null) continue
            // Only local files here: network fetches happen lazily for what is on screen.
            if (key.startsWith(ZenRoomMapper.INLINE_ICON_PREFIX)) load(url, icon)
        }
    }

    /**
     * Writes Zen's inline icons to disk (once per distinct image) and deletes files no tab uses any
     * more. Runs on IO during a sync, never on the main thread.
     */
    suspend fun storeInline(icons: Map<String, String>, inUse: Set<String>) = withContext(Dispatchers.IO) {
        val folder = dir ?: return@withContext
        for ((key, dataUrl) in icons) {
            val file = fileFor(key) ?: continue
            if (file.exists()) continue
            val bitmap = decodeDataUrl(dataUrl) ?: continue
            val tmp = File(folder, file.name + ".tmp")
            runCatching {
                tmp.outputStream().use { normalized(bitmap).compress(Bitmap.CompressFormat.PNG, 100, it) }
                // One loaded meanwhile came from an older, scaled up file: read again from this one.
                if (tmp.renameTo(file)) memory.remove(key)
            }
        }
        val keep = inUse.mapNotNullTo(HashSet()) { fileFor(it)?.name }
        folder.listFiles()?.forEach { if (it.name !in keep) it.delete() }
    }

    private fun storedInline(key: String): Bitmap? =
        listOf(FILE_VERSION, UPSCALED_VERSION).firstNotNullOfOrNull { version ->
            fileFor(key, version)?.takeIf { it.exists() }?.let { BitmapFactory.decodeFile(it.path) }
        }

    private fun fileFor(key: String, version: Int = FILE_VERSION): File? {
        val folder = dir ?: return null
        val hash = key.removePrefix(ZenRoomMapper.INLINE_ICON_PREFIX).takeIf { h -> h.isNotEmpty() && h.all { it.isLetterOrDigit() } }
            ?: return null
        // The version changes whenever stored icons are processed differently, so they get rebuilt.
        return File(folder, "$hash.$version.png")
    }

    private fun decodeDataUrl(dataUrl: String): Bitmap? {
        val bytes = FaviconLoader.dataBytes(dataUrl) ?: return null
        FaviconDecoder.image(bytes)?.let { return it }
        if (!FaviconLoader.isSvg(dataUrl)) return null
        val svg = runCatching { String(bytes, Charsets.UTF_8) }.getOrNull() ?: return null
        return SvgRasterizer.rasterize(svg, size = MAX_PX)
    }

    /**
     * Crops an icon whose visible part fills less than half its canvas (padded or mis-sized
     * favicons would otherwise show as a speck), then caps it at [MAX_PX]. Never scaled up: the
     * drawing knows the real size ([Icon.px]).
     */
    internal fun normalized(bitmap: Bitmap): Bitmap {
        val content = opaqueBounds(bitmap.argbPixels(), bitmap.width, bitmap.height)
        val cropped = if (content != null && content.width < bitmap.width / 2 && content.height < bitmap.height / 2) {
            val pad = (maxOf(content.width, content.height) * 0.08f).toInt()
            val l = (content.left - pad).coerceAtLeast(0)
            val t = (content.top - pad).coerceAtLeast(0)
            val r = (content.right + 1 + pad).coerceAtMost(bitmap.width)
            val b = (content.bottom + 1 + pad).coerceAtMost(bitmap.height)
            Bitmap.createBitmap(bitmap, l, t, r - l, b - t)
        } else {
            bitmap
        }
        val longest = maxOf(cropped.width, cropped.height)
        if (longest <= MAX_PX) return cropped
        val f = MAX_PX.toFloat() / longest
        return Bitmap.createScaledBitmap(cropped, (cropped.width * f).toInt().coerceAtLeast(1), (cropped.height * f).toInt().coerceAtLeast(1), true)
    }
}

/** Null when there is nothing to see in it: the letter tile stays. */
private fun iconOf(bitmap: Bitmap): IconStore.Icon? {
    if (bitmap.isBlank()) return null
    val tone = bitmap.tone()
    return IconStore.Icon(bitmap.asImageBitmap(), tone.dark, bitmap.visibleShare(), tone.light)
}
