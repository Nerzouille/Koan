package dev.nerzouille.koan.ui.browser

import android.view.Choreographer
import android.view.View
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imeAnimationTarget
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsIgnoringVisibility
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import dev.nerzouille.koan.engine.Components
import dev.nerzouille.koan.thumbs.ThumbnailStore
import dev.nerzouille.koan.ui.bar.barZone
import dev.nerzouille.koan.ui.kit.KoanHaptics
import dev.nerzouille.koan.ui.overview.LocalCardHero
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.PageTokens
import dev.nerzouille.koan.ui.theme.PullTokens
import kotlin.math.roundToInt
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.withTimeoutOrNull
import mozilla.components.browser.state.selector.findTab
import mozilla.components.browser.state.selector.selectedTab
import mozilla.components.feature.session.SessionFeature
import mozilla.components.lib.state.ext.flow

/** Arc's page card scales from its top centre. */
private val PullCardOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 0f)

/** GeckoView's own keyboard listener (GeckoView.KEYBOARD_WINDOW_INSETS_LISTENER, GeckoView 157). */
private const val GECKO_KEYBOARD_LISTENER = "KEYBOARD_WINDOW_INSETS_LISTENER"

/**
 * Page view: the live engine view, full height under the dock (drawn by KoanRoot), which hides as
 * the page scrolls (GeckoView dynamic toolbar). The [cover] sits on top while a tab comes up.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BrowserScreen(
    components: Components,
    dock: DockState,
    /** A fullscreen video: the page takes the whole screen (no dock, no status bar inset). */
    fullScreen: Boolean,
    /** Find in page holds the dock in place: the page ends above it (its last lines reachable). */
    findOpen: Boolean,
    cover: CoverTarget?,
    /** The status bar is hidden over the page: the page runs up to the top edge (it shows over it, if at all). */
    toTop: Boolean,
    /** Status bar "Hide on scroll": [dock] hides it once the page is scrolled down ([DockState.statusHidden]). */
    statusScroll: Boolean,
    swipe: TabSwipe,
    /** Landscape: false = no dock under the page (the sidebar is beside it). */
    docked: Boolean = true,
    /** The keyboard is for Koan's own search, which covers the page: the page keeps its height under it. */
    keyboardOver: Boolean = false,
) {
    val hero = LocalCardHero.current
    val context = LocalContext.current
    val store = components.store
    val session = components.sessionUseCases

    // Android's autofill service fills regular tabs' forms; Koan keeps the save prompt (SystemAutofillView).
    val pageView = remember {
        SystemAutofillView(context).apply {
            // window.print() goes through Android's print dialog, which needs the activity (held weakly).
            setActivityContext(context)
        }
    }
    val engineView = pageView.engineView
    val sessionFeature = remember {
        SessionFeature(store, session.goBack, session.goForward, pageView)
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> sessionFeature.start()
                Lifecycle.Event.ON_STOP -> sessionFeature.stop()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        components.tabs.attach(engineView)
        components.privateTabs.tabs.attach(engineView)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            sessionFeature.stop()
            components.tabs.attach(null)
            components.privateTabs.tabs.attach(null)
        }
    }

    // The page ends above the navigation bar (a solid strip below it, as Firefox) and above the
    // keyboard: it is exactly what can be seen. GeckoView would also take the keyboard off the
    // page itself (it reads it from the window), hiding the bottom of the page twice: its keyboard
    // listener goes (GeckoView adds it back each time its view attaches). The dock over the page
    // is GeckoView's dynamic toolbar: the page is laid out above it, so a fixed bottom bar sits on
    // the dock and follows it down as it slides away (the clipping is minus the part slid away).
    DisposableEffect(engineView) {
        val gecko = engineView.getChildAt(0)
        fun dropKeyboard() = engineView.removeWindowInsetsListener(GECKO_KEYBOARD_LISTENER)
        val onAttach = object : View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(v: View) = dropKeyboard()
            override fun onViewDetachedFromWindow(v: View) = Unit
        }
        gecko?.addOnAttachStateChangeListener(onAttach)
        if (gecko?.isAttachedToWindow == true) dropKeyboard()
        onDispose { gecko?.removeOnAttachStateChangeListener(onAttach) }
    }
    SafeAreaRelay(engineView.getChildAt(0) as? org.mozilla.geckoview.GeckoView, store, on = !docked)
    // A fullscreen video turning (portrait ↔ landscape): Gecko clears its resized surface with its
    // clear colour, white by default, which flashed. Black while fullscreen, Gecko's white after.
    LaunchedEffect(fullScreen) {
        val gecko = engineView.getChildAt(0) as? org.mozilla.geckoview.GeckoView ?: return@LaunchedEffect
        val clear = if (fullScreen) android.graphics.Color.BLACK else android.graphics.Color.WHITE
        gecko.session?.compositorController?.clearColor = clear
    }
    val density = LocalDensity.current
    val imeUp = WindowInsets.isImeVisible
    val navPx = WindowInsets.navigationBars.getBottom(density)
    // The keyboard the page ends above, changed once per show or hide, never along the keyboard's
    // slide: each resize costs Gecko frames, and a page resized every frame flashes bands between
    // it and the keyboard. Showing: the keyboard slides up over the page, which then ends at it.
    // Hiding: the page takes its full height at once and the keyboard slides away over it.
    val ime = WindowInsets.ime
    val imeTarget = WindowInsets.imeAnimationTarget
    var keyboardPx by remember { mutableIntStateOf(0) }
    val over by rememberUpdatedState(keyboardOver)
    LaunchedEffect(density) {
        snapshotFlow { ime.getBottom(density) to imeTarget.getBottom(density) }.collect { (now, target) ->
            if (target <= now) keyboardPx = if (over) 0 else target
        }
    }
    val dockZonePx = with(density) { barZone(overview = false).roundToPx() }
    // The dock slides off the screen entirely, the strip under the page included.
    dock.heightPx = if (fullScreen || !docked) 0f else (dockZonePx + navPx).toFloat()
    dock.deadZonePx = with(density) { PageTokens.DockDeadZone.toPx() }
    // A field in the page has the keyboard (not the address field, find, the overview): the dock
    // steps aside and the page runs exactly down to the keyboard, no room kept for the dock.
    // Decided as the keyboard comes up: the address field closing with the keyboard still sliding
    // away must not flip the page into it.
    var typingInPage by remember { mutableStateOf(false) }
    LaunchedEffect(imeUp) { typingInPage = imeUp && !dock.locked && !fullScreen }
    LaunchedEffect(typingInPage) { dock.keyboardFor(typingInPage) }
    // No dynamic toolbar while the dock can't slide: with the keyboard (it is away; switched in the
    // same frame as the page's resize), and while find
    // is open (a plain bar the page ends above; as a dynamic toolbar, the page's last lines would
    // only show once it hides).
    // A short page keeps its dock (PageFit): no dynamic toolbar, the page view stops above the dock.
    // No dock (landscape): nothing to make room for.
    val fit = remember { PageFit() }
    val shortPage = docked && fit.short && !typingInPage
    val aboveDock = shortPage || (findOpen && docked)
    val plainBar = fullScreen || !docked || findOpen || shortPage
    val toolbarPx = if (plainBar || (typingInPage && keyboardPx > navPx)) 0 else dockZonePx
    LaunchedEffect(toolbarPx) {
        engineView.setDynamicToolbarMaxHeight(toolbarPx)
        if (toolbarPx == 0) return@LaunchedEffect
        snapshotFlow { dock.offset.coerceAtMost(toolbarPx.toFloat()).roundToInt() }
            .distinctUntilChanged()
            .collect { slid -> engineView.setVerticalClipping(-slid) }
    }
    // The dock follows what the page itself scrolls, never on a short page.
    dock.pageShort = { fit.short }
    // Short decided: the dock (if away) comes back, and stays.
    LaunchedEffect(fit.short) { if (fit.short) dock.show() }
    // Judge the page on screen: once its load has settled (loaded, height unchanged for a while),
    // with no finger down and the page still, never mid-gesture or mid-fling.
    val canJudge by rememberUpdatedState(docked && !fullScreen && !findOpen && !typingInPage)
    val shortPadPx by rememberUpdatedState(dockZonePx)
    LaunchedEffect(engineView) {
        var lastY = Float.NaN
        var movedAt = 0L
        val hysteresis = with(density) { PageTokens.ShortPageHysteresis.toPx() }
        fun judge() {
            val tab = store.state.selectedTab ?: return
            fit.forPage(tab.id to tab.content.url)
            val now = android.os.SystemClock.uptimeMillis()
            val y = engineView.verticalScrollPosition.value
            if (y != lastY) {
                lastY = y
                movedAt = now
            }
            val heightAt = components.pageHeights.changedAt(tab.id)
            val settled = heightAt != null && !tab.content.loading && now - heightAt >= PageTokens.PAGE_FIT_SETTLE_MS
            val still = !dock.touching && now - movedAt >= PageTokens.PAGE_FIT_STILL_MS
            if (!settled || !still || !canJudge) return
            // The view as it would be with the dock gone: under the dock too (a short page's view
            // stops above it), and with Hide on scroll, up to the top of the screen.
            val fullView = engineView.height + (if (fit.short) shortPadPx else 0) + (dock.statusHidesPx - dock.hiddenStatusPx)
            val range = PageFitRules.rangeGonePx(components.pageHeights.heightPx(tab.id), fullView)
            fit.judge(range, dock.heightPx + dock.statusHidesPx, hysteresis)
        }
        while (true) {
            delay(PageTokens.PAGE_FIT_CHECK_MS)
            judge()
        }
    }
    LaunchedEffect(engineView) {
        // Near the top of a page the dock always shows (DockState.pageAt and settle).
        val nearTop = with(density) { PageTokens.DockNearTop.toPx() }
        dock.nearTopPx = nearTop
        engineView.verticalScrollPosition.collect { y ->
            dock.pageAt(y)
            dock.pageScrolledTo(y)
            // Scrolling changes what the card should show: a screenshot follows once it stops.
            components.shownTabs().pageScrolled()
        }
    }

    // Pull to refresh: the indicator lets go once the reload has loaded (or another tab came up).
    val scope = rememberCoroutineScope()
    val pull = remember { PullRefresh(scope) }
    pull.still = dev.nerzouille.koan.ui.kit.rememberAnimationsOff()
    val pullStyle = PullLab.style
    val windowHeight = androidx.compose.ui.platform.LocalWindowInfo.current.containerSize.height
    with(density) {
        pull.slides = pullStyle.slides
        pull.triggerPx = (if (pullStyle.slides) PullTokens.SlideTrigger else PullTokens.Trigger).toPx()
        pull.restPx = (if (pullStyle.slides) PullTokens.SlideRest else PullTokens.Trigger).toPx()
        pull.maxPx = if (pullStyle.slides) windowHeight * PullTokens.SLIDE_MAX_FRACTION else PullTokens.Max.toPx()
    }
    val currentId by components.store.observeSlice(Unit) { it.selectedTabId }
    LaunchedEffect(currentId) { pull.done() }
    // Let go past the trigger: reload. It listens before it reloads (a quick reload is never
    // missed); the page goes back up on the first sign the reload shows (PullTiming), never before
    // MIN_SPIN_MS, never after HAND_OFF_MS (the address bar's load line then takes over).
    LaunchedEffect(pull.refreshing) {
        if (!pull.refreshing) return@LaunchedEffect
        val start = System.currentTimeMillis()
        val id = currentId
        val errors = components.errorPages
        fun seen(s: mozilla.components.browser.state.state.BrowserState, waiting: Set<String>): PullSeen {
            val c = id?.let(s::findTab)?.content
            val error = id != null && id !in waiting && errors.isShowing(id)
            return PullSeen(c?.url, c?.firstContentfulPaint == true, c?.loading == true, error)
        }
        val timing = PullTiming(seen(store.state, errors.waiting.value))
        val sign = async(start = kotlinx.coroutines.CoroutineStart.UNDISPATCHED) {
            withTimeoutOrNull(PullTokens.HAND_OFF_MS) {
                kotlinx.coroutines.flow.combine(store.flow(), errors.waiting, ::seen).mapNotNull(timing::see).first()
            }
        }
        // Offline on a loaded page: no reload, the page stays (ErrorPages); the pull lets go at once.
        if (id == null || !components.reloadTab(id)) {
            sign.cancel()
            pullLog("reload: skipped, the page stays")
            pull.done()
            return@LaunchedEffect
        }
        val why = sign.await()
        val signAt = if (why == null) null else System.currentTimeMillis() - start
        delay(PullTiming.backAt(signAt) - (System.currentTimeMillis() - start))
        val at = signAt?.let { " (sign at ${it}ms)" }.orEmpty()
        pullLog("reload: back up after ${System.currentTimeMillis() - start}ms, ${(why ?: PullBack.HandOff).why}$at")
        pull.done()
    }
    val view = LocalView.current

    // The status bar's row whether it shows or not: the page's top moves exactly when [toTop]
    // changes, not again a few frames later when the system's inset follows.
    val statusRowPx = WindowInsets.statusBarsIgnoringVisibility.getTop(density)
    SideEffect { dock.statusScroll(if (statusScroll && docked && !fullScreen) statusRowPx.toFloat() else 0f) }
    // "Hide on scroll" moved the page's top: the page is held where it was ([DockState.statusShift])
    // while the engine draws it at the new size (it tells no one when: a few frames,
    // [PageTokens.STATUS_SETTLE_FRAMES]), then glides to its new place (DockState.statusSettled).
    DisposableEffect(engineView) {
        val gecko = engineView.getChildAt(0)
        val frames = Choreographer.getInstance()
        var left = 0
        val tick = object : Choreographer.FrameCallback {
            override fun doFrame(frameTimeNanos: Long) {
                if (--left > 0) return frames.postFrameCallback(this)
                dock.statusSettled()
            }
        }
        val resized = View.OnLayoutChangeListener { _, _, top, _, bottom, _, oldTop, _, oldBottom ->
            if (bottom - top == oldBottom - oldTop || dock.statusShift == 0f) return@OnLayoutChangeListener
            frames.removeFrameCallback(tick)
            left = PageTokens.STATUS_SETTLE_FRAMES
            frames.postFrameCallback(tick)
        }
        gecko?.addOnLayoutChangeListener(resized)
        onDispose {
            gecko?.removeOnLayoutChangeListener(resized)
            frames.removeFrameCallback(tick)
        }
    }
    // Never held for long, should the page view not change size after all.
    LaunchedEffect(dock.statusHidden) {
        delay(PageTokens.STATUS_SETTLE_MAX_MS)
        dock.statusSettled()
    }
    // A pull that starts this high on the screen belongs to the status bar (its notifications).
    val statusStripPx = statusRowPx + with(density) { PullTokens.StatusStripMargin.toPx() }
    val base = KoanTheme.colors.Base

    val bottomPx = pageBottomPx(docked, navPx, keyboardPx)

    Box(
        Modifier
            .fillMaxSize()
            // A fullscreen video: black edge to edge, never Koan's background in a band.
            .background(if (fullScreen) androidx.compose.ui.graphics.Color.Black else base)
            .then(if (fullScreen || toTop) Modifier else Modifier.padding(top = with(density) { statusRowPx.toDp() }))
            // While the page is held below its new place (the status bar just hid), its bottom hangs
            // below the page view: covered, never seen in the navigation bar's strip.
            .drawWithContent {
                drawContent()
                val below = dock.statusShift
                if (below > 0f) drawRect(base, Offset(0f, size.height), Size(size.width, below))
            }
            // Landscape: down to the bottom edge, the gesture bar over it (SafeAreaRelay tells the page).
            .then(if (fullScreen) Modifier else Modifier.padding(bottom = with(density) { bottomPx.toDp() }))
            // Find, or a short page (PageFit): the page ends above the dock, no dynamic toolbar.
            .then(if (aboveDock && !fullScreen) Modifier.padding(bottom = barZone(overview = false)) else Modifier)
            // Where the card flying to and from the overview starts and ends.
            .onGloballyPositioned { hero.pageRect = it.boundsInRoot() }
            .pullToRefresh(
                pull,
                atTop = { !fullScreen && !swipe.active && engineView.verticalScrollPosition.value < 1f },
                // In the page's own coordinates: the strip's bottom less where the page starts.
                statusStrip = { statusStripPx - hero.pageRect.top },
                // Gecko's own "can overscroll top" is never set while the dock is on the page:
                // the page only has to keep its touches (maps, canvases, pages with their own pull).
                pageTouch = {
                    engineView.getInputResultDetail().let {
                        when {
                            it.isTouchHandledByWebsite() -> PageTouch.Kept
                            it.isTouchHandlingUnknown() -> PageTouch.Unknown
                            else -> PageTouch.Free
                        }
                    }
                },
                // The reload itself is the watcher's above (it listens first).
                onRefresh = {},
                onTick = { KoanHaptics.tick(view) },
            )
            .pointerInput(dock) {
                // Watch (never consume) the fingers on the page: the dock settles when they lift.
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        when {
                            event.changes.all { !it.pressed } -> {
                                dock.settle()
                            }
                            event.changes.count { it.pressed && !it.previousPressed } > 0 -> dock.onTouchDown()
                        }
                    }
                }
            },
    ) {
        // A swipe on the dock: the tabs of the stack form a strip that follows the finger. The live
        // page (and its cover) sits in its slot, the tabs around the screen show their screenshots.
        Box(
            Modifier.fillMaxSize().graphicsLayer {
                translationX = if (swipe.active) (swipe.live - swipe.pos) * swipe.pageWidthPx else 0f
                // Arc: the page itself slides down with the pull, a card that scales down a little.
                translationY = (if (pullStyle.slides && !fullScreen) pull.pull.value else 0f) + dock.statusShift
                val card = if (pullStyle.slides && !fullScreen) cardScale(pull.pull.value, pull.triggerPx) else 1f
                scaleX = card
                scaleY = card
                transformOrigin = if (fullScreen) androidx.compose.ui.graphics.TransformOrigin.Center else PullCardOrigin
                // A fullscreen video follows the player's swipe down and flies to the mini-player.
                if (fullScreen) {
                    val p = components.player
                    translationY = p.webDragY.floatValue
                    scaleX = p.webScale.floatValue
                    scaleY = p.webScale.floatValue
                }
            },
        ) {
            AndroidView(factory = { pageView }, modifier = Modifier.fillMaxSize())
            PageCover(cover, store)
            if (!pullStyle.slides) PullIndicator(pull, Modifier.align(Alignment.TopCenter))
        }
        // Pull to refresh, Arc: what the page uncovers as it slides down, fixed to the screen and
        // drawn over the page outside its card shape (its rounded corners, its shadow).
        if (pullStyle.slides && !fullScreen) {
            // The status bar above this box (none when it's hidden): the backdrop starts behind it.
            val statusPx = if (toTop) 0 else statusRowPx
            PullBackdrop(pull, statusPx = statusPx.toFloat(), windowHeightPx = windowHeight.toFloat(), Modifier.align(Alignment.TopCenter))
        }
        if (swipe.active) {
            val strip = swipe.strip
            for (i in (swipe.anchor - 1)..(swipe.anchor + 1)) {
                if (i == swipe.live) continue
                val tab = strip.getOrNull(i) ?: continue
                key(tab.koanTabId) {
                    PagePreview(
                        CoverTarget.of(tab, blank = false),
                        Modifier.graphicsLayer { translationX = (i - swipe.pos) * swipe.pageWidthPx },
                    )
                }
            }
        }
    }
    // The screenshots one more tab out are decoded ahead, so the next swipe of a chain shows them
    // from its first frame.
    LaunchedEffect(swipe.anchor, swipe.strip) {
        val strip = swipe.strip
        val a = swipe.anchor
        ThumbnailStore.prefetch(((a - 2)..(a + 2)).mapNotNull { strip.getOrNull(it)?.thumbnailKey })
    }
}

/**
 * What the page keeps free under it: the keyboard, and over a dock the navigation bar too. Never
 * less than nothing: Android 11 can say a keyboard on its way out is below the screen's bottom as
 * the phone turns, and a negative padding closes Koan.
 */
internal fun pageBottomPx(docked: Boolean, navPx: Int, keyboardPx: Int): Int = maxOf(if (docked) navPx else 0, keyboardPx)
