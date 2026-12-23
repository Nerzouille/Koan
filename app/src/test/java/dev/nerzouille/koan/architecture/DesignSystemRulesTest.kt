package dev.nerzouille.koan.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.declaration.KoFileDeclaration
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * docs/DESIGN_SYSTEM.md rules, checked on the app's source (Konsist parses the files; it sees
 * declarations and imports, not call sites, so call rules are text matches with comments removed).
 *
 * The two lists below hold the files that already broke a rule when it was added (2026-12-11).
 * They only shrink: a file leaves the list when its values move into tokens, and the test fails if
 * a listed file no longer needs to be there. A new file never joins them.
 */
class DesignSystemRulesTest {
    private val files = Konsist.scopeFromProduction().files.filter { KOAN_MAIN in it.path }

    /** Sheets and dialogs go through KoanSheet / KoanCard (ui/sheet) or the dock popups. */
    @Test
    fun sheetsAndDialogsGoThroughKoansOwnContainers() {
        val call = Regex("""\b(ModalBottomSheet|BottomSheetScaffold|AlertDialog|BasicAlertDialog|Dialog|Popup)\s*\(""")
        val offenders = files
            .filterNot { it.inPackage("ui.sheet") || it.name == "DockPopup" }
            .filter { call.containsMatchIn(it.code()) }
        assertNone("Use KoanSheet / KoanCard (ui/sheet) or DockPopup instead of a Material sheet or dialog", offenders)
    }

    /** No plain Material component where Koan has its own (DESIGN_SYSTEM §3). */
    @Test
    fun noPlainMaterialWhereKoanHasItsOwn() {
        val ownInstead = mapOf(
            "Button" to "ui/kit/Buttons.kt", "TextButton" to "ui/kit/Buttons.kt", "OutlinedButton" to "ui/kit/Buttons.kt",
            "Switch" to "KoanToggle", "Checkbox" to "KoanToggle",
            "TextField" to "KoanField", "OutlinedTextField" to "KoanField",
            "HorizontalDivider" to "KoanDivider", "Divider" to "KoanDivider",
            "IconButton" to "ui/kit/IconButton.kt", "Snackbar" to "KoanToast", "DropdownMenu" to "DockPopup",
            "Card" to "KoanCard", "ModalBottomSheet" to "KoanSheet",
        )
        val offenders = files.flatMap { file ->
            file.imports.mapNotNull { import ->
                val simple = import.name.removePrefix("androidx.compose.material3.")
                ownInstead[simple]?.takeIf { import.name.startsWith("androidx.compose.material3.") }
                    ?.let { "${file.path.relative()}: material3.$simple (use $it)" }
            }
        }
        assertTrue("Koan has its own component for these:\n" + offenders.joinToString("\n"), offenders.isEmpty())
    }

    /** Colours come from KoanPalette / tokens: no Color(0x…) outside ui/theme and *Tokens objects. */
    @Test
    fun noRawColoursOutsideTokens() = checkShrinkingRule(Regex("""\bColor\(0x"""), rawColourFiles, "raw Color(0x…)")

    /** Sizes come from tokens: no `<n>.dp` (other than 0.dp) outside ui/theme and *Tokens objects. */
    @Test
    fun noRawDpOutsideTokens() = checkShrinkingRule(Regex("""(?<![\w.])(?!0+(\.0+)?\.dp)\d+(\.\d+)?f?\.dp\b"""), rawDpFiles, "raw dp")

    /** Font sizes come from tokens: no `<n>.sp` outside ui/theme and *Tokens objects. */
    @Test
    fun noRawSpOutsideTokens() = checkShrinkingRule(Regex("""(?<![\w.])\d+(\.\d+)?f?\.sp\b"""), rawSpFiles, "raw sp")

    /** Durations and springs come from Motion or a *Tokens object: no tween(<n>), durationMillis = <n>, stiffness = <n>. */
    @Test
    fun noRawMotionOutsideTokens() = checkShrinkingRule(rawMotion, emptySet(), "raw duration or spring")

