package dev.nerzouille.koan.ui.search

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.neverEqualPolicy
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import dev.nerzouille.koan.search.Shortcut
import dev.nerzouille.koan.search.TokenInput
import dev.nerzouille.koan.search.splitToken

/**
 * The address field's text while editing, shared by the field (typing) and the search sheet
 * (results, the "@" picker). Inline completion: the rest of the top hit's address shows after what
 * was typed, highlighted, but it is drawn, not in the field's text ([completion]). Replacing the
 * text while keys were still arriving lost letters when typing fast ("localhost" became
 * "localhst"): the next key landed on the field's older text. So the text is always exactly what
 * was typed; Go takes [text] (typed + completion), Backspace first takes the completion away, and
 * moving the cursor takes it in.
 */
@Stable
class SearchField {
    /** What the field holds: what was typed, and the cursor. Set again even when equal (a refused Backspace). */
    var value by mutableStateOf(TextFieldValue(""), neverEqualPolicy())
        private set

    /** What the owner typed, without the completion: what results are searched for. */
    var typed by mutableStateOf("")
        private set

    /** Something was typed since editing started (until then the page's address shows, nothing is searched). */
    var edited by mutableStateOf(false)
        private set

    /** The rest of the top hit's address after what was typed, drawn after it; "" for none. */
    var completion by mutableStateOf("")
        private set

    /** What Go opens: the text and the completion shown after it. */
    val text: String get() = value.text + completion

    /** The shortcuts "@yt " can be a chip for (KoanRoot keeps it up to date). */
    var shortcuts: List<Shortcut> = Shortcut.builtIns

    /**
     * "@yt " typed (a shortcut and a space): it shows as a chip at the start of the field, the
     * field drawing only what follows ([hidden] characters hidden). The text itself stays exactly
     * what was typed, so no key is lost to a replaced text while typing fast.
     */
    private val split: Pair<String, String>? get() = splitToken(value.text, shortcuts.map { it.key })

    /** The shortcut shown as the chip ("yt"), or null. */
    val token: String? get() = split?.first

    /** The chip's engine. */
    val tokenShortcut: Shortcut? get() = token?.let { k -> shortcuts.firstOrNull { it.key == k } }

    /** What is typed after the chip (all of it without one). */
    val query: String get() = split?.second ?: value.text

    /** How many characters of the text the chip stands for ("@yt " = 4). */
    val hidden: Int get() = value.text.length - query.length

    /** The chip was tapped: the sheet shows "Search with" to switch engine (the query stays) until a key is typed. */
    var choosingEngine by mutableStateOf(false)

    /**
     * Between [start] and [end]: the text is this editing's. After [end] it is the last one's,
     * still shown while the sheet fades out, never when the field opens again.
     */
    var current by mutableStateOf(false)
        internal set

    /**
     * The keyboard was put away on purpose (a tap or a scroll on the start page): the field stays
     * open and focused; a tap on it brings the keyboard back.
     */
    var keyboardAway by mutableStateOf(false)

    /** Typing added to the end (not a deletion): only then is it completed. */
    private var growing = false

    /** Editing starts on [text] (the page's address), all selected. */
    fun start(text: String) {
        value = TextFieldValue(text, selection = TextRange(0, text.length))
        typed = text
        growing = false
        edited = false
        completion = ""
        current = true
        keyboardAway = false
        choosingEngine = false
    }

    /** The field is gone (its closing morph done): what it held belongs to the last editing. */
    fun end() {
        current = false
    }

    val shown = ShownFields(this)

    /**
     * The picker or a suggestion's arrow put text in ("@wiki ", "@yt cats "): the cursor goes after
     * it. With a chip, picking another engine ("@wiki " alone) keeps what was typed after it.
     */
    fun set(text: String) {
        val full = TokenInput(token, query).set(text, shortcuts.map { it.key }).full
        value = TextFieldValue(full, selection = TextRange(full.length))
        typed = full
        growing = false
        edited = true
        completion = ""
        choosingEngine = false
    }

    /** Backspace with nothing typed after the chip: the chip goes, back to a plain search. True if it did. */
    fun backspaceToken(): Boolean {
        if (token == null || query.isNotEmpty()) return false
        set("")
        return true
    }

    /** The field changed; [complete] gives the full address for what was typed, if any. */
    fun onChange(edit: TextFieldValue, complete: (String) -> String?) {
        val old = value
        val new = singleLine(edit)
        if (chipChange(old, new)) return
        when {
            new.text == old.text -> cursorMoved(new)
            // Backspace (or a cut) with a completion showing: only the completion goes.
            completion.isNotEmpty() && isBackspace(old, new) -> {
                completion = ""
                growing = false
                value = old
            }
            else -> {
                edited = true
                // Typing with an engine chosen searches with it: the picker the chip opened goes.
                choosingEngine = false
                growing = new.text.length > typed.length && new.selection.collapsed && new.selection.end == new.text.length
                typed = new.text
                value = new
                completion = suggestion(new.text, complete)
            }
        }
    }

