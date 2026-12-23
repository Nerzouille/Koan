package dev.nerzouille.koan.ui.tour

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TourContentTest {
    private val one = listOf(TourCard("A highlight", "How to use it."))

    @Test
    fun `nothing seen yet gets the whole tour`() {
        assertEquals(TourSheet.Tour, dueSheet(null, "0.3"))
        assertEquals(TourSheet.Tour, dueSheet(null, "0.5", mapOf("0.4" to one)))
    }

    @Test
    fun `seen this version gets nothing`() {
        assertNull(dueSheet("0.3", "0.3"))
        assertNull(dueSheet("0.4", "0.4", mapOf("0.4" to one)))
    }

    @Test
    fun `a newer version with highlights gets its What's new once`() {
        assertEquals(TourSheet.WhatsNew("0.4"), dueSheet("0.3", "0.4", mapOf("0.4" to one)))
        assertNull(dueSheet("0.3", "0.4", emptyMap()))
    }

    @Test
    fun `skipped versions show the newest highlights up to this one`() {
        val highlights = mapOf("0.4" to one, "0.6" to one, "0.10" to one)
        assertEquals(TourSheet.WhatsNew("0.6"), dueSheet("0.3", "0.7", highlights))
        assertEquals(TourSheet.WhatsNew("0.10"), dueSheet("0.6", "0.10", highlights))
    }

    @Test
    fun `0_4 has 3 to 5 highlights and shows after 0_3`() {
        assertEquals(TourSheet.WhatsNew("0.4"), dueSheet("0.3", "0.4"))
        assert(Highlights.getValue("0.4").size in 3..5)
    }

    @Test
    fun `feature version drops the patch`() {
        assertEquals("0.3", featureVersion("0.3.0"))
        assertEquals("1.12", featureVersion("1.12.4"))
    }

    @Test
    fun `feature version keeps a pre-release tag`() {
        assertEquals("1.0-beta.2", featureVersion("1.0.0-beta.2"))
        assertEquals("1.0", featureVersion("1.0.0"))
        assert(compareVersions("1.0-beta.2", "1.0-beta.10") < 0)
        assert(compareVersions("1.0-beta.9", "1.0-rc.1") < 0)
        assert(compareVersions("1.0-rc.1", "1.0") < 0)
        assert(compareVersions("0.4", "1.0-beta.1") < 0)
    }

    @Test
    fun `beta_1 users get the beta_2 sheet once, and nothing after`() {
        val beta2 = featureVersion("1.0.0-beta.2")
        // beta.1 saved "1.0".
        assertEquals(TourSheet.WhatsNew("1.0-beta.2"), dueSheet("1.0", beta2))
        assertNull(dueSheet(beta2, beta2))
        assertNull(dueSheet(beta2, featureVersion("1.0.0-beta.3")))
        assert(Highlights.getValue("1.0-beta.2").size in 3..5)
    }

    @Test
    fun `0_4 users updating to beta_2 get the newest sheet`() {
        assertEquals(TourSheet.WhatsNew("1.0-beta.2"), dueSheet("0.4", featureVersion("1.0.0-beta.2")))
    }

    @Test
    fun `the final 1_0 shows nothing after the betas unless it gets its own sheet`() {
        assertNull(dueSheet("1.0-beta.4", featureVersion("1.0.0")))
    }

    @Test
    fun `beta_3 users get the beta_4 sheet once`() {
        val beta4 = featureVersion("1.0.0-beta.4")
        assertEquals(TourSheet.WhatsNew("1.0-beta.4"), dueSheet(featureVersion("1.0.0-beta.3"), beta4))
        assertNull(dueSheet(beta4, beta4))
    }

    @Test
    fun `the changelog link is the installed version's release page, pre-releases too`() {
        assertEquals("https://github.com/Nerzouille/Koan/releases/tag/v1.0.0-beta.1", releaseUrl("1.0.0-beta.1"))
        assertEquals("https://github.com/Nerzouille/Koan/releases/tag/v1.0.0", releaseUrl("1.0.0"))
    }
}