    /**
     * Text is edited in Koan's own fields: KoanField (ui/kit) for lists, settings and prompts, and
     * the address field (AddressRow) for every search state. A raw BasicTextField anywhere else
     * is a second field to keep in step.
     */
    @Test
    fun rawTextFieldsOnlyInKoansOwnFields() {
        val call = Regex("""\bBasicTextField\s*\(""")
        val breaking = files.filter { call.containsMatchIn(it.code()) }.map { it.path.relative() }.toSet()
        val added = breaking - textFieldFiles
        assertTrue("Use KoanField (ui/kit) instead of a raw BasicTextField:\n" + added.sorted().joinToString("\n"), added.isEmpty())
        val fixed = textFieldFiles - breaking
        assertTrue("No BasicTextField left in these: remove them from the list:\n" + fixed.sorted().joinToString("\n"), fixed.isEmpty())
    }

    /**
     * One search field for every state (new tab, a page's address, the overview, private): the
     * SearchField state lives in KoanRoot, its field in AddressRow, its suggestions in SearchSheet.
     * No second search field, bar or sheet.
     */
    @Test
    fun oneSearchField() {
        val searchUi = Regex("""\b(class|fun)\s+(\w*Search(Field|Bar|Box|Sheet|Input)\w*)\b""")
        val declared = files.flatMap { f -> searchUi.findAll(f.code()).map { "${f.path.relative()}: ${it.groupValues[2]}" } }.sorted()
        assertTrue(
            "A second search field, bar or sheet: extend SearchField / AddressRow / SearchSheet instead:\n" +
                (declared - searchDeclarations).joinToString("\n"),
            (declared - searchDeclarations).isEmpty(),
        )
        val made = files.filter { Regex("""\bSearchField\(\)""").containsMatchIn(it.code()) }.map { it.path.relative() }.toSet()
        // AddressRow's default argument is for its previews and goldens.
        val allowed = setOf("ui/KoanRoot.kt", "ui/bar/AddressRow.kt")
        assertTrue("SearchField() is made in KoanRoot only (one state for every search): $made", allowed.containsAll(made))
        val sheets = files.filter { Regex("""\bSearchSheet\s*\(""").containsMatchIn(it.code()) }.map { it.path.relative() }.toSet()
        assertTrue("SearchSheet is shown from KoanRoot only: $sheets", sheets == setOf("ui/KoanRoot.kt", "ui/search/SearchSheet.kt"))
    }

    /**
     * One container around the field: what is behind the results is drawn once, by KoanRoot, under
     * SearchSheet and LandscapeSearch both (turning the phone keeps it),
     * and the dock's tray by KoanBar alone (each declared in its own file), whatever the state.
     */
    @Test
    fun oneSearchContainer() {
        fun usedIn(call: String) = files.filter { Regex("""\b$call\s*\(""").containsMatchIn(it.code()) }.map { it.path.relative() }.toSet()
        val backdrops = usedIn("SearchBackdrop")
        assertTrue(
            "SearchBackdrop is drawn by KoanRoot only: $backdrops",
            backdrops == setOf("ui/search/SearchBackdrop.kt", "ui/KoanRoot.kt"),
        )
        val trays = usedIn("drawSearchTray")
        assertTrue("The search tray is drawn by KoanBar only: $trays", trays == setOf("ui/bar/TrayPaths.kt", "ui/bar/KoanBar.kt"))
    }

    /**
     * Motion comes from tokens (`Motion`, `*Tokens`): no `spring(…)` with a number in it outside
     * ui/theme and *Tokens objects. `spring(dampingRatio = 1f, stiffness = 420f)` in a screen is a
     * new token; `spring(Motion.TOY_DAMPING, SomeTokens.STIFFNESS)` is fine.
     */
    @Test
    fun noRawSpringsOutsideTokens() = checkShrinkingRule(rawSpring, rawSpringFiles, "raw spring(…)")

