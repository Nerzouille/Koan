package dev.nerzouille.koan.ui.overlays

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.nerzouille.koan.data.SpaceWithTabs
import dev.nerzouille.koan.engine.Components
import dev.nerzouille.koan.ui.Overlays
import dev.nerzouille.koan.ui.kit.Toast
import dev.nerzouille.koan.ui.kit.undoToast
import dev.nerzouille.koan.ui.settings.SpaceEditUi
import dev.nerzouille.koan.ui.settings.SpaceIcons
import dev.nerzouille.koan.ui.settings.SpaceItem
import dev.nerzouille.koan.ui.settings.SpaceSheetContent
import dev.nerzouille.koan.ui.settings.SpacesUi
import dev.nerzouille.koan.ui.sheet.Detent
import dev.nerzouille.koan.ui.sheet.KoanSheet
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Settings › Spaces wired to the repository (docs/plans/LOCAL_SPACES_PLAN.md step 2): the list,
 * reorder, "New space" (made at once, then its sheet opens).
 */
@Composable
internal fun rememberSpacesUi(components: Components, overlays: Overlays, scope: CoroutineScope): SpacesUi {
    val repo = components.spaces
    val spaces by repo.spaces.collectAsStateWithLifecycle()
    val items = remember(spaces) { spaces.map { it.item() } }
    return remember(items) {
        SpacesUi(
            items = items,
            onNew = {
                scope.launch {
                    val name = SpaceIcons.newName(items.map { it.name })
                    overlays.editSpace(repo.edits.create(name, SpaceIcons.DEFAULT, emptyList()))
                }
            },
            onOpen = overlays::editSpace,
            onReorder = { uuids -> scope.launch { repo.edits.reorder(uuids) } },
        )
    }
}

/**
 * The space edit sheet ([Overlays.editSpace]): each change goes to Room as it's made. Delete asks
 * on the ask card, then the toast offers Undo (the same space back, same uuid, with its tabs, pins
 * and folders). Closes by itself if its space goes away.
 */
@Composable
internal fun SpaceSheetOverlay(components: Components, overlays: Overlays, scope: CoroutineScope, onToast: (Toast) -> Unit) {
    val repo = components.spaces
    val spaces by repo.spaces.collectAsStateWithLifecycle()
    val recentEmoji by components.settings.spaceRecentEmoji.collectAsStateWithLifecycle(emptyList())
    val uuid = overlays.editingSpace
    val entry = spaces.firstOrNull { it.space.uuid == uuid }
    LaunchedEffect(entry == null) { if (entry == null) overlays.spaceSheet.animateTo(Detent.Closed) }
    entry ?: return
    val item = entry.item()
    val ui = SpaceEditUi(
        item = item,
        spaces = spaces.map { it.item() },
        canDelete = spaces.size > 1,
        recentEmoji = recentEmoji,
        onSwitch = { overlays.editingSpace = it },
        onNew = {
            scope.launch {
                val name = SpaceIcons.newName(spaces.map { it.space.name })
                overlays.editingSpace = repo.edits.create(name, SpaceIcons.DEFAULT, emptyList())
            }
        },
        onRename = { name -> scope.launch { latest(repo, item.uuid)?.let { repo.edits.update(it.copy(name = name)) } } },
        onIcon = { icon ->
            scope.launch {
                latest(repo, item.uuid)?.let { repo.edits.update(it.copy(icon = icon)) }
                if (SpaceIcons.isEmoji(icon)) components.settings.addSpaceRecentEmoji(icon)
            }
        },
        onTheme = { theme ->
            scope.launch {
                latest(repo, item.uuid)?.let {
                    repo.edits.update(it.copy(gradientColors = theme?.colors.orEmpty(), theme = theme?.toJson()))
                }
            }
        },
        onDelete = {
            val text = when (item.tabs) {
                0 -> "Undo brings it back."
                1 -> "Its tab closes with it. Undo brings the space and its tab back."
                else -> "Its ${item.tabs} tabs close with it. Undo brings the space and its tabs back."
            }
            overlays.ask("Delete “${item.name}”?", text, "Delete") {
                scope.launch {
                    val deleted = repo.edits.delete(item.uuid) ?: return@launch
                    overlays.spaceSheet.animateTo(Detent.Closed)
                    onToast(undoToast("Space deleted") { scope.launch { repo.edits.restore(deleted) } })
                }
            }
        },
    )
    KoanSheet(overlays.spaceSheet, overlays.spaceSheetNav, liftWithKeyboard = true) { _, page ->
        SpaceSheetContent(ui, page, overlays.spaceSheet)
    }
}

/** The space as Room has it now (each edit copies the latest row, so quick edits don't undo each other). */
private fun latest(repo: dev.nerzouille.koan.data.SpacesRepository, uuid: String) =
    repo.spaces.value.firstOrNull { it.space.uuid == uuid }?.space

private fun SpaceWithTabs.item() = SpaceItem(
    uuid = space.uuid,
    name = space.name,
    icon = space.icon,
    gradient = space.gradientColors,
    zen = space.zenOrigin,
    tabs = stack.sumOf { it.tabs.size },
    theme = space.theme,
)
