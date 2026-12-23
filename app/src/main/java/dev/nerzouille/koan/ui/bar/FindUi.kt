package dev.nerzouille.koan.ui.bar

import androidx.compose.runtime.Immutable

/** Find in page: its state and what it does, for the dock's row and the landscape sidebar's tools. */
@Immutable
class FindUi(
    /** What was typed, for a field that shows again (the phone turned). */
    val query: String,
    /** "3/12", "0/0" for no match, or empty before the first search. */
    val count: String,
    val onQuery: (String) -> Unit,
    val onNext: (forward: Boolean) -> Unit,
    val onClose: () -> Unit,
)
