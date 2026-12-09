package dev.nerzouille.koan.ui.overview

import dev.nerzouille.koan.ui.theme.StackTokens

/**
 * Rubber band: [raw] overscroll (slots past an end, ≥ 0) as shown on screen. It starts at
 * StackTokens.RUBBER_BAND of the finger and eases towards [limit], never reaching it.
 */
internal fun band(raw: Float, limit: Float): Float =
    if (raw <= 0f) raw else limit * (1f - 1f / (raw * StackTokens.RUBBER_BAND / limit + 1f))

/** The raw overscroll that [band] shows as [shown] (the inverse, for a drag that goes on). */
internal fun unband(shown: Float, limit: Float): Float {
    if (shown <= 0f) return shown
    val s = shown.coerceAtMost(limit * 0.999f)
    return limit / StackTokens.RUBBER_BAND * (1f / (1f - s / limit) - 1f)
}

/** [pos] moved by [delta] slots in a range [0, last]: free inside, rubber-banded past either end. */
internal fun bandedMove(pos: Float, delta: Float, last: Float, limit: Float): Float {
    val raw = when {
        pos < 0f -> -unband(-pos, limit)
        pos > last -> last + unband(pos - last, limit)
        else -> pos
    } + delta
    return when {
        raw < 0f -> -band(-raw, limit)
        raw > last -> last + band(raw - last, limit)
        else -> raw
    }
}
