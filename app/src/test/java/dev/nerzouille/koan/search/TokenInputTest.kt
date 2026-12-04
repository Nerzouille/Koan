package dev.nerzouille.koan.search

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TokenInputTest {
    private val keys = Shortcut.builtIns.map { it.key }
    private val empty = TokenInput(null, "")

    @Test fun `a space completes a known shortcut into the token`() {
        assertEquals(TokenInput(null, "@yt"), empty.typed("@yt", keys))
        assertEquals(TokenInput("yt", ""), empty.typed("@yt ", keys))
        // Pasted whole, or a different case.
        assertEquals(TokenInput("yt", "cats"), empty.typed("@yt cats", keys))
        assertEquals(TokenInput("wiki", ""), empty.typed("@WIKI ", keys))
        // Not a shortcut: plain text (a scope, an unknown word).
        assertEquals(TokenInput(null, "@tabs "), empty.typed("@tabs ", keys))
        assertEquals(TokenInput(null, "@nope x"), empty.typed("@nope x", keys))
        // With a token, what follows is only the query, "@" included.
        assertEquals(TokenInput("yt", "@ddg "), TokenInput("yt", "").typed("@ddg ", keys))
    }

    @Test fun `backspace on an empty query removes the token`() {
        assertEquals(TokenInput(null, ""), TokenInput("yt", "").backspace())
        assertNull(TokenInput("yt", "c").backspace())
        assertNull(empty.backspace())
    }

    @Test fun `switching engine keeps the query`() {
        assertEquals(TokenInput("wiki", "cats"), TokenInput("yt", "cats").set("@wiki ", keys))
        // From the picker with no token yet: the token, nothing typed.
        assertEquals(TokenInput("yt", ""), TokenInput(null, "@y").set("@yt ", keys))
        // A suggestion's arrow: token and query together.
        assertEquals(TokenInput("yt", "cats game "), TokenInput("yt", "cats").set("@yt cats game ", keys))
        // A scope picked while a token is set: plain text, the query kept.
        assertEquals(TokenInput(null, "@tabs cats"), TokenInput("yt", "cats").set("@tabs ", keys))
    }

    @Test fun `the whole text reads as a shortcut search`() {
        assertEquals("@yt cats", TokenInput("yt", "cats").full)
        assertEquals("cats", TokenInput(null, "cats").full)
        assertEquals(Shortcut.YouTube, parseQuery(TokenInput("yt", "").full).shortcut)
    }
}
