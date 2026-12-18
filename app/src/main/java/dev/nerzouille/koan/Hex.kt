package dev.nerzouille.koan

private const val HEX_DIGITS = "0123456789abcdef"
private const val NIBBLE_BITS = 4
private const val NIBBLE_MASK = 0x0F
private const val BYTE_MASK = 0xFF

/** Lowercase hex, two digits per byte: the one way Koan turns digests and random bytes into keys. */
fun ByteArray.toHex(): String {
    val out = CharArray(size * 2)
    forEachIndexed { i, b ->
        val v = b.toInt() and BYTE_MASK
        out[i * 2] = HEX_DIGITS[v ushr NIBBLE_BITS]
        out[i * 2 + 1] = HEX_DIGITS[v and NIBBLE_MASK]
    }
    return String(out)
}
