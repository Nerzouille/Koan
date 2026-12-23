package dev.nerzouille.koan.engine.downloads

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.LruCache
import android.util.Size
import dev.nerzouille.koan.toHex
import java.io.File
import java.security.MessageDigest

/**
 * Small pictures of downloaded images and videos for their Downloads rows, cached in memory and
 * on disk (`cache/download-thumbs`, keyed by the file and its size and date, so a replaced file
 * gets a new one). Never fetched: read from the file only.
 */
class FileThumbs(private val context: Context) {
    private val memory = LruCache<String, Bitmap>(MEMORY_ENTRIES)
    private val dir by lazy { File(context.cacheDir, "download-thumbs").apply { mkdirs() } }

    /** The cached picture, if one is in memory already (no IO). */
    fun cached(key: String): Bitmap? = memory.get(key)

    /** [uri]'s picture, from the caches or made now (call off the main thread). Null = none. */
    fun load(uri: Uri, video: Boolean): Bitmap? = runCatching {
        val key = keyOf(uri)
        memory.get(key)?.let { return it }
        val file = File(dir, "$key.webp")
        val bitmap = (if (file.exists()) BitmapFactory.decodeFile(file.path) else null)
            ?: make(uri, video)?.also { save(it, file) }
        bitmap?.also { memory.put(key, it) }
    }.getOrNull()

    /** The memory key for [uri] (also its disk name): the file, its length and date. */
    fun keyOf(uri: Uri): String {
        val stamp = fileOf(uri)?.let { "${it.length()}-${it.lastModified()}" } ?: statOf(uri)
        return sha1("$uri|$stamp")
    }

    private fun make(uri: Uri, video: Boolean): Bitmap? {
        val size = Size(SIZE_PX, SIZE_PX)
        val fromProvider = if (uri.scheme == "content") {
            runCatching { context.contentResolver.loadThumbnail(uri, size, null) }.getOrNull()
        } else {
            null
        }
        return fromProvider ?: fromFile(uri, size, video)
    }

    /** A picture made from the file itself (a file:// address, or a provider that gave none). */
    private fun fromFile(uri: Uri, size: Size, video: Boolean): Bitmap? {
        val file = fileOf(uri) ?: return if (video) null else decodeImage(uri)
        return if (video) {
            runCatching { android.media.ThumbnailUtils.createVideoThumbnail(file, size, null) }.getOrNull()
        } else {
            runCatching { android.media.ThumbnailUtils.createImageThumbnail(file, size, null) }.getOrNull() ?: decodeImage(uri)
        }
    }

    private fun decodeImage(uri: Uri): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0) return null
        val sample = generateSequence(1) { it * 2 }.first { maxOf(bounds.outWidth, bounds.outHeight) / it <= SIZE_PX * 2 }
        return context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
        }
    }

    private fun save(bitmap: Bitmap, file: File) = runCatching {
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.WEBP_LOSSY, QUALITY, it) }
        trim()
    }

    /** Keeps the disk cache to its newest [DISK_ENTRIES] files. */
    private fun trim() {
        val files = dir.listFiles().orEmpty()
        if (files.size <= DISK_ENTRIES) return
        files.sortedByDescending { it.lastModified() }.drop(DISK_ENTRIES).forEach { it.delete() }
    }

    private fun fileOf(uri: Uri): File? = if (uri.scheme == "file") uri.path?.let(::File) else null

    private fun statOf(uri: Uri): String = runCatching {
        context.contentResolver.query(uri, arrayOf("_size", "date_modified"), null, null, null)?.use { c ->
            if (c.moveToFirst()) "${c.getLong(0)}-${c.getLong(1)}" else ""
        }
    }.getOrNull().orEmpty()

    private fun sha1(text: String): String =
        MessageDigest.getInstance("SHA-1").digest(text.toByteArray()).toHex()

    private companion object {
        /** 40dp tiles at up to 3.5x density, with room for a crop. */
        const val SIZE_PX = 160
        const val QUALITY = 80
        const val MEMORY_ENTRIES = 64
        const val DISK_ENTRIES = 300
    }
}
