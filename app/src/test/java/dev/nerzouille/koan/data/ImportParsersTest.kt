package dev.nerzouille.koan.data

import org.junit.Assert.assertEquals
import org.junit.Test

/** Settings › Import: what Koan reads from other browsers' export files (fake data only). */
class ImportParsersTest {
    @Test fun `chrome's passwords csv`() {
        val csv = "name,url,username,password,note\r\n" +
            "example.com,https://example.com/login,alice,s3cret,\r\n" +
            "\"Shop, Inc\",https://shop.example.org/,\"bob\",\"pa,ss\"\"word\",\"a note\nover two lines\"\r\n"
        val file = ImportParsers.passwordsCsv(csv)
        assertEquals(0, file.unusable)
        assertEquals(listOf("https://example.com", "https://shop.example.org"), file.logins.map { it.origin })
        assertEquals(listOf("alice", "bob"), file.logins.map { it.username })
        assertEquals("pa,ss\"word", file.logins[1].password)
    }

    @Test fun `firefox's passwords csv, with a bom and rows koan can't use`() {
        val csv = "﻿\"url\",\"username\",\"password\",\"httpRealm\",\"formActionOrigin\",\"guid\",\"timeCreated\"\n" +
            "\"https://example.net\",\"carol\",\"x1\",,\"https://example.net\",\"{a}\",\"1\"\n" +
            "\"chrome://FirefoxAccounts\",\"sync\",\"x2\",\"Firefox Accounts credentials\",,\"{b}\",\"1\"\n" +
            "\"https://example.com\",\"dave\",\"\",,,\"{c}\",\"1\"\n" +
            "\n"
        val file = ImportParsers.passwordsCsv(csv)
        assertEquals(listOf("https://example.net"), file.logins.map { it.origin })
        assertEquals(2, file.unusable)
    }

    @Test(expected = ImportParsers.NotAPasswordsFile::class)
    fun `a csv without a url or password column is refused`() {
        ImportParsers.passwordsCsv("title,author\nA book,Someone\n")
    }

    @Test fun `a password never shows in logs`() {
        val login = ImportParsers.passwordsCsv("url,username,password\nhttps://example.com,u,hunter2\n").logins.single()
        assertEquals(false, "hunter2" in login.toString())
    }

    @Test fun `a netscape bookmarks file, folders flattened`() {
        val html = """
            <!DOCTYPE NETSCAPE-Bookmark-file-1>
            <TITLE>Bookmarks</TITLE>
            <DL><p>
                <DT><H3 ADD_DATE="1">Folder</H3>
                <DL><p>
                    <DT><A HREF="https://example.com/a?x=1&amp;y=2" ADD_DATE="1" ICON="data:image/png;base64,AAA">Fish &amp; Chips</A>
                    <DT><A HREF="javascript:alert(1)">A bookmarklet</A>
                </DL><p>
                <DT><A HREF='https://example.org/'>  </A>
                <DT><A HREF="https://example.com/a?x=1&amp;y=2">Twice</A>
                <DT><A HREF="place:sort=8">Recent</A>
            </DL><p>
        """.trimIndent()
        val file = ImportParsers.bookmarksHtml(html)
        assertEquals(listOf("https://example.com/a?x=1&y=2", "https://example.org/"), file.bookmarks.map { it.url })
        assertEquals(listOf("Fish & Chips", "https://example.org/"), file.bookmarks.map { it.title })
        assertEquals(2, file.unusable)
    }

    @Test fun `entities`() {
        assertEquals("a<b>\"c' é", ImportParsers.unescape("a&lt;b&gt;&quot;c&#39; &#xE9;"))
    }

    @Test fun `an entity outside unicode stays as written instead of failing the whole file`() {
        assertEquals("a &#99999999; b &#x110000; c", ImportParsers.unescape("a &#99999999; b &#x110000; c"))
        val file = ImportParsers.bookmarksHtml("""<DT><A HREF="https://example.com/">Bad &#99999999; title</A>""")
        assertEquals(listOf("Bad &#99999999; title"), file.bookmarks.map { it.title })
    }
}
