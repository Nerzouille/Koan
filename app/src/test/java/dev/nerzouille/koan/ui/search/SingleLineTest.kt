package dev.nerzouille.koan.ui.search

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class SingleLineTest {
    private fun pasted(text: String) = singleLine(TextFieldValue(text, TextRange(text.length)))

    @Test fun `plain text is left alone`() {
        val v = TextFieldValue("cats game ", TextRange(10))
        assertSame(v, singleLine(v))
    }

    @Test fun `line breaks in words become one space each run`() {
        assertEquals("best cats ever", pasted("best\ncats\r\n\tever").text)
    }

    @Test fun `breaks at the start and end go`() {
        assertEquals("cats", pasted("\n cats\n").text.trim())
        assertEquals("cats", pasted("cats\n").text)
    }

    @Test fun `a link broken over lines is joined`() {
        assertEquals("https://example.com/a/long/path", pasted("https://example.com/a/\nlong/path\n").text)
    }

    @Test fun `the cursor stays after the pasted text`() {
        val v = singleLine(TextFieldValue("one\ntwo|rest".replace("|", ""), TextRange(7)))
        assertEquals("one tworest", v.text)
        assertEquals(TextRange(7), v.selection)
    }

    @Test fun `field pastes clean`() {
        val f = SearchField().apply { start("") }
        f.onChange(TextFieldValue("red\nfox", TextRange(7)), { null })
        assertEquals("red fox", f.value.text)
        assertEquals("red fox", f.typed)
    }
}
