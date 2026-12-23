package dev.nerzouille.koan.ui.overlays

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.text.AnnotatedString
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.nerzouille.koan.data.TabEntity
import dev.nerzouille.koan.data.TabOrigin
import dev.nerzouille.koan.engine.AppTarget
import dev.nerzouille.koan.engine.Components
import dev.nerzouille.koan.engine.SiteDecision
import dev.nerzouille.koan.engine.UBlock
import dev.nerzouille.koan.search.EngineDraft
import dev.nerzouille.koan.search.SearchEngine
import dev.nerzouille.koan.search.displayHost
import dev.nerzouille.koan.search.origin
import dev.nerzouille.koan.ui.Overlays
import dev.nerzouille.koan.ui.bar.PageInfo
import dev.nerzouille.koan.ui.browser.observeSlice
import dev.nerzouille.koan.ui.downloads.host
import dev.nerzouille.koan.ui.kit.KoanClipboard
import dev.nerzouille.koan.ui.kit.Toast
import dev.nerzouille.koan.ui.kit.copiedToast
import dev.nerzouille.koan.ui.menu.BackMenu
import dev.nerzouille.koan.ui.menu.EssentialsAction
import dev.nerzouille.koan.ui.menu.MenuActions
import dev.nerzouille.koan.ui.menu.MenuPage
import dev.nerzouille.koan.ui.menu.MenuRoot
import dev.nerzouille.koan.ui.menu.MenuState
import dev.nerzouille.koan.ui.menu.SiteSettingsPage
import dev.nerzouille.koan.ui.menu.SiteSettingsUi
import dev.nerzouille.koan.ui.menu.TabMenu
import dev.nerzouille.koan.ui.menu.TranslateActions
import dev.nerzouille.koan.ui.menu.TranslatePage
import dev.nerzouille.koan.ui.menu.TranslateUi
import dev.nerzouille.koan.ui.menu.UBlockPage
import dev.nerzouille.koan.ui.menu.UBlockUi
import dev.nerzouille.koan.ui.settings.SettingsPage
import dev.nerzouille.koan.ui.sheet.Detent
import dev.nerzouille.koan.ui.sheet.KoanSheet
import dev.nerzouille.koan.ui.sheet.LocalOverlayArea
import dev.nerzouille.koan.ui.sheet.SheetNav
import dev.nerzouille.koan.ui.sheet.SheetPageScope
import dev.nerzouille.koan.ui.sheet.SheetState
import dev.nerzouille.koan.ui.sheet.SidePanel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import mozilla.components.browser.state.action.TranslationsAction
import mozilla.components.browser.state.action.WebExtensionAction
import mozilla.components.browser.state.selector.findTab
import mozilla.components.browser.state.state.SecurityInfo
import mozilla.components.browser.state.state.content.DownloadState
import mozilla.components.concept.engine.translate.TranslationOperation

