package dev.nerzouille.koan.ui.search

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import dev.nerzouille.koan.ui.overview.StackLab

/** The search sheet's look: the card stack (owner, 2026-12-04), or beta.1's groups to compare. */
enum class SearchSheetStyle(val short: String) {
    /** Groups above the field, suggestions as chips. */
    Old("Old"),

    /** Claude Design's "refined cards": the best result on the field, cards stacked upward. */
    New("New"),
}

/**
 * The search sheet look: [SearchSheetStyle.New] in every build; dev, debug and staging builds
 * (never a release build) can switch to Old live, from the chip on the sheet or Settings › Debug ›
 * Search sheet, kept in the app's preferences.
 */
object SearchLab {
    var style by mutableStateOf(SearchSheetStyle.New)
        private set

    val available: Boolean get() = StackLab.available

    private var prefs: android.content.SharedPreferences? = null

    fun load(context: Context) {
        if (!available || prefs != null) return
        val p = context.getSharedPreferences("stack_lab", Context.MODE_PRIVATE)
        prefs = p
        style = SearchSheetStyle.entries.firstOrNull { it.name == p.getString("search", null) } ?: SearchSheetStyle.New
    }

    fun select(s: SearchSheetStyle) {
        if (!available) return
        style = s
        prefs?.edit { putString("search", s.name) }
    }

    fun toggle() = select(if (style == SearchSheetStyle.New) SearchSheetStyle.Old else SearchSheetStyle.New)
}
