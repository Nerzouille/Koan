package dev.nerzouille.koan

import org.junit.Assert.assertEquals
import org.junit.Test
import java.security.MessageDigest
import kotlin.random.Random

/** Pins [toHex] to the `"%02x"` loop it replaced in the thumbnail, favicon, icon and error-page keys. */
class HexTest {
    private fun old(bytes: ByteArray) = bytes.joinToString("") { "%02x".format(it) }

    @Test
    fun matchesTheOldFormatForEveryByte() {
        val all = ByteArray(256) { it.toByte() }
        assertEquals(old(all), all.toHex())
    }

    @Test
    fun matchesTheOldFormatOnRandomInput() {
        val random = Random(19)
        repeat(200) {
            val bytes = random.nextBytes(random.nextInt(0, 64))
            assertEquals(old(bytes), bytes.toHex())
        }
    }

    @Test
    fun knownDigests() {
        val sha1 = MessageDigest.getInstance("SHA-1").digest("https://example.com/".toByteArray())
        assertEquals(old(sha1), sha1.toHex())
        assertEquals(old(sha1.copyOf(10)), sha1.take(10).joinToString("") { "%02x".format(it) })
        assertEquals("", ByteArray(0).toHex())
        assertEquals("00ff7f80", byteArrayOf(0, -1, 127, -128).toHex())
    }
}
