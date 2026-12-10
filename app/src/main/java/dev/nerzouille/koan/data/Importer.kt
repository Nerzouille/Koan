package dev.nerzouille.koan.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * Settings › Import: passwords from a CSV and bookmarks from an HTML export, read from a file the
 * owner picks. [read] parses and counts what's new (the preview); [import] saves the new ones:
 * passwords sealed like every other login (this phone only), bookmarks as phone bookmarks.
 * Duplicates are skipped: a login with the same site and username, a bookmark with the same url.
 * The file is read once into memory and never copied, logged or sent anywhere.
 */
class Importer(private val context: Context, private val logins: LoginStore, private val dao: KoanDao) {
    sealed interface Preview {
        val fileName: String
        val new: Int
        val duplicates: Int
        val unusable: Int
    }

    class PasswordsPreview(
        override val fileName: String,
        val fresh: List<ImportParsers.CsvLogin>,
        override val duplicates: Int,
        override val unusable: Int,
    ) : Preview {
        override val new get() = fresh.size
    }

    class BookmarksPreview(
        override val fileName: String,
        val fresh: List<ImportParsers.HtmlBookmark>,
        override val duplicates: Int,
        override val unusable: Int,
    ) : Preview {
        override val new get() = fresh.size
    }

    /** A file that can't be read, or isn't the expected kind. */
    class Unreadable(message: String) : Exception(message)

    suspend fun readPasswords(uri: Uri): PasswordsPreview = withContext(Dispatchers.Default) {
        val file = try {
            ImportParsers.passwordsCsv(text(uri))
        } catch (_: ImportParsers.NotAPasswordsFile) {
            throw Unreadable("This file isn't a passwords CSV.")
        }
        // Site + username already saved (from the account or the phone): skipped.
        val existing = HashSet<String>()
        dao.allLogins().forEach { row -> logins.open(row)?.let { existing += key(it.origin, it.username) } }
        val fresh = file.logins.filter { existing.add(key(it.origin, it.username)) }
        PasswordsPreview(nameOf(uri), fresh, file.logins.size - fresh.size, file.unusable)
    }

    suspend fun readBookmarks(uri: Uri): BookmarksPreview = withContext(Dispatchers.Default) {
        val file = ImportParsers.bookmarksHtml(text(uri))
        if (file.bookmarks.isEmpty() && file.unusable == 0) throw Unreadable("This file has no bookmarks.")
        val existing = dao.observeBookmarkedUrls().first().toHashSet()
        val fresh = file.bookmarks.filter { existing.add(it.url) }
        BookmarksPreview(nameOf(uri), fresh, file.bookmarks.size - fresh.size, file.unusable)
    }

    /** Saves the preview's new items; returns how many. */
    suspend fun import(preview: Preview): Int = withContext(Dispatchers.Default) {
        when (preview) {
            is PasswordsPreview -> preview.fresh.onEach { l ->
                logins.saveLocal(
                    l.origin,
                    formActionOrigin = l.origin,
                    httpRealm = null,
                    usernameField = "",
                    passwordField = "",
                    username = l.username,
                    password = l.password,
                )
            }.size
            is BookmarksPreview -> {
                val now = System.currentTimeMillis()
                // Newest first in Koan's list: the file's first bookmark gets the latest time.
                preview.fresh.forEachIndexed { i, b ->
                    dao.insertBookmarkIfNew(BookmarkEntity(UUID.randomUUID().toString(), b.url, b.title, now - i))
                }
                preview.fresh.size
            }
        }
    }

    private fun key(origin: String, username: String) = origin.trimEnd('/').lowercase() + "\u0000" + username

    private suspend fun text(uri: Uri): String = withContext(Dispatchers.IO) {
        val input = context.contentResolver.openInputStream(uri) ?: throw Unreadable("Koan can't open this file.")
        val bytes = input.use { readAtMost(it, MAX_BYTES) } ?: throw Unreadable("This file is too big to import.")
        String(bytes, Charsets.UTF_8)
    }

    /** All of [stream], or null past [limit] bytes (InputStream.readNBytes needs Android 13). */
    private fun readAtMost(stream: java.io.InputStream, limit: Int): ByteArray? {
        val out = java.io.ByteArrayOutputStream()
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        var read = stream.read(buffer)
        while (read >= 0 && out.size() <= limit) {
            out.write(buffer, 0, read)
            read = stream.read(buffer)
        }
        return out.takeIf { it.size() <= limit }?.toByteArray()
    }

    private fun nameOf(uri: Uri): String = runCatching {
        context.contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) c.getString(0) else null
        }
    }.getOrNull() ?: uri.lastPathSegment?.substringAfterLast('/') ?: "file"

    private companion object {
        /** Exports are small: 20 MB is thousands of bookmarks with icons. */
        const val MAX_BYTES = 20 * 1024 * 1024
    }
}