/** The ⋯ menu (its root page, uBlock, Translate, Site settings) and the clear-site-data card. */
@Composable
internal fun MenuOverlays(
    components: Components,
    overlays: Overlays,
    scope: CoroutineScope,
    page: PageInfo,
    activeTabId: String?,
    activeTab: TabEntity?,
    private: Boolean,
    engines: List<SearchEngine>,
    downloads: List<DownloadState>,
    ublockUi: UBlockUi?,
    translateUi: TranslateUi?,
    translateActions: TranslateActions,
    phoneLanguage: String,
    clipboard: KoanClipboard,
    onEditAddress: () -> Unit,
    onNewTab: () -> Unit,
    onToast: (Toast) -> Unit,
    share: (url: String, subject: String) -> Unit,
    onOverview: (() -> Unit)? = null,
) {
    val session = components.sessionUseCases
    val menu = overlays.menu
    fun dispatchTranslate(action: mozilla.components.browser.state.action.BrowserAction) = components.store.dispatch(action)
    // The current page as the menu needs it: title (bookmarks, share), reader view.
    val title by components.store.observeSlice(activeTabId) { s -> activeTabId?.let { s.findTab(it) }?.content?.title.orEmpty() }
    val reader by components.store.observeSlice(activeTabId) { s ->
        activeTabId?.let { s.findTab(it) }?.readerState.let { (it?.readerable == true) to (it?.active == true) }
    }
    // A private tab's star is Private's own bookmarks (never the normal ones, never synced).
    val normalMarks by components.bookmarks.urls.collectAsStateWithLifecycle()
    val privateMarks by components.privateBookmarks.list.collectAsStateWithLifecycle()
    val bookmarks = if (private) privateMarks.mapTo(HashSet()) { it.url } else normalMarks
    // A search engine the page declares (OpenSearch): asked each time the menu opens on a page (the
    // page may have added it since); hidden when Koan already has an engine on that site.
    val declared by produceState<Pair<String, EngineDraft?>?>(null, page.url, menu.open) {
        val tab = activeTabId
        if (menu.open && tab != null && page.url.isNotEmpty()) value = page.url to components.pageEngines.find(tab)
    }
    val newEngine = declared?.takeIf { it.first == page.url }?.second
        ?.takeIf { d -> engines.none { it.home.equals(origin(d.url), ignoreCase = true) } }
    val ublockPopup by components.store.observeSlice(Unit) { s -> s.extensions[UBlock.ID]?.popupSession }
    // Gecko's verdict; unknown (a download, a page still loading) falls back to the scheme.
    val secure by components.store.observeSlice(activeTabId) { s ->
        val content = activeTabId?.let { s.findTab(it) }?.content
        when (content?.securityInfo) {
            is SecurityInfo.Secure -> true
            is SecurityInfo.Insecure -> false
            else -> content?.url?.startsWith("https://") == true
        }
    }
    // "Open in YouTube": looked up when the menu opens on a page (installed apps can change).
    val openInApp by produceState<AppTarget?>(null, menu.open, page.url) {
        value = if (menu.open && page.url.isNotEmpty()) withContext(Dispatchers.Default) { components.externalLinks.appFor(page.url) } else null
    }
    // Site settings' list: loaded when the page shows, again after each change.
    var decisionsVersion by remember { mutableStateOf(0) }
    val showingSite = overlays.menuNav.depth > 0
    val siteDecisions by produceState<List<SiteDecision>?>(null, page.url, decisionsVersion, showingSite) {
        value = if (showingSite && page.url.isNotEmpty()) components.sitePermissions.decisions(page.url) else null
    }
    fun close() = menu.animateTo(Detent.Closed)
    // A full page opens over the panel, which stays put under it (CoversMenu): in landscape the
    // panel leaving and the sidebar unfolding would cross its way up.
    val beside = LocalOverlayArea.current != null
    fun closeForPage() { if (!beside) close() }

    // ⋯ › Translate page, from the menu's row or from the translated page's icon in the pill.
    fun openTranslatePage() {
        activeTabId?.let { id ->
            dispatchTranslate(TranslationsAction.OperationRequestedAction(id, TranslationOperation.FETCH_PAGE_SETTINGS))
            dispatchTranslate(TranslationsAction.OperationRequestedAction(id, TranslationOperation.FETCH_SUPPORTED_LANGUAGES))
            dispatchTranslate(TranslationsAction.OperationRequestedAction(id, TranslationOperation.FETCH_LANGUAGE_MODELS))
            translateUi?.pageLanguage?.let { from -> translateActions.pairChanged(from, phoneLanguage) }
        }
        overlays.menuNav.push(MenuPage.Translate)
    }
    val cues = components.translateCue
    val seenPageRequests = remember { androidx.compose.runtime.mutableIntStateOf(cues.pageRequests) }
    LaunchedEffect(cues.pageRequests) {
        if (cues.pageRequests == seenPageRequests.intValue) return@LaunchedEffect
        seenPageRequests.intValue = cues.pageRequests
        if (!menu.open) overlays.menuNav.reset()
        if (overlays.menuNav.pages.lastOrNull() != MenuPage.Translate) openTranslatePage()
        menu.animateTo(Detent.Compact)
    }
    // ---- the ⋯ menu ----
    // Private tabs: is tracking protection on for this site (no exception)?
    var protections by remember(activeTabId, page.url) { mutableStateOf<Boolean?>(null) }
    LaunchedEffect(activeTabId, page.url, private) {
        val id = activeTabId
        if (!private || id == null || page.url.isEmpty()) return@LaunchedEffect
        components.trackingProtection.containsException(id) { excepted -> protections = !excepted }
    }
    val state = MenuState(
        private = private,
        protections = protections,
        bookmarked = page.url in bookmarks,
        readerAvailable = reader.first,
        readerActive = reader.second,
        essentials = when {
            activeTab == null || page.url.isEmpty() -> EssentialsAction.None
            !activeTab.essential -> EssentialsAction.Add
            activeTab.origin == TabOrigin.LOCAL -> EssentialsAction.Remove
            else -> EssentialsAction.FromZen
        },
        activeDownloads = downloads.count { it.status in ACTIVE },
        secure = secure,
        ublock = ublockUi,
        searchEngine = newEngine,
        openInApp = openInApp,
        translate = translateUi?.takeIf { page.url.isNotEmpty() && (it.pageLanguage != null || it.translated) }?.let {
            when {
                it.translated -> "Translated · Show original"
                it.working -> "Translating…"
                else -> "Translate page"
            }
        },
    )
    MenuPlace(menu, overlays.menuNav) { p, pageScope ->
        when (p) {
            MenuPage.Root -> MenuRoot(
                page = page,
                state = state,
                scope = pageScope,
                actions = MenuActions(
                    // Back, forward and reload close the menu first: what they do shows on the page.
                    back = {
                        close()
                        session.goBack(activeTabId)
                    },
                    forward = {
                        close()
                        session.goForward(activeTabId)
                    },
                    reload = {
                        close()
                        activeTabId?.let(components::reloadTab)
                    },
                    stop = { session.stopLoading(activeTabId) },
                    editAddress = { close(); onEditAddress() },
                    copyLink = { clipboard.setText(AnnotatedString(page.url)); copiedToast("Link")?.let(onToast); close() },
                    protections = { on ->
                        val id = activeTabId
                        if (id != null) {
                            // Kept for the private session (until the last private tab closes).
                            if (on) components.trackingProtection.removeException(id)
                            else components.trackingProtection.addException(id, persistInPrivateMode = true)
                            protections = on
                            components.reloadTab(id)
                        }
                    },
                    newTab = { close(); onNewTab() },
                    overview = onOverview?.let { open -> { close(); open() } },
                    bookmark = { if (private) components.privateBookmarks.toggle(page.url, title) else components.bookmarks.toggle(page.url, title) },
                    share = { close(); share(page.url, title) },
                    find = {
                        close()
                        overlays.findQuery = ""
                        overlays.finding = true
                    },
                    desktopSite = { on -> activeTabId?.let { session.requestDesktopSite(on, it) } },
                    reader = { activeTabId?.let(components.pageTools::toggleReader); close() },
                    essentials = {
                        val tab = activeTab
                        if (tab != null) {
                            if (state.essentials == EssentialsAction.Remove) {
                                components.spaces.essentials.remove(tab)
                            } else {
                                components.spaces.essentials.add(tab, page.url, title)
                            }
                        }
                        close()
                    },
                    settings = {
                        closeForPage()
                        overlays.settingsOpen = true
                    },
                    downloads = {
                        closeForPage()
                        overlays.downloadsOpen = true
                    },
                    history = {
                        closeForPage()
                        overlays.openHistory(fromPage = activeTabId != null)
                    },
                    siteSettings = { overlays.menuNav.push(MenuPage.SiteSettings) },
                    ublockToggle = components.ublock::setEnabled,
                    ublockOpen = {
                        overlays.menuNav.push(MenuPage.UBlock)
                        // Its button opens its panel; the panel arrives in the store as a session.
                        val s = components.store.state
                        val tabAction = activeTabId?.let { s.findTab(it) }?.extensionState?.get(UBlock.ID)?.browserAction
                        (tabAction ?: s.extensions[UBlock.ID]?.browserAction)?.onClick?.invoke()
                    },
                    ublockInstall = components.ublock::install,
                    openInApp = {
                        close()
                        openInApp?.let { app ->
                            if (!components.externalLinks.openIn(app, page.url)) onToast(Toast("Couldn't open ${app.label}"))
                        }
                    },
                    translate = ::openTranslatePage,
                    addSearchEngine = {
                        val draft = newEngine
                        if (draft != null) closeForPage() else close()
                        if (draft != null) {
                            overlays.settingsOpen = true
                            overlays.settingsNav.push(SettingsPage.SearchEngines)
                            overlays.settingsNav.push(SettingsPage.EditEngine(null, draft))
                        }
                    },
                ),
            )
            MenuPage.UBlock -> UBlockPage(ublockPopup, pageScope) {
                // The panel closed with its page: so does its session.
                components.store.state.extensions[UBlock.ID]?.popupSession?.close()
                components.store.dispatch(WebExtensionAction.UpdatePopupSessionAction(UBlock.ID, popupSession = null))
            }
            MenuPage.Translate -> TranslatePage(
                translateUi ?: TranslateUi(null, emptyList(), emptyList(), false, false, null, null, false, false, unsupported = false),
                target = phoneLanguage,
                actions = translateActions,
                scope = pageScope,
            )
            MenuPage.SiteSettings -> SiteSettingsPage(
                SiteSettingsUi(
                    url = page.url,
                    secure = secure,
                    decisions = siteDecisions,
                    onSet = { d, allow ->
                        scope.launch {
                            components.sitePermissions.set(page.url, d, allow)
                            decisionsVersion++
                        }
                    },
                    readerAvailable = reader.first,
                    readerActive = reader.second,
                    onReader = { activeTabId?.let(components.pageTools::toggleReader) },
                    onClearData = {
                        val host = displayHost(page.url)
                        val url = page.url
                        overlays.ask(
                            "Clear data for $host?",
                            "Its cookies, stored data and permissions go: you'll be signed out of it, and it asks again next time.",
                            "Clear site data",
                        ) {
                            scope.launch {
                                val done = components.sitePermissions.clearSiteData(url)
                                decisionsVersion++
                                activeTabId?.let(components::reloadTab)
                                // Success needs no toast: the card asked first and the list empties. Only a failure says so.
                                if (!done) onToast(Toast("Couldn't clear all of $host's data"))
                            }
                        }
                    },
                ),
                pageScope,
            )
        }
    }
}

