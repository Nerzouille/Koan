package dev.nerzouille.koan.ui.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import dev.nerzouille.koan.data.Importer
import dev.nerzouille.koan.ui.icons.KoanIcons
import dev.nerzouille.koan.ui.kit.PrimaryButton
import dev.nerzouille.koan.ui.kit.QuietButton
import dev.nerzouille.koan.ui.kit.SecureWindow
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.SettingsTokens
import kotlinx.coroutines.launch

/** What the page shows below the two rows: nothing, a file being read, its preview, or the result. */
private sealed interface ImportState {
    data object Idle : ImportState
    data object Reading : ImportState
    class Ready(val preview: Importer.Preview) : ImportState
    class Done(val text: String, val passwords: Boolean) : ImportState
    class Failed(val text: String) : ImportState
}

/**
 * Settings › Import: passwords from a CSV and bookmarks from an HTML file (Chrome, other
 * browsers), via Android's file picker, with counts before anything is saved. Firefox and Zen
 * come through the Mozilla account instead. No screenshots while a passwords file is open.
 */
/** What the file picker offers for a passwords CSV: apps label CSV files in many ways. */
private val PASSWORD_FILE_TYPES = arrayOf("text/*", "application/csv", "application/vnd.ms-excel", "application/octet-stream")

@Composable
internal fun ImportPage(importer: Importer?, on: Boolean, onBack: () -> Unit) {
    val palette = KoanTheme.colors
    val scope = rememberCoroutineScope()
    var state by remember { mutableStateOf<ImportState>(ImportState.Idle) }
    // A passwords file read into memory: no screenshot, recording or Recents preview meanwhile.
    if ((state as? ImportState.Ready)?.preview is Importer.PasswordsPreview) SecureWindow()

    fun read(passwords: Boolean, uri: Uri?) {
        if (uri == null || importer == null) return
        state = ImportState.Reading
        scope.launch {
            state = try {
                ImportState.Ready(if (passwords) importer.readPasswords(uri) else importer.readBookmarks(uri))
            } catch (e: Importer.Unreadable) {
                ImportState.Failed(e.message.orEmpty())
            } catch (_: Exception) {
                ImportState.Failed("Koan couldn't read this file.")
            }
        }
    }
    val pickPasswords = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { read(true, it) }
    val pickBookmarks = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { read(false, it) }

    SettingsPageFrame("Import", on, onBack) {
        Text(
            "Bring your passwords and bookmarks from another browser. From Firefox or Zen, sign in with your " +
                "Mozilla account instead: they come with sync.",
            color = palette.TextSecondary,
            fontSize = SettingsTokens.RowValueSize,
        )
        SettingsSection("Passwords")
        SettingsRow(
            KoanIcons.Key, "Passwords from a CSV file", on && state != ImportState.Reading,
            subtitle = "Chrome: Password Manager › Settings › Export passwords",
            chevron = true,
            onClick = { pickPasswords.launch(PASSWORD_FILE_TYPES) },
        )
        SettingsSection("Bookmarks")
        SettingsRow(
            KoanIcons.Star, "Bookmarks from an HTML file", on && state != ImportState.Reading,
            subtitle = "Chrome: Bookmark manager › ⋮ › Export bookmarks",
            chevron = true,
            onClick = { pickBookmarks.launch(arrayOf("text/html", "text/*", "application/octet-stream")) },
        )
        Spacer(Modifier.height(SettingsTokens.SectionTop))
        when (val s = state) {
            ImportState.Idle -> Unit
            ImportState.Reading -> Note("Reading the file…")
            is ImportState.Failed -> Note(s.text)
            is ImportState.Done -> {
                ResultCard(s.text)
                if (s.passwords) {
                    Spacer(Modifier.height(SettingsTokens.RowInset))
                    Note("Delete the CSV file now: it holds your passwords in plain text.")
                }
            }
            is ImportState.Ready -> PreviewCard(
                s.preview, on,
                onImport = {
                    val preview = s.preview
                    state = ImportState.Reading
                    scope.launch {
                        val count = runCatching { importer?.import(preview) ?: 0 }.getOrNull()
                        val passwords = preview is Importer.PasswordsPreview
                        state = if (count == null) {
                            ImportState.Failed("Koan couldn't save everything. Nothing you already had was changed.")
                        } else {
                            ImportState.Done(importedText(count, passwords), passwords)
                        }
                    }
                },
                onCancel = { state = ImportState.Idle },
            )
        }
    }
}

@Composable
private fun Note(text: String) {
    Text(text, color = KoanTheme.colors.TextSecondary, fontSize = SettingsTokens.RowValueSize)
}

@Composable
private fun ResultCard(text: String) {
    val palette = KoanTheme.colors
    Text(
        text,
        color = palette.TextPrimary,
        fontSize = SettingsTokens.RowTitleSize,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(SettingsTokens.CardRadius))
            .background(palette.Card)
            .padding(SettingsTokens.CardPadding),
    )
}

/** The counts before anything is saved: what's new, what's already there, what can't be used. */
@Composable
private fun PreviewCard(preview: Importer.Preview, on: Boolean, onImport: () -> Unit, onCancel: () -> Unit) {
    val palette = KoanTheme.colors
    val passwords = preview is Importer.PasswordsPreview
    val what = if (passwords) "password" else "bookmark"
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(SettingsTokens.CardRadius))
            .background(palette.Card)
            .padding(SettingsTokens.CardPadding),
        verticalArrangement = Arrangement.spacedBy(SettingsTokens.FieldLabelGap),
    ) {
        Text(preview.fileName, color = palette.TextSecondary, fontSize = SettingsTokens.RowSubtitleSize, maxLines = 1)
        Text(
            if (preview.new == 0) "Nothing new to import" else "${plural(preview.new, what)} to import",
            color = palette.TextPrimary,
            fontSize = SettingsTokens.RowTitleSize,
            fontWeight = FontWeight.SemiBold,
        )
        val details = listOfNotNull(
            preview.duplicates.takeIf { it > 0 }?.let { "$it already in Koan, skipped" },
            preview.unusable.takeIf { it > 0 }?.let { "$it without a web address${if (passwords) " or password" else ""}, skipped" },
        )
        details.forEach { Text(it, color = palette.TextSecondary, fontSize = SettingsTokens.RowValueSize) }
        if (passwords && preview.new > 0) {
            Text("Saved encrypted on this phone, like the others.", color = palette.TextSecondary, fontSize = SettingsTokens.RowValueSize)
        }
        Spacer(Modifier.height(SettingsTokens.FieldLabelGap))
        Row(horizontalArrangement = Arrangement.spacedBy(SettingsTokens.FieldLabelGap)) {
            QuietButton("Cancel", onClick = { if (on) onCancel() }, modifier = Modifier.weight(1f))
            if (preview.new > 0) PrimaryButton("Import", onClick = { if (on) onImport() }, modifier = Modifier.weight(1f))
        }
    }
}

private fun plural(n: Int, word: String) = if (n == 1) "1 $word" else "$n ${word}s"

private fun importedText(count: Int, passwords: Boolean): String {
    val what = if (passwords) "password" else "bookmark"
    return if (count == 0) "Nothing was imported" else "Imported ${plural(count, what)}"
}
