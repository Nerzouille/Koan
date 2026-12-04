package dev.nerzouille.koan.ui.search

import androidx.compose.ui.unit.Dp
import dev.nerzouille.koan.ui.theme.BarTokens
import dev.nerzouille.koan.ui.theme.SearchCardTokens

/**
 * Where the address field sits while the New sheet is open, all from tokens: a tray on the
 * keyboard, [Gap] around the field (the ✕ inside it), the tray's top corners concentric with the
 * field pill. The field's bottom is [Gap] above the keyboard and its top [Gap] below the tray's top
 * edge: the gaps above and below are the same. "@" grows the tray upward into the engine picker
 * ([PickerMorph]).
 *
 * The dock keeps its size (its rows are never laid out again): the field row moves down by
 * [Drop], and the tray is drawn from [TrayInset] below the row's top.
 */
object FieldLayout {
    val Gap: Dp get() = SearchCardTokens.FieldGap

    /** Below the field inside its row when centred, plus the dock's margin under the row. */
    private val below: Dp get() = (BarTokens.AddressRowHeight - BarTokens.FieldHeight) / 2 + BarTokens.BottomMargin

    /** How far the field row moves down so the field ends [Gap] above the keyboard. */
    val Drop: Dp get() = below - Gap

    /** The tray's top edge below the field row's top: [Gap] above the field. */
    val TrayInset: Dp get() = (BarTokens.AddressRowHeight - BarTokens.FieldHeight) / 2 + Drop - Gap

    /** The tray's top corners, concentric with the field pill. */
    val TrayRadius: Dp get() = BarTokens.FieldHeight / 2 + Gap

    /** The tray's top edge above the keyboard (where the "@" picker's content ends). */
    val TrayTop: Dp get() = Gap + BarTokens.FieldHeight + Gap

    /** The cards' lowest edge above the keyboard: AboveField over the tray. */
    val StackBottom: Dp get() = TrayTop + SearchCardTokens.AboveField
}
