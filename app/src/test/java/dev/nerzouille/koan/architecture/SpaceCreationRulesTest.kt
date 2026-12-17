package dev.nerzouille.koan.architecture

import com.lemonappdev.konsist.api.Konsist
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Where a space can be made (owner, 2026-12-18): Settings › Spaces' "New space" row and the "+" at
 * the end of the edit sheet's strip. Never from the overview's strip or the dock's switcher.
 */
class SpaceCreationRulesTest {
    private val files = Konsist.scopeFromProduction().files.filter { KOAN_MAIN in it.path }
    private fun calling(call: String) = files
        .filter { call in it.text.replace(lineComment, "") }
        .map { it.path.substringAfter(KOAN_MAIN) }
        .toSet()

    @Test
    fun spacesAreMadeOnlyFromTheSpacesSettingsWiring() =
        assertEquals(setOf("ui/overlays/SpacesSettings.kt"), calling("edits.create("))

    @Test
    fun theStripWithThePlusIsOnlyInTheEditSheet() =
        assertEquals(setOf("ui/settings/SpaceSheet.kt", "ui/settings/SheetSpaceSwitcher.kt"), calling("SheetSpaceSwitcher("))

    @Test
    fun noPlusInTheOverviewStripOrTheDockSwitcher() {
        val strips = setOf("ui/bar/WorkspaceSwitcher.kt", "ui/overview/SpaceTitle.kt", "ui/overview/SpacePager.kt")
        assertEquals(emptySet<String>(), calling("KoanIcons.Plus") intersect strips)
    }

    private companion object {
        const val KOAN_MAIN = "/app/src/main/java/dev/nerzouille/koan/"
        val lineComment = Regex("""//[^\n]*""")
    }
}
