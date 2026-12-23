package dev.nerzouille.koan.ui.settings

import dev.nerzouille.koan.ui.icons.ZEN_ICON_NAMES

/**
 * The icons a space made on the phone can take: Zen's selectable icons that Koan ships
 * (res/drawable/zen_<name>.xml), stored the way Zen stores them, so sync and a later write-back
 * need no mapping; or one emoji. Drawn as Zen draws them (docs/DESIGN_SYSTEM.md "Icon style").
 */
object SpaceIcons {
    /** The grid's first icons: a small, varied set of Zen's (the drawable names, without `zen_`). */
    val presets = listOf(
        "briefcase", "book", "school", "code", "terminal", "globe", "heart",
        "star", "music", "video", "image", "palette", "cafe", "cutlery",
        "airplane", "map", "location", "people", "chat", "mail", "wallet",
        "card", "game_controller", "rocket", "leaf", "sun", "moon", "flame",
    )

    /** A new space's icon until one is picked. */
    val DEFAULT = address("circle")

    /** Zen's address for its selectable icon [name] (ZenIcon draws it from `zen_<name>`). */
    fun address(name: String) = "chrome://browser/skin/zen-icons/selectable/${name.replace('_', '-')}.svg"

    /** What a space is called once [typed] is applied: trimmed, and an empty name keeps [original]. */
    fun nameToSave(typed: String, original: String) = typed.trim().ifEmpty { original }

    /** A new space's name: "New space", or the first "New space N" not taken. */
    fun newName(taken: Collection<String>): String =
        generateSequence(1) { it + 1 }.map { if (it == 1) NEW else "$NEW $it" }.first { it !in taken }

    private const val NEW = "New space"

    /** An emoji icon (not an icon address). */
    fun isEmoji(icon: String) = icon.isNotBlank() && !icon.contains('/') && !icon.contains(':')

    /** Every Zen icon, the grid's: the common ones first, then the rest in Zen's order. */
    val all: List<String> = presets + ZEN_ICON_NAMES.filterNot { it in presets }
}
