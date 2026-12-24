package dev.nerzouille.koan.ui.landscape

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** A page closed with Back leaves from where it was: beside the sidebar, never over it. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w891dp-h411dp-land-xxhdpi")
class PagePlaceTest {
    @get:Rule
    val compose = createComposeRule()

    private var landscape by mutableStateOf(true)

    @Test
    fun `the closing page is exactly over the page, with a sidebar and without`() {
        compose.setContent {
            val scope = rememberCoroutineScope()
            val state = remember { SidebarState(scope, startExpanded = true) }
            PagePlace(state.takeIf { landscape }, closing = { Box(Modifier.fillMaxSize().testTag("closing")) }) {
                Box(Modifier.fillMaxSize().testTag("page"))
            }
        }
        val page = compose.onNodeWithTag("page").getUnclippedBoundsInRoot()
        assertTrue("beside the sidebar: $page", page.left > 200.dp)
        assertEquals(page, compose.onNodeWithTag("closing").getUnclippedBoundsInRoot())
        compose.runOnIdle { landscape = false }
        assertEquals(0.dp, compose.onNodeWithTag("closing").getUnclippedBoundsInRoot().left)
    }
}
