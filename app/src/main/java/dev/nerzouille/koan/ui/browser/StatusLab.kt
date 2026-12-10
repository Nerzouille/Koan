package dev.nerzouille.koan.ui.browser

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import dev.nerzouille.koan.ui.overview.StackLab

/**
 * Status bar "Hide on scroll", which rule ([DockState.statusHidden]): it follows the dock (hidden
 * once the dock has slid away, back as soon as the dock comes back) in every build; dev, debug and
 * staging builds (never a release build) can switch to the first rule in Settings › Debug, hidden
 * past twice its height and back only at the very top of the page, to compare the two.
 */
object StatusLab {
    var followDock by mutableStateOf(true)
        private set

    private var prefs: android.content.SharedPreferences? = null

    fun load(context: Context) {
        if (!StackLab.available || prefs != null) return
        val p = context.getSharedPreferences("stack_lab", Context.MODE_PRIVATE)
        prefs = p
        followDock = p.getBoolean("status_follows_dock", true)
    }

    fun followDock(on: Boolean) {
        if (!StackLab.available) return
        followDock = on
        prefs?.edit { putBoolean("status_follows_dock", on) }
    }
}
