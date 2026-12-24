package dev.nerzouille.koan.ui.bar

import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView

/**
 * Whether the phone is turning: the system takes the keyboard away for it, which is not a Back.
 * Either the display has turned and this field not yet, or this one is new, for a find or a
 * search that was already going ([again]): the other orientation's has just left.
 */
@Composable
internal fun rememberTurning(again: Boolean): () -> Boolean {
    val view = LocalView.current
    return remember {
        val rotation = view.display?.rotation
        val since = SystemClock.uptimeMillis();
        { view.display?.rotation != rotation || (again && SystemClock.uptimeMillis() - since < TURN_MS) }
    }
}

private const val TURN_MS = 1_000L
