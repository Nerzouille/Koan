package dev.nerzouille.koan.ui.kit

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.unit.Velocity
import kotlin.math.abs

/*
 * The two halves of a hand-written drag (batch 4, E7), shared by the bar and the sheet: wait for
 * the touch slop, then follow the finger until it lifts. The callers keep their own rules (which
 * drag it is, what moves) and their own `finally` for a gesture cancelled mid-drag.
 */

/** The finger passed the touch slop: the change that did, and the total travel so far. */
class Slop(val change: PointerInputChange, val total: Offset) {
    val horizontal: Boolean get() = abs(total.x) > abs(total.y)
}

/** Waits for pointer [id] to pass the touch slop. Null when it lifts (or is taken) first. */
suspend fun AwaitPointerEventScope.awaitSlop(
    id: PointerId,
    tracker: VelocityTracker,
    pass: PointerEventPass = PointerEventPass.Main,
): Slop? {
    var total = Offset.Zero
    while (true) {
        val change = awaitPointerEvent(pass).changes.firstOrNull { it.id == id } ?: return null
        if (!change.pressed || change.isConsumed) return null
        tracker.addPosition(change.uptimeMillis, change.position)
        total += change.positionChange()
        if (total.getDistance() > viewConfiguration.touchSlop) return Slop(change, total)
    }
}

/**
 * Follows pointer [id] until it lifts, giving every move to [onDrag] (and consuming it). Returns
 * the finger's velocity as it lifts, or zero when the pointer went away without lifting.
 */
suspend fun AwaitPointerEventScope.dragUntilUp(
    id: PointerId,
    tracker: VelocityTracker,
    pass: PointerEventPass = PointerEventPass.Main,
    onDrag: (Offset) -> Unit,
): Velocity {
    while (true) {
        val change = awaitPointerEvent(pass).changes.firstOrNull { it.id == id } ?: return Velocity.Zero
        if (!change.pressed) {
            change.consume()
            return tracker.calculateVelocity()
        }
        tracker.addPosition(change.uptimeMillis, change.position)
        onDrag(change.positionChange())
        change.consume()
    }
}
