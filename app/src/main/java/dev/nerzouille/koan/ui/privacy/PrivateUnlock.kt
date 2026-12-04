package dev.nerzouille.koan.ui.privacy

import android.view.View
import android.view.autofill.AutofillManager
import android.view.inputmethod.EditorInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentDataType
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.contentDataType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.InterceptPlatformTextInput
import androidx.compose.ui.platform.PlatformTextInputMethodRequest
import androidx.fragment.app.FragmentActivity
import dev.nerzouille.koan.ui.kit.deviceAuth

/**
 * Asks for the fingerprint or the device PIN before the private tabs show. True once unlocked;
 * false if cancelled or failed. A phone with no screen lock at all can't be asked: true.
 */
suspend fun unlockPrivate(activity: FragmentActivity): Boolean = deviceAuth(activity, "Unlock private tabs")

/** Private shows: Koan's own fields keep what is typed to themselves ([NoPersonalizedLearning], [noAutofill]). */
val LocalPrivateInput = compositionLocalOf { false }

/**
 * While [on] (Private), what is typed in Koan's own fields stays in Koan:
 * - keyboards don't learn from it: every input connection asks for IME_FLAG_NO_PERSONALIZED_LEARNING;
 * - Android's autofill never sees them: the fields say so ([noAutofill], through [LocalPrivateInput]),
 *   the root view is left out of autofill structures, and a session already going is cancelled.
 * Fields inside pages get both from GeckoView and SystemAutofillView in private tabs. Always composed
 * (switching it never rebuilds [content]).
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun NoPersonalizedLearning(on: Boolean, content: @Composable () -> Unit) {
    val private by rememberUpdatedState(on)
    val view = LocalView.current
    DisposableEffect(view, on) {
        view.importantForAutofill = if (on) View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS else View.IMPORTANT_FOR_AUTOFILL_YES
        if (on) view.context.getSystemService(AutofillManager::class.java)?.cancel()
        onDispose { }
    }
    CompositionLocalProvider(LocalPrivateInput provides on) {
        PrivateKeyboard({ private }, content)
    }
}

/**
 * A Koan text field's semantics, first in its modifier (the first one set wins): while [private],
 * Compose never reports the field to Android's autofill or its augmented suggestions.
 */
fun Modifier.noAutofill(private: Boolean): Modifier =
    if (private) Modifier.semantics { contentDataType = ContentDataType.None }.then(this) else this

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun PrivateKeyboard(private: () -> Boolean, content: @Composable () -> Unit) {
    InterceptPlatformTextInput(
        interceptor = { request, next ->
            val modified = PlatformTextInputMethodRequest { outAttributes ->
                request.createInputConnection(outAttributes).also {
                    if (private()) outAttributes.imeOptions = outAttributes.imeOptions or EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING
                }
            }
            next.startInputMethod(modified)
        },
        content = content,
    )
}
