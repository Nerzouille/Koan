package dev.nerzouille.koan.ui.overview

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import dev.nerzouille.koan.ui.kit.KoanToastHost
import dev.nerzouille.koan.ui.kit.Toast
import dev.nerzouille.koan.ui.kit.ToastState
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.OverviewTokens
import dev.nerzouille.koan.ui.theme.ToastTokens
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Private's last tab closed in landscape: "Tab closed" and "New private tab" come together. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w825dp-h377dp-land-xhdpi")
class PrivateEmptyToastTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun `the toast leaves New private tab in view`() {
        compose.setContent {
            KoanTheme(true) {
                val toasts = remember { ToastState().apply { show(Toast("Tab closed", "Undo") {}) } }
                Box(Modifier.fillMaxSize()) {
                    Box(Modifier.fillMaxSize().padding(top = OverviewTokens.HeaderHeight)) { PrivateEmptyBeside {} }
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) { KoanToastHost(toasts, bottom = 0.dp) }
                }
            }
        }
        compose.mainClock.advanceTimeBy(1_000)
        val button = compose.onNodeWithText("New private tab").getUnclippedBoundsInRoot()
        val text = compose.onNodeWithText("Tab closed").getUnclippedBoundsInRoot()
        val toastTop = (text.top + text.bottom) / 2 - ToastTokens.Height / 2
        assertTrue("$button under $toastTop", button.bottom <= toastTop)
    }
}
