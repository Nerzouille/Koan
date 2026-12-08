package dev.nerzouille.koan.ui.kit

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Downloads' file type tiles: which kind and which label a file gets. */
class FileKindTest {
    @Test fun `extensions decide first, any case`() {
        assertEquals(FileKind.Pdf, fileKind("report.PDF"))
        assertEquals(FileKind.Document, fileKind("letter.docx"))
        assertEquals(FileKind.Spreadsheet, fileKind("budget.xlsx"))
        assertEquals(FileKind.Spreadsheet, fileKind("data.csv"))
        assertEquals(FileKind.Slides, fileKind("talk.pptx"))
        assertEquals(FileKind.Archive, fileKind("backup.tar.gz"))
        assertEquals(FileKind.Audio, fileKind("song.flac"))
        assertEquals(FileKind.Video, fileKind("clip.webm"))
        assertEquals(FileKind.Image, fileKind("photo.jpeg"))
        assertEquals(FileKind.Apk, fileKind("app-release.apk"))
        assertEquals(FileKind.Text, fileKind("notes.md"))
    }

    @Test fun `the mime type decides when the name has no known extension`() {
        assertEquals(FileKind.Pdf, fileKind("download", "application/pdf"))
        assertEquals(FileKind.Image, fileKind("image", "image/png"))
        assertEquals(FileKind.Video, fileKind("watch", "video/mp4; codecs=avc1"))
        assertEquals(FileKind.Spreadsheet, fileKind("x", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
        assertEquals(FileKind.Apk, fileKind("x", "application/vnd.android.package-archive"))
        assertEquals(FileKind.Unknown, fileKind("x", "application/octet-stream"))
        assertEquals(FileKind.Unknown, fileKind("x.bin"))
    }

    @Test fun `the label is the extension, at most four letters`() {
        assertEquals("PDF", fileTileLabel("a.pdf", FileKind.Pdf))
        assertEquals("DOCX", fileTileLabel("a.docx", FileKind.Document))
        assertEquals("GZ", fileTileLabel("a.tar.gz", FileKind.Archive))
        // Too long, or none: the kind's short word.
        assertEquals("XLS", fileTileLabel("a.numbers", FileKind.Spreadsheet))
        assertEquals("PDF", fileTileLabel("download", FileKind.Pdf))
        assertEquals("", fileTileLabel("download", FileKind.Unknown))
    }

    @Test fun `extensions ignore folders and dot files`() {
        assertEquals("", extensionOf(".hidden"))
        assertEquals("", extensionOf("name."))
        assertEquals("txt", extensionOf("some.dir/file.TXT"))
    }

    @Test fun `only images and videos show a thumbnail`() {
        assertTrue(FileKind.Image.hasThumbnail)
        assertTrue(FileKind.Video.hasThumbnail)
        assertFalse(FileKind.Pdf.hasThumbnail)
    }
}
