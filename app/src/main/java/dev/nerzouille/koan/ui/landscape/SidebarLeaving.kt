package dev.nerzouille.koan.ui.landscape

import androidx.compose.animation.core.animate
import androidx.compose.foundation.lazy.LazyListLayoutInfo
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.nerzouille.koan.ui.kit.rememberAnimationsOff
import dev.nerzouille.koan.ui.overview.CardModel
import dev.nerzouille.koan.ui.theme.DrawerTokens
import dev.nerzouille.koan.ui.theme.Motion

/** A closed tab's row on its way out: it slides up under the row above ([after]), [progress] 0..1. */
@Stable
internal class LeavingRow(val card: CardModel, val after: String?, val current: Boolean, val room: ListRoom) {
    var progress by mutableFloatStateOf(0f)
}

/**
 * How a list closes the gap of one row, in px: the rows below come up by [up], what the list still
 * has under its edge; at its end, those above come down by the rest, [down], as far as it was scrolled.
 */
internal class ListRoom(val up: Float, val down: Float) {
    companion object {
        /** [under]: what is left below the list's edge (negative: it is shorter than its place); [over]: above. */
        fun of(row: Float, under: Float, over: Float): ListRoom {
            val down = (row - under).coerceIn(0f, row).coerceAtMost(over.coerceAtLeast(0f))
            return ListRoom(row - down, down)
        }

        fun of(row: Float, info: LazyListLayoutInfo): ListRoom {
            val first = info.visibleItemsInfo.first()
            val last = info.visibleItemsInfo.last()
            val end = last.offset + last.size + info.afterContentPadding
            val under = if (last.index == info.totalItemsCount - 1) end - info.viewportEndOffset else null
            val over = if (first.index == 0) info.viewportStartOffset + info.beforeContentPadding - first.offset else null
            return of(row, under?.toFloat() ?: row, over?.toFloat() ?: row)
        }
    }
}

/**
 * Rows leaving a list (Compose's own item animation fades them in place, and moves only the others).
 * A closed tab stays in [shown] until its row is gone; every row under it slides with it, in the
 * layers: the list is laid out twice, at the start and at the end.
 */
@Stable
internal class LeavingRows {
    var rows by mutableStateOf(emptyList<LeavingRow>())
    private var known: List<CardModel>? = null

    /** The tabs to show for [cards], the leaving ones where they were. [start] null: this one just goes. */
    fun shown(cards: List<CardModel>, start: (CardModel, after: String?) -> LeavingRow?): List<CardModel> {
        val before = known
        val ids = cards.map { it.id }
        rows.filter { it.card.id !in ids }.let { if (it.size != rows.size) rows = it }
        if (before != null && before.size - 1 == cards.size) {
            val i = before.indexOfFirst { it.id !in ids }
            if (i >= 0 && before.filter { it.id in ids }.map { it.id } == ids) {
                start(before[i], before.getOrNull(i - 1)?.id)?.let { rows = rows + it }
            }
        }
        known = cards
        return merged(cards)
    }

    private fun merged(cards: List<CardModel>): List<CardModel> {
        val all = cards.toMutableList()
        rows.forEach { row -> all.add(all.indexOfFirst { it.id == row.after } + 1, row.card) }
        return all
    }

    /** The rows leaving above the one at [index] of [shown]. */
    fun above(shown: List<CardModel>, index: Int): List<LeavingRow> =
        rows.filter { row -> shown.indexOfFirst { it.id == row.card.id } in 0 until index }

    /** How much further down the list draws while rows leave: what comes up is already there. */
    fun under(): Float = rows.sumOf { it.room.up.toDouble() }.toFloat()
}

@Composable
internal fun rememberLeavingRows(list: LazyListState): LeavingRows {
    val leaving = remember { LeavingRows() }
    leaving.rows.forEach { row ->
        key(row.card.id) {
            LaunchedEffect(row) {
                animate(0f, 1f, animationSpec = Motion.CardSlot) { v, _ ->
                    if (row.room.down > 0f) list.dispatchRawDelta(-row.room.down * (v - row.progress))
                    row.progress = v
                }
                leaving.rows = leaving.rows - row
            }
        }
    }
    return leaving
}

/** [cards] with the ones just closed; [active] tells the current tab. A row out of sight just goes. */
@Composable
internal fun LeavingRows.shown(
    list: LazyListState,
    cards: List<CardModel>,
    prefix: String,
    active: (CardModel) -> Boolean,
): List<CardModel> {
    val still = rememberAnimationsOff()
    val row = with(LocalDensity.current) { DrawerTokens.PinnedRowHeight.toPx() }
    return shown(cards) { card, after ->
        val info = Snapshot.withoutReadObservation { list.layoutInfo }
        if (still || info.visibleItemsInfo.none { it.key == prefix + card.id }) return@shown null
        LeavingRow(card, after, active(card), ListRoom.of(row, info))
    }
}

/** Under rows that leave ([above]): up with them, all at once. */
internal fun Modifier.followUp(above: List<LeavingRow>): Modifier = if (above.isEmpty()) this else graphicsLayer {
    translationY = -above.sumOf { it.progress.toDouble() }.toFloat() * DrawerTokens.PinnedRowHeight.toPx()
}

/** The leaving row itself: up, and cut where the row above ends. */
internal fun Modifier.slideUnder(row: LeavingRow): Modifier = graphicsLayer { translationY = -row.progress * size.height }
    .drawWithContent { clipRect(top = row.progress * size.height) { this@drawWithContent.drawContent() } }

@Composable
internal fun LeavingRows.underDp(): Dp = if (rows.isEmpty()) 0.dp else with(LocalDensity.current) { under().toDp() }
