package dev.nerzouille.koan.ui.kit

import android.content.Context
import androidx.compose.runtime.mutableStateMapOf
import androidx.core.content.edit
import dev.nerzouille.koan.ui.overview.StackLab

/**
 * One design under test: [key] in prefs and adb, its [title] in Settings › Debug, its [options]
 * (0 = today's look, always what a release build gets). [default]: what the lab starts on.
 */
data class LabSwitch(val key: String, val title: String, val options: List<String>, val default: Int = 0)

/**
 * Design lab: looks under test, side by side on the phone (owner, 2026-12-19). Dev, debug and
 * staging builds only ([StackLab.available]); a release build always gets option 0, today's look.
 * Pick one in Settings › Debug, or from adb for screenshots:
 * `adb shell am start -n <app id>/dev.nerzouille.koan.MainActivity --es debug_lab <key>=<option index>`.
 * A switch is read in composition (or in a layer): picking another option recomposes only its readers.
 */
object DesignLab {
    /** Every switch, in the order Settings shows them. Each lab branch adds its own entry here. */
    val switches: List<LabSwitch> = listOf(
        LabSwitch(LANDSCAPE, "Landscape", listOf("Off", "Sidebar")),
        LabSwitch(SIDEBAR_TINT, "Sidebar space colour", listOf("Off", "On switch", "Always 24%", "Always 14%"), default = 1),
        LabSwitch(LANDSCAPE_SEARCH, "Landscape search", listOf("Row above the field", "Field beside the list", "Field in the sidebar")),
    )

    /** LANDSCAPE_SPEC.md first draft: the phone may turn, and landscape swaps the dock for a sidebar. */
    const val LANDSCAPE = "landscape"

    /** The panel takes the space's colour: ui/landscape SpaceTint, same order. */
    const val SIDEBAR_TINT = "sidebar_tint"

    /** Where the field and its results go above a landscape keyboard: ui/landscape SearchPlace, same order. */
    const val LANDSCAPE_SEARCH = "landscape_search"

    private val chosen = mutableStateMapOf<String, Int>()
    private var prefs: android.content.SharedPreferences? = null

    fun load(context: Context) {
        if (!StackLab.available || prefs != null) return
        val p = context.getSharedPreferences("design_lab", Context.MODE_PRIVATE)
        prefs = p
        switches.forEach { s -> chosen[s.key] = p.getInt(s.key, s.default).coerceIn(0, s.options.lastIndex) }
    }

    /** The option picked for [key]: 0 (today's look) in a release build or before [load]. */
    fun option(key: String): Int = if (StackLab.available) chosen[key] ?: 0 else 0

    fun select(key: String, option: Int) {
        if (!StackLab.available) return
        val s = switches.firstOrNull { it.key == key } ?: return
        chosen[key] = option.coerceIn(0, s.options.lastIndex)
        prefs?.edit { putInt(key, chosen[key] ?: 0) }
    }

    /** `key=index` from a debug intent; true when it named a switch. */
    fun fromIntent(arg: String?): Boolean {
        val parts = arg?.split('=', limit = 2)?.takeIf { it.size == 2 && switches.any { s -> s.key == it[0] } }
        parts?.let { select(it[0], it[1].toIntOrNull() ?: 0) }
        return parts != null
    }
}
