package dev.nerzouille.koan

import dev.nerzouille.koan.engine.PictureInPicture
import androidx.lifecycle.lifecycleScope
import android.app.SearchManager
import android.content.pm.PackageManager
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.NotificationManagerCompat
import dev.nerzouille.koan.engine.GeckoPrefs
import dev.nerzouille.koan.engine.Components
import dev.nerzouille.koan.engine.auth.WebAuthnController
import dev.nerzouille.koan.engine.downloads.KoanDownloadService
import mozilla.components.feature.downloads.DownloadsFeature
import mozilla.components.feature.downloads.manager.FetchDownloadManager
import mozilla.components.support.base.android.NotificationsDelegate
import android.content.Intent
import android.graphics.Color
import dev.nerzouille.koan.engine.DownloadAsk
import dev.nerzouille.koan.engine.Incoming
import dev.nerzouille.koan.sync.PairingFlow
import android.os.Bundle
import android.os.SystemClock
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.fragment.app.FragmentActivity
import dev.nerzouille.koan.data.ThemeMode
import dev.nerzouille.koan.widget.WidgetRoute
import dev.nerzouille.koan.favicon.IconStore
import dev.nerzouille.koan.thumbs.BakedBlur
import dev.nerzouille.koan.thumbs.ThumbnailStore
import dev.nerzouille.koan.ui.KoanRoot
import dev.nerzouille.koan.ui.RefreshBooster
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.tour.dueSheet
import dev.nerzouille.koan.ui.tour.featureVersion
import mozilla.components.concept.engine.mediaquery.PreferredColorScheme
import mozilla.components.feature.tabs.WindowFeature
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import mozilla.components.browser.state.selector.findTab

