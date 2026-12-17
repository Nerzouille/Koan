package dev.nerzouille.koan.engine

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

/**
 * The error page's script never declares a variable named like one of its functions: `var retry`
 * once replaced `retry()`, so the certificate page's "Try again" link did nothing (fixed 2026-12-18).
 */
class ErrorPageScriptTest {
    @Test
    fun noVariableShadowsAFunction() {
        val html = File("src/main/assets/errorpages/error.html").readText()
        val functions = Regex("""function\s+(\w+)\s*\(""").findAll(html).map { it.groupValues[1] }.toSet()
        val vars = Regex("""\b(?:var|let|const)\s+(\w+)""").findAll(html).map { it.groupValues[1] }.toSet()
        assertEquals(emptySet<String>(), functions intersect vars)
    }
}
