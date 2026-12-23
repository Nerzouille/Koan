package dev.nerzouille.koan.screenshots

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import dev.nerzouille.koan.data.SpaceEntity
import dev.nerzouille.koan.data.SpaceWithTabs
import dev.nerzouille.koan.ui.bar.SpaceScrub
import dev.nerzouille.koan.ui.landscape.LandscapeSidebar
import dev.nerzouille.koan.ui.landscape.SidebarShadow
import dev.nerzouille.koan.ui.landscape.SidebarState
import dev.nerzouille.koan.ui.landscape.SpaceTint
import dev.nerzouille.koan.ui.landscape.overviewPlace
import dev.nerzouille.koan.ui.overview.OverviewScreen
import dev.nerzouille.koan.ui.overview.PrivateOverview
import dev.nerzouille.koan.ui.overview.SpaceModel
import dev.nerzouille.koan.ui.overview.SpacePager
import dev.nerzouille.koan.ui.overview.SyncUi
import dev.nerzouille.koan.ui.privacy.PrivateFlip
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The overview beside the landscape sidebar, state by state, as tall as the POCO's landscape screen
 * without its gesture bar: nothing under the sidebar, nothing squashed.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w891dp-h411dp-land-xhdpi")
class LandscapeOverviewGoldenTest {
    @get:Rule
    val compose = createComposeRule()

    /** Private's stars are drawn from a seed made once per install: always the same one here. */
    @Before
    fun sameSky() = RuntimeEnvironment.getApplication().getSharedPreferences("private_sky", Context.MODE_PRIVATE)
        .edit(commit = true) { putLong("seed", 1L) }

    private fun golden(name: String, looks: List<Look> = LightDark, prepare: (() -> Unit)? = null, content: @Composable () -> Unit) =
        compose.golden("landscape-overview-$name", looks, width = PHONE_HEIGHT, height = SHORT_HEIGHT, prepare = prepare, content = content)

    @Test
    fun signedOut() = golden("signed-out") { Overview(State.SignedOut) }

    @Test
    fun signedOutExpanded() = golden("signed-out-expanded", listOf(Look.Dark)) { Overview(State.SignedOut, expanded = true) }

    @Test
    fun signedOutWithTabs() = golden("signed-out-tabs", listOf(Look.Dark)) { Overview(State.SignedOutTabs) }

    @Test
    fun tabs() = golden("tabs") { Overview(State.Tabs) }

    @Test
    fun tabsExpanded() = golden("tabs-expanded", listOf(Look.Dark)) { Overview(State.Tabs, expanded = true) }

    /** The title tapped: the spaces' row in its place. */
    @Test
    fun spaces() = golden("spaces", prepare = ::tapTitle) { Overview(State.Tabs) }

    private fun tapTitle() {
        compose.onNodeWithText("Work").performTouchInput { click() }
    }

    @Test
    fun empty() = golden("empty") { Overview(State.Empty) }

    @Test
    fun emptyExpanded() = golden("empty-expanded", listOf(Look.Dark)) { Overview(State.Empty, expanded = true) }

    @Test
    fun private() = golden("private", listOf(Look.PrivateLight, Look.PrivateDark)) { Overview(State.Private) }

    @Test
    fun privateExpanded() = golden("private-expanded", listOf(Look.PrivateDark)) { Overview(State.Private, expanded = true) }

    private enum class State { SignedOut, SignedOutTabs, Tabs, Empty, Private }

    @Composable
    private fun models(state: State): List<SpaceModel> {
        val all = Fakes.spaces()
        val signedOut = state == State.SignedOut || state == State.SignedOutTabs
        val bare = state != State.Tabs && state != State.SignedOutTabs
        val first = all[0].let { if (bare) it.copy(stack = emptyList()) else it }
        return if (signedOut) listOf(first.copy(name = "Phone", zen = false)) else listOf(first) + all.drop(1)
    }

    @Composable
    private fun Overview(state: State, expanded: Boolean = false) {
        val scope = rememberCoroutineScope()
        val sidebar = remember { SidebarState(scope, startExpanded = expanded) }
        val pager = remember { SpacePager(0, scope) }
        val flip = remember { PrivateFlip(scope, initial = state == State.Private) }
        val models = models(state)
        val spaces = models.mapIndexed { i, m ->
            SpaceWithTabs(SpaceEntity(m.uuid, m.name, m.icon, emptyList(), order = i), emptyList(), emptyList(), emptyList())
        }
        pager.count = models.size
        Box(Modifier.fillMaxSize()) {
            OverviewScreen(
                spaces = spaces, models = models, pager = pager, dock = 0.dp,
                onOpenTab = { _, _ -> }, onNewTab = {}, onCloseTab = { _, _ -> }, onReorder = {}, onDismiss = {},
                sync = SyncUi(connect = models.none { it.zen }), open = true, settled = true, currentTabs = emptyMap(),
                onBadge = {}, onConnect = {}, focusRequest = remember { mutableStateOf(null) },
                private = PrivateOverview(flip) {}, normalModels = models,
                privateModels = if (state == State.Private) models.take(1) else emptyList(),
                beside = sidebar.overviewPlace(),
            )
            LandscapeSidebar(
                state = sidebar, space = models.first(), spaces = models, pager = pager, scrub = remember { SpaceScrub(scope) },
                activeId = null, host = "",
                onOpen = {}, onNewTab = {}, onSearch = {}, onMore = {}, onTabs = {}, onCloseCurrent = {}, tint = SpaceTint.Off,
            )
            SidebarShadow(sidebar)
        }
    }
}

/** 393dp less the 16dp gesture bar. */
internal const val SHORT_HEIGHT = 377
