package dev.nerzouille.koan.ui.kit

/** What a file is, for its tile in Downloads (DESIGN_SYSTEM "File type tile"). */
enum class FileKind { Pdf, Document, Spreadsheet, Slides, Archive, Audio, Video, Image, Apk, Text, Unknown }

private val byExtension: Map<String, FileKind> = buildMap {
    fun put(kind: FileKind, vararg exts: String) = exts.forEach { put(it, kind) }
    put(FileKind.Pdf, "pdf")
    put(FileKind.Document, "doc", "docx", "odt", "rtf", "pages", "epub")
    put(FileKind.Spreadsheet, "xls", "xlsx", "ods", "csv", "tsv", "numbers")
    put(FileKind.Slides, "ppt", "pptx", "odp", "key")
    put(FileKind.Archive, "zip", "rar", "7z", "tar", "gz", "tgz", "bz2", "xz", "zst", "iso")
    put(FileKind.Audio, "mp3", "m4a", "aac", "ogg", "oga", "opus", "flac", "wav", "mid", "midi")
    put(FileKind.Video, "mp4", "mkv", "webm", "mov", "avi", "m4v", "3gp", "mpg", "mpeg")
    put(FileKind.Image, "jpg", "jpeg", "png", "gif", "webp", "heic", "heif", "avif", "bmp", "svg", "ico")
    put(FileKind.Apk, "apk", "apks", "xapk")
    put(
        FileKind.Text, "txt", "md", "json", "xml", "html", "htm", "css", "js", "ts", "kt", "java", "py", "c", "cpp", "h",
        "rs", "go", "sh", "yml", "yaml", "toml", "ini", "log", "sql", "srt", "vtt",
    )
}

/** A file's kind from its extension, else from its MIME type ([contentType]). */
fun fileKind(fileName: String, contentType: String? = null): FileKind {
    byExtension[extensionOf(fileName)]?.let { return it }
    val type = contentType?.substringBefore(';')?.trim()?.lowercase().orEmpty()
    return when {
        type == "application/pdf" -> FileKind.Pdf
        type == "application/vnd.android.package-archive" -> FileKind.Apk
        type.startsWith("image/") -> FileKind.Image
        type.startsWith("video/") -> FileKind.Video
        type.startsWith("audio/") -> FileKind.Audio
        type.startsWith("text/") || type == "application/json" || type == "application/xml" -> FileKind.Text
        "spreadsheet" in type || "excel" in type -> FileKind.Spreadsheet
        "presentation" in type || "powerpoint" in type -> FileKind.Slides
        "wordprocessing" in type || type == "application/msword" || "opendocument.text" in type -> FileKind.Document
        type in ARCHIVE_TYPES -> FileKind.Archive
        else -> FileKind.Unknown
    }
}

private val ARCHIVE_TYPES = setOf(
    "application/zip", "application/x-zip-compressed", "application/x-rar-compressed", "application/vnd.rar",
    "application/x-7z-compressed", "application/x-tar", "application/gzip", "application/x-gzip",
)

/** The file's extension, lower case, "" when it has none. */
fun extensionOf(fileName: String): String {
    val name = fileName.substringAfterLast('/')
    val dot = name.lastIndexOf('.')
    return if (dot <= 0 || dot == name.length - 1) "" else name.substring(dot + 1).lowercase()
}

/** The most letters of an extension a tile shows. */
const val TILE_LABEL_MAX = 4

/** What a tile says when the extension can't be shown: a short word for the kind. */
private val KIND_LABELS = mapOf(
    FileKind.Pdf to "PDF",
    FileKind.Document to "DOC",
    FileKind.Spreadsheet to "XLS",
    FileKind.Slides to "PPT",
    FileKind.Archive to "ZIP",
    FileKind.Audio to "AUD",
    FileKind.Video to "VID",
    FileKind.Image to "IMG",
    FileKind.Apk to "APK",
    FileKind.Text to "TXT",
)

/** What the tile says: the extension (at most [TILE_LABEL_MAX] letters, upper case), else a short word for the kind. */
fun fileTileLabel(fileName: String, kind: FileKind): String {
    val ext = extensionOf(fileName)
    val shown = ext.isNotEmpty() && ext.length <= TILE_LABEL_MAX && ext.all { it.isLetterOrDigit() }
    return if (shown) ext.uppercase() else KIND_LABELS[kind].orEmpty()
}

/** Images and videos show a picture of the file instead of their tile. */
val FileKind.hasThumbnail: Boolean get() = this == FileKind.Image || this == FileKind.Video
