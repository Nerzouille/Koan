package dev.nerzouille.koan.engine

import android.content.Intent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** A page's intent:// link can't carry grant flags, a component or a content:/file: address (audit 2026-12-18). */
@RunWith(RobolectricTestRunner::class)
class SafeIntentTest {
    @Test
    fun flagsComponentAndSelectorAreDropped() {
        val grant = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION or Intent.FLAG_ACTIVITY_CLEAR_TASK
        val uri = "intent://scan/#Intent;scheme=zxing;package=com.example.app;" +
            "component=com.example.app/.Exported;launchFlags=0x${Integer.toHexString(grant)};end"
        val intent = safeIntent(uri)!!
        assertEquals(0, intent.flags)
        assertNull(intent.component)
        assertNull(intent.selector)
        assertNull(intent.clipData)
        assertEquals("com.example.app", intent.`package`)
        assertEquals("zxing", intent.data?.scheme)
    }

    @Test
    fun contentAndFileAddressesAreRefused() {
        assertNull(safeIntent("intent://dev.nerzouille.koan.fileprovider/captures/x.png#Intent;scheme=content;package=com.example.app;end"))
        assertNull(safeIntent("intent:///data/user/0/x#Intent;scheme=file;end"))
    }

    @Test
    fun aBrokenLinkIsRefused() = assertNull(safeIntent("intent://x#Intent;launchFlags=zz;end"))
}
