package dev.nerzouille.koan.engine

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class InternetCheckTest {
    @Test
    fun `another name is found - the internet answers`() = runTest {
        val asked = mutableListOf<String>()
        assertTrue(InternetCheck { asked += it; true }.answers("exmaple.com"))
        // Never the site that failed.
        assertEquals(listOf("accounts.firefox.com"), asked)
    }

    @Test
    fun `another name fails too - it doesn't`() = runTest {
        assertFalse(InternetCheck { false }.answers("example.com"))
    }

    @Test
    fun `no answer in time counts as none, and the wait is short`() = runTest {
        assertFalse(InternetCheck { awaitCancellation() }.answers("example.com"))
        assertEquals(InternetCheck.CHECK_MS, currentTime)
    }

    @Test
    fun `the check never asks for the site that failed`() {
        listOf("firefox.com", "accounts.firefox.com", "www.firefox.com").forEach {
            assertEquals(it, "github.com", InternetCheck.checkHost(it))
        }
        listOf("github.com", "gist.github.com", "example.com", "notfirefox.com").forEach {
            assertEquals(it, "accounts.firefox.com", InternetCheck.checkHost(it))
        }
    }

    @Test
    fun `every kind has its own words on the error page`() {
        val html = File("src/main/assets/errorpages/error.html").readText()
        ErrorKind.entries.forEach { assertTrue(it.key, Regex("""\n\s+${it.key}:\s+\[""").containsMatchIn(html)) }
        val misspelled = html.lines().filter { "misspelled" in it }
        assertEquals(1, misspelled.size)
        assertTrue(misspelled.single().trim().startsWith("notfound:"))
    }
}
