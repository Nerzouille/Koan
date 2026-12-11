package dev.nerzouille.koan.screenshots

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import dev.nerzouille.koan.ui.overview.CardModel
import dev.nerzouille.koan.ui.overview.DrawerRow
import dev.nerzouille.koan.ui.overview.SpaceModel
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.SpaceColors

/** Fake spaces and tabs for golden images: example.* hosts and made-up names only (public repo). */
object Fakes {
    fun card(n: Int, active: Boolean = false, pinned: Boolean = false) =
        CardModel(id = "tab-$n", title = "Example page $n", url = "https://example.com/page-$n", active = active, pinned = pinned)

    @Composable
    fun spaces(): List<SpaceModel> = listOf(
        space("space-1", "Work", "💼", Color(0xFF5487F1), Color(0xFFB56DF4)),
        space("space-2", "Reading", "📚", Color(0xFFF25D9B), Color(0xFFD263C6)),
        space("space-3", "Trips", "✈️", Color(0xFF4FB38A), Color(0xFF5487F1)),
    )

    @Composable
    private fun space(uuid: String, name: String, icon: String, from: Color, to: Color) = SpaceModel(
        uuid = uuid,
        name = name,
        icon = icon,
        gradient = listOf(from, to),
        colors = SpaceColors.of(listOf(from, to), KoanTheme.colors),
        essentials = (1..4).map { card(it) },
        pinned = listOf(
            DrawerRow.Folder("folder-1", "Projects", null, depth = 0, collapsed = false, count = 2),
            DrawerRow.Tab(card(5, pinned = true), depth = 1, folderId = "folder-1"),
            DrawerRow.Tab(card(6, pinned = true), depth = 1, folderId = "folder-1"),
            DrawerRow.Tab(card(7, pinned = true), depth = 0),
        ),
        stack = (8..12).map { card(it, active = it == 12) },
    )
}
