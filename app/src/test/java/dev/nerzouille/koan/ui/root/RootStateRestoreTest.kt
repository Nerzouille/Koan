package dev.nerzouille.koan.ui.root

import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Process death and restore (night 2026-12-19, item 25), state by state: what the root saves comes
 * back, and what only makes sense in a live process (editing, the hero pick, the start page) starts
 * over. The phone part (a real kill on the POCO) is in /phone-check.
 */
@RunWith(RobolectricTestRunner::class)
class RootStateRestoreTest {
    @get:Rule
    val compose = createComposeRule()

    private fun restore(change: RootState.() -> Unit): RootState {
        val tester = StateRestorationTester(compose)
        var root: RootState? = null
        tester.setContent { root = rememberRootState(privateOn = false) }
        compose.runOnIdle { root!!.change() }
        root = null
        tester.emulateSavedInstanceStateRestore()
        compose.waitForIdle()
        return root!!
    }

    @Test fun `the overview on a space comes back open on that space`() {
        val root = restore {
            overviewOpen = true
            currentSpace = 2
            currentSpaceUuid = "space-c"
        }
        assertTrue(root.overviewOpen)
        assertEquals(2, root.currentSpace)
        assertEquals("space-c", root.currentSpaceUuid)
    }

    @Test fun `the page view keeps each space's current tab`() {
        val root = restore {
            currentTabs["space-a"] = "tab-1"
            currentTabs["space-b"] = "tab-7"
            currentSpaceUuid = "space-b"
            currentSpace = 1
        }
        assertFalse(root.overviewOpen)
        assertEquals(mapOf("space-a" to "tab-1", "space-b" to "tab-7"), root.currentTabs.toMap())
    }

    @Test fun `search being typed and a picked card start over`() {
        val root = restore {
            editing = true
            heroPick = "tab-3"
        }
        assertFalse(root.editing)
        assertNull(root.heroPick)
    }

    @Test fun `a closed tab's space and sign-in in progress come back`() {
        val root = restore {
            closedFrom = "space-a"
            signingIn = true
            firstRunHandled = true
        }
        assertEquals("space-a", root.closedFrom)
        assertTrue(root.signingIn)
        assertTrue(root.firstRunHandled)
    }
}
