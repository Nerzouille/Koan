package dev.nerzouille.koan.engine

import android.net.Uri
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.mozilla.gecko.util.IntentUtils
import org.robolectric.RobolectricTestRunner

/** GeckoView's own check of a page's intent:// link, as patched at build time (GeckoIntentParseFix, app/build.gradle.kts). */
@RunWith(RobolectricTestRunner::class)
class GeckoIntentParseTest {
    @Test
    fun `a link that can't be parsed is unsafe, never an exception`() {
        listOf(
            "intent://x#Intent;launchFlags=zz;end",
            "intent://x#Intent;i.count=zz;end",
            "intent://x#Intent;launchFlags=0xfffffffff;end",
            "intent://x#Intent;unknown;end",
            "intent://x#Intent;S.a",
        ).forEach { link ->
            assertNull(link, IntentUtils.getSafeIntent(Uri.parse(link)))
            assertFalse(link, IntentUtils.isUriSafeForScheme(link))
        }
    }

    @Test
    fun `a good link still passes`() {
        val link = "intent://scan/#Intent;scheme=zxing;package=com.example.app;end"
        assertNotNull(IntentUtils.getSafeIntent(Uri.parse(link)))
        assertTrue(IntentUtils.isUriSafeForScheme(link))
    }
}
