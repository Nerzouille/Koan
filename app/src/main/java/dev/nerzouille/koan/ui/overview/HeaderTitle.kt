package dev.nerzouille.koan.ui.overview

import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor

/** One title of the header: a space's, or Private's ([space] null). [offset] in rows: 0 = in place, 1 = just below. */
internal class HeaderTitle(val key: String, val space: SpaceModel?, val offset: () -> Float)

/** The titles between which [pager] is: the settled space's alone at rest. */
@Composable
internal fun spaceTitles(spaces: List<SpaceModel>, pager: SpacePager): List<HeaderTitle> {
    val shown by remember(pager) { derivedStateOf { titlesAt(pager.pos, pager.settled, pager.target) } }
    return shown.mapNotNull { i ->
        spaces.getOrNull(i)?.let { space -> HeaderTitle(space.uuid, space) { titleOffset(i, pager.pos, pager.settled, pager.target) } }
    }
}

/** A space further than the next one is one roll away too: the ones between are never shown. */
internal fun titlesAt(pos: Float, from: Int, to: Int): List<Int> =
    if (abs(to - from) > 1) listOf(from, to) else (floor(pos).toInt()..ceil(pos).toInt()).toList()

internal fun titleOffset(i: Int, pos: Float, from: Int, to: Int): Float =
    if (abs(to - from) > 1) {
        val step = if (to > from) 1f else -1f
        val done = (pos - from) / (to - from)
        if (i == from) -done * step else (1f - done) * step
    } else {
        i - pos
    }