class MainActivity : FragmentActivity() {
    private val refresh = RefreshBooster(this)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        // Koan draws its own surfaces under the system bars: no system scrim over them.
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
            window.isStatusBarContrastEnforced = false
        }

        // Turning the phone: the two layouts share nothing, so the old one spun over the new one was a
        // double image. It fades out over the new one instead.
        window.attributes = window.attributes.apply {
            rotationAnimation = android.view.WindowManager.LayoutParams.ROTATION_ANIMATION_CROSSFADE
        }

        DeviceProfile.initialize(this)
        dev.nerzouille.koan.ui.overview.StackLab.load(this)
        dev.nerzouille.koan.ui.browser.PullLab.load(this)
        dev.nerzouille.koan.ui.kit.DesignLab.load(this)
        dev.nerzouille.koan.ui.browser.StatusLab.load(this)
        debugLooks(intent)
        val app = application as KoanApp
        val components = app.components
        app.componentsReady = true
        WebAuthnController(this, components.engine) {
            components.sessionUseCases.exitFullscreen(components.store.state.selectedTabId)
        }
        IconStore.initialize(this)
        // A private tab's site is never fetched for its icon nor written to the icon index.
        IconStore.isPrivatePage = { url -> components.store.state.tabs.any { it.content.private && it.content.url == url } }
        ThumbnailStore.initialize(this)
        BakedBlur.initialize(this)
        components.spaces.ensureLocalSpace()
        // Engine tabs come back from disk (no-op if this process already has them), then the last tab.
        components.tabs.start(components.sessionStorage)
        // Privacy settings in the engine, and the private tabs back from their sealed file.
        components.startPrivacy()
        watchSecureWindow(components)
        components.autoSave
            .periodicallyInForeground(lifecycle = lifecycle)
            .whenGoingToBackground(lifecycle)
        // Pages opening tabs (target=_blank, window.open); TabManager files them next to their opener.
        lifecycle.addObserver(WindowFeature(components.store, components.tabsUseCases))
        components.sync.start()
        components.pageTools.start()
        components.pageEngines.start()
        components.pageHeights.start()
        components.pageImages.start()
        components.pageVideo.start()
        components.startExtensions()
        components.startMedia()
        components.errorPages.start()
        components.watchDownloadLocation()
        // Once per process (a cold start): the card from earlier checks, then today's check if due.
        components.updates.start()
        pip = PictureInPicture(this, components.store, components.settings, lifecycleScope, components.pageVideo.videos).also { p ->
            components.pip.value = p
            p.audioOnly = {
                runOnUiThread {
                    // The video leaves fullscreen, then the PiP window closes (a PiP window can't be
                    // sent to the back): the engine, the tab and the media notification stay, the
                    // sound keeps playing, and Koan opens as usual from the notification or its icon.
                    components.store.state.selectedTabId?.let { id ->
                        components.pageVideo.release(id)
                        components.sessionUseCases.exitFullscreen(id)
                    }
                    finish()
                }
            }
        }
        startDownloads(components)
        // A fresh start from a link (default browser, share); a recreated activity already had it.
        if (savedInstanceState == null) handleIntent(intent)

        setContent {
            // Nothing is drawn until the setting is read (a few ms), so the wrong theme never flashes.
            // Likewise the status bar choice: the page never jumps up a few ms after the first frame.
            val mode by components.settings.themeMode.collectAsState(initial = null)
            val statusMode by components.settings.statusBarMode.collectAsState(initial = null)
            val resolved = mode ?: return@setContent
            val status = statusMode ?: return@setContent
            val dark = when (resolved) {
                ThemeMode.System -> isSystemInDarkTheme()
                ThemeMode.Light -> false
                ThemeMode.Dark -> true
            }
            LaunchedEffect(dark) {
                components.pageTools.setReaderDark(dark)
                // Find in page in the theme's colours (the engine is running by now).
                components.runtime
                GeckoPrefs.applyFind(dark)
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !dark
                    isAppearanceLightNavigationBars = !dark
                }
            }
            LaunchedEffect(resolved) {
                // Pages follow Koan's theme too (prefers-color-scheme).
                components.engine.settings.preferredColorScheme = when (resolved) {
                    ThemeMode.System -> PreferredColorScheme.System
                    ThemeMode.Light -> PreferredColorScheme.Light
                    ThemeMode.Dark -> PreferredColorScheme.Dark
                }
            }
            KoanTheme(dark) {
                KoanRoot(components, status)
            }
        }
    }

    private var downloads: DownloadsFeature? = null

    private companion object {
        /** Per process, not per activity (a recreated activity must not restore twice). */
        val savedDownloadsRestored = java.util.concurrent.atomic.AtomicBoolean(false)

        /** When Koan last went to the background; null in a new process (then read from disk). */
        @Volatile var hiddenAt: Long? = null

        /** A download this soon after a tap counts as tapped (a link that redirects to the file too). */
        const val TAPPED_DOWNLOAD_MS = 3_000L
    }

    // Downloads need the notification permission for their progress notification (Android 13+).
    private val askPermissions = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { results ->
        val names = results.keys.toTypedArray()
        val grants = IntArray(names.size) { if (results.getValue(names[it])) PackageManager.PERMISSION_GRANTED else PackageManager.PERMISSION_DENIED }
        downloads?.onPermissionsResult(names, grants)
    }

    /**
     * Pages start downloads; the service runs them. A download right after a tap (or a key) starts
     * at once (design 7g); one the page starts on its own (later, from a script, in a background
     * tab) waits on a card ([Components.downloadAsk]). The end shows in a toast (KoanRoot, via
     * [Components.downloadDone]).
     */
    private fun startDownloads(components: Components) {
        // The download list lives on disk (DownloadStorage): back into the store once per process.
        if (savedDownloadsRestored.compareAndSet(false, true)) components.downloadsUseCases.restoreDownloads()
        val feature = DownloadsFeature(
            applicationContext,
            store = components.store,
            useCases = components.downloadsUseCases,
            onNeedToRequestPermissions = { askPermissions.launch(it) },
            onDownloadStopped = { download, _, status -> components.downloadDone.tryEmit(download to status) },
            downloadFileUtils = components.downloadFiles,
            downloadManager = FetchDownloadManager(
                applicationContext, components.store, KoanDownloadService::class,
                notificationsDelegate = NotificationsDelegate(NotificationManagerCompat.from(applicationContext)),
            ),
            customFirstPartyDownloadDialog = { current, _, positive, negative, _ ->
                val download = current.value
                if (SystemClock.uptimeMillis() - components.lastInputAt <= TAPPED_DOWNLOAD_MS) {
                    positive.value(download)
                } else {
                    components.downloadAsk.value = DownloadAsk(download, start = { positive.value(download) }, cancel = { negative.value() })
                }
            },
            customThirdPartyDownloadDialog = { _, _, negative -> negative.value() },
        )
        downloads = feature
        lifecycle.addObserver(feature)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (debugLooks(intent)) return
        handleIntent(intent)
    }

    /**
     * Dev and debug builds only (never a release build): `--es debug_pull Arc` picks a pull-to-refresh
     * look, `--es debug_search Old|New` the search sheet, `--es debug_theme Light|Dark|System` the
     * theme (Settings › Appearance), from adb, for
     * recordings and screenshots. True when the intent was only that.
     */
    private fun debugLooks(intent: Intent?): Boolean {
        val lab = dev.nerzouille.koan.ui.overview.StackLab.available
        val pull = intent?.getStringExtra("debug_pull")?.takeIf { lab }
        val style = dev.nerzouille.koan.ui.browser.PullStyle.entries.firstOrNull { it.name == pull }
        style?.let(dev.nerzouille.koan.ui.browser.PullLab::select)
        val theme = intent?.getStringExtra("debug_theme")?.takeIf { lab }
        dev.nerzouille.koan.data.ThemeMode.entries.firstOrNull { it.name == theme }?.let { mode ->
            lifecycleScope.launch { (application as KoanApp).components.settings.setThemeMode(mode) }
        }
        // `--ei debug_whatsnew <page>`: this version's What's new, on that page (screenshots).
        val page = intent?.takeIf { lab && it.hasExtra("debug_whatsnew") }?.getIntExtra("debug_whatsnew", 0)
        page?.let {
            dev.nerzouille.koan.ui.tour.debugStartPage.intValue = it
            val version = dev.nerzouille.koan.ui.tour.featureVersion(BuildConfig.VERSION_NAME)
            (application as KoanApp).components.tour.value = dev.nerzouille.koan.ui.tour.TourSheet.WhatsNew(version)
        }
        // `--es debug_lab <key>=<option>`: a Design lab look (ui/kit/DesignLab.kt).
        if (lab && dev.nerzouille.koan.ui.kit.DesignLab.fromIntent(intent?.getStringExtra("debug_lab"))) return true
        return pull != null || theme != null || page != null
    }

    /**
     * Links and text other apps send (and text selected there, "Search in Koan"): they open as a
     * new tab in the current space (KoanRoot).
     */
    private fun handleIntent(intent: Intent?) {
        // The home-screen widget's bar: the start page, keyboard up (no tour sheet under it).
        if (WidgetRoute.actionFor(intent?.action) == WidgetRoute.Action.Search) {
            openedFromLink = true
            (application as KoanApp).components.widgetSearch.value = true
            return
        }
        val link = intent?.takeIf { it.action == Intent.ACTION_VIEW }?.dataString
        if (PairingFlow.isPairingLink(link)) {
            openedFromLink = true
            (application as KoanApp).components.pairLink.value = dev.nerzouille.koan.engine.PairLinkRequest(link!!, fromOtherApp = true)
            return
        }
        // A video another app opened (a file, or a link straight to a video file): Koan's player
        // over the current screen, never a tab.
        if (intent?.action == Intent.ACTION_VIEW) {
            val data = intent.data
            val player = (application as KoanApp).components.player
            when {
                data != null && (data.scheme == "content" || data.scheme == "file") && intent.type.orEmpty().startsWith("video/") -> {
                    openedFromLink = true
                    val name = runCatching {
                        contentResolver.query(data, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c -> if (c.moveToFirst()) c.getString(0) else null }
                    }.getOrNull()
                    player.open(dev.nerzouille.koan.ui.player.videoOfFile(data.toString(), name))
                    return
                }
                dev.nerzouille.koan.ui.player.downloadableVideo(intent.dataString) != null -> {
                    // Looks like a video file: the player if the server says so, else a tab as usual.
                    openedFromLink = true
                    val url = intent.dataString!!
                    val from = referrer?.takeIf { it.scheme == "android-app" }?.host?.takeIf { it != packageName }
                    val components = (application as KoanApp).components
                    lifecycleScope.launch {
                        if (dev.nerzouille.koan.ui.player.isVideoFile(url)) {
                            player.open(dev.nerzouille.koan.ui.player.videoOfLink(url))
                        } else {
                            components.incoming.value = Incoming(url, Incoming.Kind.Url, referrer = from, fromWidget = fromWidget(intent))
                        }
                    }
                    return
                }
            }
        }
        val incoming = when (intent?.action) {
            // Custom Tabs links too: a VIEW with a session extra, opened like any other link.
            Intent.ACTION_VIEW -> intent.dataString?.let { Incoming(it, Incoming.Kind.Url) }
            Intent.ACTION_WEB_SEARCH -> intent.getStringExtra(SearchManager.QUERY)?.let { Incoming(it, Incoming.Kind.Shared) }
            Intent.ACTION_SEND -> intent.getStringExtra(Intent.EXTRA_TEXT)?.let { Incoming(it, Incoming.Kind.Shared) }
            Intent.ACTION_PROCESS_TEXT -> intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)?.let { Incoming(it.toString(), Incoming.Kind.Selected) }
            WidgetRoute.ACTION_QUERY -> intent.getStringExtra(WidgetRoute.EXTRA_QUERY)?.let { Incoming(it, Incoming.Kind.Search) }
            else -> null
        } ?: return
        if (incoming.text.isBlank()) return
        openedFromLink = true
        val from = referrer?.takeIf { it.scheme == "android-app" }?.host?.takeIf { it != packageName }
        (application as KoanApp).components.incoming.value = incoming.copy(referrer = from, fromWidget = fromWidget(intent))
    }

    /** Sent by Koan's own widget (its QR scanner or mic): Back closes the tab like any other. */
    private fun fromWidget(intent: Intent?) = intent?.getBooleanExtra(WidgetRoute.EXTRA_FROM_WIDGET, false) == true

    /** This time Koan came to the front for a link or a share: never the start page. */
    private var openedFromLink = false

    /**
     * Back after being unused longer than the setting (not for a link): the start page. Checked
     * once per return to the front, after any new intent has arrived.
     */
    private fun checkStartPage() {
        val components = (application as KoanApp).components
        val fromLink = openedFromLink
        openedFromLink = false
        val known = hiddenAt
        hiddenAt = Long.MAX_VALUE
        val hiddenFor = known?.let { System.currentTimeMillis() - it }
        dev.nerzouille.koan.engine.StartTrace.log("resume: fromLink=$fromLink hiddenAt=${hiddenFor}ms ago")
        if (fromLink || known == Long.MAX_VALUE) return
        // The tour (first launch) or a version's "What's new": on a normal launch only.
        components.appScope.launch {
            val sheet = dueSheet(components.settings.tourSeen(), featureVersion(BuildConfig.VERSION_NAME))
            if (sheet != null) components.tour.value = sheet
        }
        components.appScope.launch {
            val at = known ?: components.lastPlace.hiddenAt() ?: return@launch
            val lab = dev.nerzouille.koan.ui.overview.StackLab
            val after = if (lab.available && lab.shortStartPage) lab.SHORT_START_PAGE_MS
            else components.settings.startPageAfter.first().millis ?: return@launch
            val away = System.currentTimeMillis() - at
            dev.nerzouille.koan.engine.StartTrace.log("start page check: away=${away}ms after=${after}ms -> ${away >= after}")
            if (away >= after) components.startPage.value = true
        }
    }

    private var pip: PictureInPicture? = null

    /** Back in focus during a fullscreen video (a dialog, the shade, a rotation): bars away again. */
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        val components = (application as KoanApp).components
        val fullscreen = components.store.state.selectedTabId?.let { components.store.state.findTab(it) }?.content?.fullScreen == true
        if (hasFocus && (fullscreen || components.player.standalone != null)) dev.nerzouille.koan.ui.player.hideBars(window)
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        pip?.onUserLeaveHint()
    }

    override fun onPictureInPictureModeChanged(isInPictureInPictureMode: Boolean, newConfig: android.content.res.Configuration) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        pip?.onModeChanged(isInPictureInPictureMode)
        // The private lock: a PiP window on screen counts as Private open (no timer). The time away
        // starts in onStop (the window closed, or Audio only), or the screen off locks at once.
    }

    override fun onDestroy() {
        pip?.let { p ->
            p.release()
            // The process outlives this activity ("Audio only" finishes it): don't keep it reachable.
            (application as KoanApp).components.pip.compareAndSet(p, null)
        }
        pip = null
        super.onDestroy()
    }

    // High refresh only while the user interacts (and the animations that follow); see RefreshBooster.
    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        refresh.onInput()
        if (ev.actionMasked == MotionEvent.ACTION_UP) (application as KoanApp).components.lastInputAt = SystemClock.uptimeMillis()
        return super.dispatchTouchEvent(ev)
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        refresh.onInput()
        if (event.action == KeyEvent.ACTION_UP) (application as KoanApp).components.lastInputAt = SystemClock.uptimeMillis()
        return super.dispatchKeyEvent(event)
    }

    override fun onStart() {
        super.onStart()
        val components = (application as KoanApp).components
        components.sync.onForeground()
        components.privateMode.onShown()
    }

    /**
     * Private shown: no screenshots, screen recordings or Recents preview (FLAG_SECURE), unless
     * "Allow screenshots" is on, or the hidden dev-build switch (never in a release build).
     */
    private fun watchSecureWindow(components: dev.nerzouille.koan.engine.Components) {
        val devBuild = BuildConfig.DEBUG || BuildConfig.BUILD_TYPE == "dev"
        lifecycleScope.launch {
            kotlinx.coroutines.flow.combine(
                components.privateMode.on,
                components.settings.privateScreenshots,
                components.settings.devFlagSecureOff,
            ) { on, allowed, devOff -> on && !allowed && !(devBuild && devOff) }
                .collect { secure ->
                    if (secure) window.addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
                    else window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
                }
        }
    }

    override fun onResume() {
        super.onResume()
        checkStartPage()
    }

    override fun onStop() {
        val components = (application as KoanApp).components
        // Not for a rotation: the activity comes straight back.
        if (!isChangingConfigurations) {
            val now = System.currentTimeMillis()
            hiddenAt = now
            components.appScope.launch { components.lastPlace.saveHiddenAt(now) }
        }
        components.sync.onBackground()
        if (!isChangingConfigurations) {
            components.privateMode.onHidden()
            components.privateTabs.saveNow()
        }
        super.onStop()
    }

    override fun onPause() {
        // Leaving Koan: screenshot the page, so the next start (or a restore) shows it at once.
        val components = (application as KoanApp).components
        if (components.privateMode.on.value) components.privateTabs.tabs.captureCurrent("app hidden")
        else components.tabs.captureCurrent("app hidden")
        refresh.stop()
        super.onPause()
    }
}