    /**
     * Backspace right after the chip ("@yt " became "@yt"): the chip goes, nothing typed. A cursor
     * placed inside the chip goes to its end. True when [new] was handled here.
     */
    private fun chipChange(old: TextFieldValue, new: TextFieldValue): Boolean {
        val chip = hidden
        if (chip == 0) return false
        val removed = query.isEmpty() && new.text.length < old.text.length && old.text.startsWith(new.text) &&
            splitToken(new.text, shortcuts.map { it.key }) == null
        val inside = new.text == old.text && new.selection.min < chip
        when {
            removed -> set("")
            inside -> value = new.copy(selection = TextRange(maxOf(new.selection.start, chip), maxOf(new.selection.end, chip)))
        }
        return removed || inside
    }

    private fun isBackspace(old: TextFieldValue, new: TextFieldValue) =
        new.selection.collapsed && old.text.startsWith(new.text) && new.text.length == old.text.length - 1

    private fun cursorMoved(new: TextFieldValue) {
        // The keyboard also sends its composing region with the same text and cursor: not a move.
        if (completion.isNotEmpty() && new.selection.collapsed && new.selection != value.selection) {
            accept()
            return
        }
        value = new
        if (new.selection.collapsed) typed = new.text
    }

    /** New results arrived for what was typed: complete it now if typing is still going on. */
    fun refresh(complete: (String) -> String?) {
        if (value.text != typed || !value.selection.collapsed) return
        completion = suggestion(value.text, complete)
    }

    /** The completion becomes text, the cursor at its end (tapping or moving the cursor). */
    fun accept() {
        val full = text
        value = TextFieldValue(full, selection = TextRange(full.length))
        typed = full
        completion = ""
        growing = false
    }

    private fun suggestion(text: String, complete: (String) -> String?): String {
        val full = complete(text)?.takeIf { growing && it.length > text.length && it.startsWith(text, ignoreCase = true) }
        return full?.substring(text.length).orEmpty()
    }
}

/**
 * Pasted text on one line: line breaks, tabs and other control characters can't be in a search
 * or an address. A link broken over lines is joined back (no space in it, and "://", "www." or a
 * "." and a "/");
 * otherwise each run of them becomes one space, none at the start or the end. The cursor stays
 * after the same text.
 */
internal fun singleLine(value: TextFieldValue): TextFieldValue {
    val text = value.text
    if (text.none(::breaks)) return value
    val join = brokenLink(text.filterNot(::breaks))
    val cleaned = cleanBreaks(text, isEnd = true, join)
    fun at(offset: Int) =
        cleanBreaks(text.substring(0, offset.coerceIn(0, text.length)), isEnd = false, join).length.coerceAtMost(cleaned.length)
    return TextFieldValue(cleaned, TextRange(at(value.selection.start), at(value.selection.end)))
}

/** [joined] (the text without its breaks) is a link broken over lines: no space, and "://", "www." or a "." and a "/". */
private fun brokenLink(joined: String): Boolean =
    joined.none { it.isWhitespace() } &&
        ("://" in joined || joined.startsWith("www.", ignoreCase = true) || ('.' in joined && '/' in joined))

/**
 * [part] without its breaks: each run of them becomes one space ([join]: nothing), none at the
 * start, nor at the end when [isEnd].
 */
private fun cleanBreaks(part: String, isEnd: Boolean, join: Boolean): String = buildString {
    var i = 0
    while (i < part.length) {
        if (!breaks(part[i])) {
            append(part[i++])
            continue
        }
        val start = i
        while (i < part.length && breaks(part[i])) i++
        val edge = start == 0 || (isEnd && i == part.length)
        if (!join && !edge) append(' ')
    }
}

/** Line breaks, tabs and other control characters (Unicode line and paragraph separators too). */
private fun breaks(c: Char) = c.isISOControl() || c == '\u2028' || c == '\u2029'

/**
 * How many composed fields show [field]: two for a moment when the phone turns, as portrait and
 * landscape each have their own. The editing starts with the first and ends with the last.
 */
class ShownFields(private val field: SearchField) {
    private var count = 0

    /** A field comes up on [text]; true if another shows this already: the same editing goes on in it. */
    fun startIn(text: String): Boolean {
        val goesOn = count > 0
        if (!goesOn) field.start(text)
        return goesOn
    }

    fun add() {
        count++
        field.current = true
    }

    fun remove() {
        count--
        if (count == 0) field.end()
    }
}