/** The ⋯ menu a full page opened over: gone, unseen, once the page ([shown] 0…1) covers it. */
@Composable
internal fun CoversMenu(menu: SheetState, shown: () -> Float) {
    LaunchedEffect(menu) {
        snapshotFlow { shown() >= PAGE_COVERS }.first { it }
        menu.snapClosed()
    }
}

/** The end of the spring is under a pixel. */
private const val PAGE_COVERS = 0.999f

/** Downloads still going (for the menu's "2 active"). */
private val ACTIVE = setOf(DownloadState.Status.INITIATED, DownloadState.Status.DOWNLOADING, DownloadState.Status.PAUSED)

/** The tab counter's long-press menu, and back's long-press list (the pages before this one). */
@Composable
internal fun DockMenus(
    components: Components,
    overlays: Overlays,
    activeTabId: String?,
    currentSpaceUuid: String?,
    onNewPage: () -> Unit,
    onCloseTab: () -> Unit,
    onRestoreClosed: (String) -> Unit,
) {
    // ---- the tab counter's long-press menu ----
    val lastClosed by remember(currentSpaceUuid) {
        currentSpaceUuid?.let { components.database.dao().observeLastClosed(it) } ?: flowOf(null)
    }.collectAsStateWithLifecycle(null)
    TabMenu(
        open = overlays.tabMenuOpen,
        onDismiss = { overlays.tabMenuOpen = false },
        onNewPage = { overlays.tabMenuOpen = false; onNewPage() },
        onCloseTab = { overlays.tabMenuOpen = false; onCloseTab() },
        onReopenClosed = lastClosed?.let { closed -> { overlays.tabMenuOpen = false; onRestoreClosed(closed.koanTabId) } },
    )

    // ---- back's long-press list: the pages before this one ----
    val backHistory by components.store.observeSlice(activeTabId) { s -> activeTabId?.let { s.findTab(it) }?.content?.history }
    BackMenu(
        open = overlays.backMenuOpen,
        history = backHistory,
        onDismiss = { overlays.backMenuOpen = false },
        onGoTo = { index ->
            overlays.backMenuOpen = false
            activeTabId?.let { components.sessionUseCases.goToHistoryIndex(index, it) }
        },
    )
}

/** The menu's place: a sheet from the bottom edge, or in landscape a panel beside the sidebar ⋯ is in. */
@Composable
private fun MenuPlace(state: SheetState, nav: SheetNav<MenuPage>, page: @Composable ColumnScope.(MenuPage, SheetPageScope) -> Unit) {
    val area = LocalOverlayArea.current
    if (area == null) KoanSheet(state, nav, page = page) else SidePanel(state, nav, area, page)
}
