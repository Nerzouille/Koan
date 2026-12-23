package dev.nerzouille.koan.ui.bar

import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import dev.nerzouille.koan.ui.icons.KoanIcons
import dev.nerzouille.koan.ui.privacy.LocalPrivateInput
import dev.nerzouille.koan.ui.privacy.noAutofill
import dev.nerzouille.koan.ui.theme.BarTokens
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.SearchFieldTokens
import kotlinx.coroutines.flow.first

/** Find in page on the dock: the query, how many matches, previous / next, close. Back closes it too. */
@Composable
internal fun FindBar(find: FindUi, modifier: Modifier = Modifier) {
    val palette = KoanTheme.colors
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Row(
            Modifier
                .weight(1f)
                .height(BarTokens.FieldHeight)
                .clip(CircleShape)
                .background(palette.BarField)
                // The regular typing field: the neutral ring the address field has while typing,
                // never the brand gradient (koan-identity §1.3).
                .border(SearchFieldTokens.Ring, palette.FocusRing, CircleShape)
                .padding(start = BarTokens.FieldPadding - SearchFieldTokens.GlyphGap / 2, end = BarTokens.FieldPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(KoanIcons.Search, null, tint = palette.FieldHint, modifier = Modifier.size(SearchFieldTokens.Glyph))
            Spacer(Modifier.width(SearchFieldTokens.GlyphGap))
            FindInput(find, palette.FieldHint, Modifier.weight(1f))
            FindCount(find.count, palette.TextSecondary)
        }
        BarIcon(KoanIcons.ArrowUp, onClick = { find.onNext(false) })
        BarIcon(KoanIcons.ChevronDown, onClick = { find.onNext(true) })
        BarIcon(KoanIcons.Close, onClick = find.onClose)
    }
}

/** The query itself, with the keyboard from the start. Back closes find, with its keyboard. */
@Composable
internal fun FindInput(find: FindUi, hint: Color, modifier: Modifier = Modifier) {
    var value by remember { mutableStateOf(TextFieldValue(find.query, TextRange(find.query.length))) }
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }
    var focused by remember { mutableStateOf(false) }
    // A tap on the page moves focus away first, so hiding the keyboard that way (then ↑ / ↓)
    // keeps find open; Back closes it.
    CloseWithKeyboard(focused = { focused }, onClose = find.onClose, away = rememberTurning(again = find.query.isNotEmpty()))
    BackHandler(onBack = find.onClose)
    val text = KoanTheme.colors.TextPrimary
    Box(modifier, contentAlignment = Alignment.CenterStart) {
        if (value.text.isEmpty()) Text("Find in page", color = hint, fontSize = BarTokens.FieldTextSize, maxLines = 1)
        BasicTextField(
            value = value,
            onValueChange = {
                if (it.text != value.text) find.onQuery(it.text)
                value = it
            },
            singleLine = true,
            textStyle = TextStyle(color = text, fontSize = BarTokens.FieldTextSize),
            cursorBrush = SolidColor(text),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search, autoCorrectEnabled = false),
            keyboardActions = KeyboardActions(onSearch = { find.onNext(true) }),
            modifier = Modifier
                .noAutofill(LocalPrivateInput.current)
                .fillMaxWidth()
                .focusRequester(focusRequester)
                .onFocusChanged { focused = it.isFocused }
                .backBeforeKeyboard(find.onClose),
        )
    }
}

@Composable
internal fun FindCount(count: String, color: Color) {
    if (count.isEmpty()) return
    Spacer(Modifier.width(SearchFieldTokens.GlyphGap))
    Text(count, color = color, fontSize = BarTokens.TabsCountSize * 1.15f, maxLines = 1)
}

/**
 * Whether the phone is turning: the system takes the keyboard away for it, which is not a Back.
 * Either the display has turned and this field not yet, or this one is new, for a find that was
 * already going ([again]): the other orientation's has just left.
 */
@Composable
private fun rememberTurning(again: Boolean): () -> Boolean {
    val view = LocalView.current
    return remember {
        val rotation = view.display?.rotation
        val since = SystemClock.uptimeMillis();
        { view.display?.rotation != rotation || (again && SystemClock.uptimeMillis() - since < TURN_MS) }
    }
}

private const val TURN_MS = 1_000L