    private fun checkShrinkingRule(pattern: Regex, allowed: Set<String>, what: String) {
        val breaking = files
            .filterNot { it.inPackage("ui.theme") }
            .filter { pattern.containsMatchIn(it.codeOutsideTokens()) }
            .map { it.path.relative() }
            .toSet()
        val added = breaking - allowed
        val fixed = allowed - breaking
        assertTrue("New $what (move it into a *Tokens object or ui/theme):\n" + added.sorted().joinToString("\n"), added.isEmpty())
        assertTrue("No $what left in these: remove them from the list in this test:\n" + fixed.sorted().joinToString("\n"), fixed.isEmpty())
    }

    private fun assertNone(message: String, offenders: List<KoFileDeclaration>) =
        assertTrue("$message:\n" + offenders.joinToString("\n") { it.path.relative() }, offenders.isEmpty())

    private fun KoFileDeclaration.inPackage(suffix: String) = packagee?.name?.endsWith(suffix) == true

    /** The file's text without comments (a rule never fires on a comment). */
    private fun KoFileDeclaration.code(): String = text.replace(blockComment, " ").replace(lineComment, "")

    /** [code] without the bodies of objects named `*Tokens`, where raw values belong. */
    private fun KoFileDeclaration.codeOutsideTokens(): String =
        objects(includeNested = true).filter { it.name.endsWith("Tokens") }
            .fold(text) { acc, tokens -> acc.replace(tokens.text, "") }
            .replace(blockComment, " ").replace(lineComment, "")

    private fun String.relative() = substringAfter(KOAN_MAIN)

    private companion object {
        /** Koan's own sources only (reference/ holds a read-only Z-Sync clone). */
        const val KOAN_MAIN = "/app/src/main/java/dev/nerzouille/koan/"
        val blockComment = Regex("""/\*.*?\*/""", RegexOption.DOT_MATCHES_ALL)
        val lineComment = Regex("""//[^\n]*""")
        val rawMotion = Regex("""\btween(<[^>]*>)?\(\s*\d|\bdurationMillis\s*=\s*\d|\bstiffness\s*=\s*\d""")

        /** A `spring(` call (type argument allowed) with a number literal among its arguments. */
        val rawSpring = Regex("""\bspring\s*(<[^>]*>)?\s*\((?:[^()]|\([^()]*\))*?(?<![\w.])\d+(\.\d+)?f?\b""")

        /** Files with raw colours when the rule came in; each to move into tokens over time. */
        val rawColourFiles = setOf(
            "ui/menu/PagePrompts.kt",
        )

        /** Files with raw springs when the rule came in (2026-12-19); each to move into tokens over time. */
        val rawSpringFiles = setOf(
            "ui/overview/StackState.kt",
            "ui/search/SearchCards.kt",
        )

        /** Files with raw sp when the rule came in (2026-12-18); they shrink with normal work. */
        val rawSpFiles = setOf(
            "ui/player/StandalonePlayer.kt",
        )

        /** Files that may call BasicTextField: the kit's field, the address and find fields, two prompts with their own look. */
        val textFieldFiles = setOf(
            "ui/kit/KoanField.kt",
            "ui/bar/AddressRow.kt",
            "ui/bar/FindBar.kt",
            "ui/menu/PagePrompts.kt",
            "ui/menu/DuplicateDownloadPrompt.kt",
        )

        /** The search UI's declarations: [oneSearchField] fails on any other. */
        val searchDeclarations = listOf(
            "ui/search/SearchField.kt: SearchField",
            "ui/search/SearchSheet.kt: SearchSheet",
        )

        /** Files with raw dp when the rule came in; they shrink with normal work, no mass refactor. */
        val rawDpFiles = setOf(
            "ui/icons/KoanIcons.kt",
            "ui/kit/KoanDivider.kt",
            "ui/player/StandalonePlayer.kt",
            "ui/search/PickerMorph.kt",
            "ui/settings/StackStylePage.kt",
            "ui/tour/Welcome.kt",
        )
    }
}
