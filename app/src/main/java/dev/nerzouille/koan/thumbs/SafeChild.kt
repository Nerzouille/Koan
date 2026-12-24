package dev.nerzouille.koan.thumbs

import java.io.File

/**
 * [key] as a file name inside [folder], or null when it could leave the folder or hide itself
 * (a "/" in it, or a leading "."). The cache folders' one guard for keys.
 */
internal fun safeChild(folder: File, key: String): File? =
    if (key.contains('/') || key.startsWith(".")) null else File(folder, key)
