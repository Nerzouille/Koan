package dev.nerzouille.koan.ui.bar

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performTextReplacement
import dev.nerzouille.koan.ui.search.SearchField
import dev.nerzouille.koan.ui.theme.KoanTheme
import android.view.View
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.SoftwareKeyboardController
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsCompat.Type.ime
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Portrait and landscape each have their own search field over one [SearchField]: turning the phone swaps them. */
@RunWith(RobolectricTestRunner::class)
class AddressInputTurnTest {
    @get:Rule
    val compose = createComposeRule()

    private val field = SearchField()
    private var landscape by mutableStateOf(false)
    private var open by mutableStateOf(true)
    private var cancels = 0
    private var asked = 0
    private lateinit var root: View

    private val keyboard = object : SoftwareKeyboardController {
        override fun show() { asked++ }
        override fun hide() = Unit
    }

    private fun show() = compose.setContent {
        root = LocalView.current
        CompositionLocalProvider(LocalSoftwareKeyboardController provides keyboard) {
            KoanTheme(true) {
                Column {
                    if (open && landscape) Input()
                    if (open && !landscape) Input()
                }
            }
        }
    }

    @androidx.compose.runtime.Composable
    private fun Input() = AddressInput(
        initial = "https://example.com/", field = field, complete = { null }, completedTitle = { null },
        onSubmit = {}, onCancel = { cancels++ },
    )

    @Test
    fun `turning keeps what was typed, the focus and the search open`() {
        show()
        compose.onNode(hasSetTextAction()).performTextReplacement("exa")
        for (turned in listOf(true, false)) {
            compose.runOnIdle { landscape = turned }
            compose.waitForIdle()
            assertEquals("exa", field.typed)
            compose.onNode(hasSetTextAction()).assertIsFocused()
            assertEquals("turned to landscape: $turned", 0, cancels)
        }
    }

    @Test
    fun `closed and opened again, it starts on the page's address`() {
        show()
        compose.onNode(hasSetTextAction()).performTextReplacement("exa")
        compose.runOnIdle { open = false }
        compose.waitForIdle()
        assertEquals(false, field.current)
        compose.runOnIdle { open = true }
        compose.waitForIdle()
        assertEquals("https://example.com/", field.typed)
    }

    private fun keyboard(up: Boolean) = compose.runOnUiThread {
        val insets = WindowInsetsCompat.Builder().setInsets(ime(), Insets.of(0, 0, 0, if (up) 600 else 0)).setVisible(ime(), up).build()
        ViewCompat.dispatchApplyWindowInsets(root, insets)
    }

    /** The system takes the keyboard away as the phone turns, sometimes once the new field is there. */
    @Test
    fun `the keyboard leaving as the phone turns doesn't close the search, and is asked back`() {
        show()
        keyboard(up = true)
        compose.waitForIdle()
        val before = asked
        compose.runOnIdle { landscape = true }
        compose.waitForIdle()
        keyboard(up = false)
        compose.waitForIdle()
        assertEquals(0, cancels)
        assertEquals(before + 1, asked)
    }

    @Test
    fun `Back, which takes the keyboard away, still closes it`() {
        show()
        keyboard(up = true)
        compose.waitForIdle()
        val before = asked
        keyboard(up = false)
        compose.waitForIdle()
        assertEquals(1, cancels)
        assertEquals(before, asked)
    }
}
