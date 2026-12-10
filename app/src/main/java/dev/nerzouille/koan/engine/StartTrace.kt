package dev.nerzouille.koan.engine

import android.util.Log
import dev.nerzouille.koan.ui.overview.StackLab

/**
 * Debug trace of what decides the shown tab around a return to the front (start page, opens,
 * engine removals), under logcat tag `KoanStart`. Dev, debug and staging builds only; never ids
 * of real pages beyond Koan's own tab uuids, never urls.
 */
object StartTrace {
    private const val TAG = "KoanStart"

    fun log(message: String) {
        if (StackLab.available) Log.d(TAG, message)
    }
}
