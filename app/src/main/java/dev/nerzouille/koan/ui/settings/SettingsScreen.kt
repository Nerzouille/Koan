package dev.nerzouille.koan.ui.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import dev.nerzouille.koan.data.LandscapeLayout
import dev.nerzouille.koan.data.SidebarSide
import dev.nerzouille.koan.data.SidebarTint
import dev.nerzouille.koan.data.StartPageAfter
import dev.nerzouille.koan.data.SyncBackChoice
import dev.nerzouille.koan.data.ThemeMode
import dev.nerzouille.koan.search.EngineDraft
import dev.nerzouille.koan.search.SearchEngine
import dev.nerzouille.koan.ui.bar.DrawerStatus
import dev.nerzouille.koan.ui.bar.label
import dev.nerzouille.koan.ui.icons.KoanIcons
import dev.nerzouille.koan.ui.menu.UBlockUi
import dev.nerzouille.koan.ui.sheet.SheetNav
import dev.nerzouille.koan.ui.theme.BrandSpinner
import dev.nerzouille.koan.ui.theme.FirstRunTokens
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.SettingsTokens
import dev.nerzouille.koan.ui.theme.SheetTokens
import dev.nerzouille.koan.ui.theme.brandOutline
import dev.nerzouille.koan.update.UpdateStatus
import kotlin.math.abs

/** Settings' pages. */
sealed interface SettingsPage {
    data object Root : SettingsPage
    data object SearchEngines : SettingsPage

    /** Add ([id] null, maybe prefilled from a page's [draft]) or edit a custom search engine. */
    data class EditEngine(val id: String?, val draft: EngineDraft? = null) : SettingsPage
    data object Account : SettingsPage
    data object About : SettingsPage
    data object DownloadFolder : SettingsPage
    data object Passwords : SettingsPage
    data object Translation : SettingsPage
    data class PasswordSite(val site: String) : SettingsPage
    data object AddPassword : SettingsPage
    data object Import : SettingsPage
    data object Spaces : SettingsPage

    /** Dev builds only: Debug › Stack style. */
    data object StackStyle : SettingsPage

    /** Dev builds only: Debug › Pull to refresh. */
    data object PullStyle : SettingsPage
}

/** The password pages: no brand wash on them (koan-identity §1.3). */
val SettingsPage.isPasswords: Boolean
    get() = this == SettingsPage.Passwords || this is SettingsPage.PasswordSite || this == SettingsPage.AddPassword

/** Everything Settings shows and does. [email] null = signed out. */
@Immutable
class SettingsUi(
    val theme: ThemeMode,
    val onTheme: (ThemeMode) -> Unit,
    val engine: SearchEngine,
    val onEngine: (SearchEngine) -> Unit,
    /** Koan's engines, then the owner's own. */
    val engines: List<SearchEngine>,
    val onSaveEngine: (SearchEngine) -> Unit,
    val onDeleteEngine: (SearchEngine) -> Unit,
    /** How long unused before Koan comes back on the start page. */
    val startPageAfter: StartPageAfter,
    val onStartPageAfter: (StartPageAfter) -> Unit,
    /** Suggestions from the search engine while typing. */
    val suggestions: Boolean,
    val onSuggestions: (Boolean) -> Unit,
    /** Two-way sync: which collections Koan sends to the account. */
    val syncBack: SyncBackChoice,
    val onSyncBack: (SyncBackChoice) -> Unit,
    val syncBackPasswordEdits: Boolean = false,
    val onSyncBackPasswordEdits: (Boolean) -> Unit = {},
    /** The last two-way sync outcome per collection (no content). */
    val syncWriteStatus: Map<String, String> = emptyMap(),
    /** The status bar in the page view: shown, hidden while scrolled down, or hidden. */
    val statusBar: dev.nerzouille.koan.data.StatusBarMode,
    val onStatusBar: (dev.nerzouille.koan.data.StatusBarMode) -> Unit,
    /** The landscape sidebar's side, and when it takes its space's colour. */
    val sidebarSide: SidebarSide = SidebarSide.Left,
    val onSidebarSide: (SidebarSide) -> Unit = {},
    val sidebarTint: SidebarTint = SidebarTint.OnSwitch,
    val onSidebarTint: (SidebarTint) -> Unit = {},
    /** lab/landscape: the designs being compared. */
    val landscapeLayout: LandscapeLayout = LandscapeLayout.Expanded,
    val onLandscapeLayout: (LandscapeLayout) -> Unit = {},
    val pictureInPicture: Boolean = true,
    val onPictureInPicture: (Boolean) -> Unit = {},
    val email: String?,
    val status: DrawerStatus,
    val onSyncNow: () -> Unit,
    val onSignIn: () -> Unit,
    val onSignOut: () -> Unit,
    /** Koan is the phone's default browser. */
    val isDefault: Boolean,
    val onMakeDefault: () -> Unit,
    val version: String,
    /** One look at GitHub's releases (About calls it when it opens). */
    val checkUpdate: suspend () -> UpdateStatus,
    /** The daily update check at launch and its card (About › Check for updates). */
    val updateCheck: Boolean = true,
    val onUpdateCheck: (Boolean) -> Unit = {},
    /** Debug: the update strip, row and dot now, with a made-up newer version. Null in a release build. */
    val onFakeUpdate: (() -> Unit)? = null,
    /** A newer Koan, until it is installed: the "Update available" row under the account card. */
    val update: UpdateStatus.Available? = null,
    /** Replays the first-run tour (About). */
    val onTour: () -> Unit,
    /** Replays this version's "What's new" (About); null = it has none (the changelog instead). */
    val onWhatsNew: (() -> Unit)?,
    /** Opens a page (changelog, licences) in a new tab. */
    val onOpenUrl: (String) -> Unit,
    /** Where downloads go: null = the phone's Download folder, else the picked folder's name. */
    val downloadFolder: String?,
    val onPickDownloadFolder: () -> Unit,
    val onDefaultDownloadFolder: () -> Unit,
    val onShowDownloads: () -> Unit,
    val passwords: PasswordsUi,
    val translation: TranslationSettings = TranslationSettings(),
    /** uBlock Origin: null = not installed. */
    val ublock: UBlockUi?,
    /** Requests it blocked over the last 7 days. */
    val ublockWeek: Int,
    val onUblock: (Boolean) -> Unit,
    val onInstallUblock: () -> Unit,
    /** The settings themselves, for the private browsing rows (PrivacySettings reads them). */
    val settings: dev.nerzouille.koan.data.Settings? = null,
    /** Settings › Import (null: not offered). */
    val importer: dev.nerzouille.koan.data.Importer? = null,
    /** Settings › Spaces (null: not offered). */
    val spaces: SpacesUi? = null,
)

/**
 * Settings, full screen (design 7n), its pages pushed from the right like a sheet's. Back pops a
 * page, then [onClose]. Page slides are layer-only.
 */
@Composable
fun SettingsScreen(ui: SettingsUi, nav: SheetNav<SettingsPage>, onClose: () -> Unit, modifier: Modifier = Modifier) {
    val palette = KoanTheme.colors
    BackHandler { if (!nav.pop()) onClose() }
    Box(
        modifier
            .fillMaxSize()
            .background(palette.Base)
            .settingsWash(palette.isDark),
    ) {
        nav.pages.forEachIndexed { i, page ->
            key(i, page) {
                val interactive = i == nav.depth
                val back = if (i == 0) onClose else { { nav.pop(); Unit } }
                Box(
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val f = i - nav.pos
                            translationX = size.width * if (f >= 0f) f else f * SheetTokens.PUSH_PARALLAX
                            alpha = if (abs(f) >= 1f) 0f else 1f
                        }
                        .then(if (i > 0) Modifier.background(palette.Base) else Modifier)
                        // Never the brand on password UI (koan-identity §1.3): Passwords pages are plain Base.
                        .then(if (i > 0 && !page.isPasswords) Modifier.settingsWash(palette.isDark) else Modifier),
                ) {
                    when (page) {
                        SettingsPage.Root -> RootPage(ui, interactive, back) { nav.push(it) }
                        SettingsPage.SearchEngines -> EnginesPage(ui, interactive, back) { nav.push(it) }
                        is SettingsPage.EditEngine -> EngineEditPage(ui, page, interactive, back)
                        SettingsPage.Account -> AccountPage(ui, interactive, back)
                        SettingsPage.About -> AboutPage(ui, interactive, back)
                        SettingsPage.DownloadFolder -> FolderPage(ui, interactive, back)
                        SettingsPage.Translation -> TranslationPage(ui.translation, interactive, back)
                        SettingsPage.Passwords -> PasswordsPage(
                            ui.passwords, interactive, back,
                            onOpenSite = { nav.push(SettingsPage.PasswordSite(it)) },
                            onAdd = { nav.push(SettingsPage.AddPassword) },
                        )
                        SettingsPage.AddPassword -> AddPasswordPage(ui.passwords, interactive, back)
                        SettingsPage.Import -> ImportPage(ui.importer, interactive, back)
                        SettingsPage.Spaces -> ui.spaces?.let { SpacesPage(it, interactive, back) }
                        is SettingsPage.PasswordSite -> PasswordSitePage(ui.passwords, page.site, interactive, back)
                        SettingsPage.StackStyle -> StackStylePage(interactive, back)
                        SettingsPage.PullStyle -> PullStylePage(interactive, back)
                    }
                }
            }
        }
    }
}

@Composable
private fun RootPage(ui: SettingsUi, on: Boolean, onBack: () -> Unit, push: (SettingsPage) -> Unit) {
    SettingsPageFrame("Settings", on, onBack) {
        AccountCard(ui, on) { if (ui.email == null) ui.onSignIn() else push(SettingsPage.Account) }
        ui.update?.let { UpdateRow(it, on, ui.onOpenUrl) }

        SettingsSection("General")
        SpacesEntry(ui.spaces, on) { push(SettingsPage.Spaces) }
        SettingsRow(KoanIcons.Search, "Search engine", on, value = ui.engine.label, chevron = true, onClick = { push(SettingsPage.SearchEngines) })
        SettingsDivider()
        SettingsToggleRow(
            KoanIcons.Reader, "Search suggestions", on, checked = ui.suggestions, onChange = ui.onSuggestions,
            subtitle = "From ${ui.engine.label} while you type",
        )
        SettingsDivider()
        SettingsRow(KoanIcons.Essentials, "Start page", on, subtitle = "When Koan comes back after this long unused")
        Segmented(StartPageAfter.entries.map { it to it.label }, ui.startPageAfter, on, ui.onStartPageAfter)
        Spacer(Modifier.height(SettingsTokens.Divider * 10))
        SettingsDivider()
        SettingsRow(
            KoanIcons.Translate, "Translation", on,
            subtitle = "Always or never, by language and site",
            chevron = true,
            onClick = { push(SettingsPage.Translation) },
        )
        SettingsDivider()
        SettingsRow(
            KoanIcons.Globe, "Default browser", on,
            subtitle = if (ui.isDefault) "Links from other apps open in Koan" else "Open links from other apps in Koan",
            value = if (ui.isDefault) "Koan" else "Set",
            chevron = !ui.isDefault,
            onClick = if (ui.isDefault) null else ui.onMakeDefault,
        )

        SettingsSection("Display")
        SettingsRow(KoanIcons.Contrast, "Theme", on)
        Segmented(
            listOf(ThemeMode.Light to "Light", ThemeMode.Dark to "Dark", ThemeMode.System to "Follow system"),
            ui.theme, on, ui.onTheme,
        )
        Spacer(Modifier.height(SettingsTokens.Divider * 10))
        SettingsDivider()
        SettingsRow(KoanIcons.StatusBar, "Status bar", on, subtitle = "When hidden, swipe down from the top edge to see it")
        Segmented(
            listOf(
                dev.nerzouille.koan.data.StatusBarMode.Shown to "Show",
                dev.nerzouille.koan.data.StatusBarMode.Scroll to "Hide on scroll",
            ),
            ui.statusBar, on, ui.onStatusBar,
        )
        Spacer(Modifier.height(SettingsTokens.Divider * 10))
        SettingsDivider()
        LandscapeLayoutRows(ui.landscapeLayout, on, ui.onLandscapeLayout)
        SidebarRows(ui.sidebarSide, ui.sidebarTint, on, ui.onSidebarSide, ui.onSidebarTint)
        SettingsToggleRow(
            KoanIcons.Play, "Picture-in-picture", on, checked = ui.pictureInPicture, onChange = ui.onPictureInPicture,
            subtitle = "A fullscreen video keeps playing in a small window when you leave Koan",
        )

        SettingsSection("Privacy")
        SettingsRow(
            KoanIcons.Key, "Passwords", on,
            value = ui.passwords.summaries.size.takeIf { it > 0 }?.let { "$it saved" },
            chevron = true,
            // The fingerprint or PIN first; cancelled, Settings stays as it was.
            onClick = { ui.passwords.onOpen { push(SettingsPage.Passwords) } },
        )
        SettingsDivider()
        if (ui.importer != null) {
            SettingsRow(
                KoanIcons.Download, "Import from another browser", on, subtitle = "Passwords and bookmarks",
                chevron = true, onClick = { push(SettingsPage.Import) },
            )
            SettingsDivider()
        }
        val ublock = ui.ublock
        if (ublock == null) {
            SettingsRow(KoanIcons.Shield, "uBlock Origin", on, subtitle = "Blocks ads and trackers", value = "Install", onClick = ui.onInstallUblock)
        } else {
            SettingsToggleRow(
                KoanIcons.Shield, "uBlock Origin", on, checked = ublock.enabled, onChange = ui.onUblock,
                subtitle = if (!ublock.enabled) "Off" else "%,d requests blocked this week".format(ui.ublockWeek),
            )
        }

        ui.settings?.let { PrivacySettings(it, on) }

        SettingsSection("Koan")
        SettingsRow(KoanIcons.Download, "Downloads", on, chevron = true, onClick = ui.onShowDownloads)
        SettingsDivider()
        SettingsRow(KoanIcons.Folder, "Save downloads to", on, value = ui.downloadFolder ?: "Download", chevron = true, onClick = { push(SettingsPage.DownloadFolder) })
        SettingsDivider()
        SettingsRow(KoanIcons.Info, "About Koan", on, value = ui.version, chevron = true, onClick = { push(SettingsPage.About) })

        // Dev builds only, never in a release build.
        if (dev.nerzouille.koan.ui.overview.StackLab.available) {
            SettingsSection("Debug")
            val style = dev.nerzouille.koan.ui.overview.StackLab.style.label
            SettingsRow(null, "Stack style", on, value = style, chevron = true, onClick = { push(SettingsPage.StackStyle) })
            SettingsDivider()
            val pull = dev.nerzouille.koan.ui.browser.PullLab.style.short
            SettingsRow(null, "Pull to refresh", on, value = pull, chevron = true, onClick = { push(SettingsPage.PullStyle) })
            SettingsDivider()
            SettingsToggleRow(
                null, "Status bar follows the dock", on,
                checked = dev.nerzouille.koan.ui.browser.StatusLab.followDock,
                onChange = dev.nerzouille.koan.ui.browser.StatusLab::followDock,
                subtitle = "Hide on scroll: off = back only at the top of the page",
            )
            SettingsDivider()
            val lab = dev.nerzouille.koan.ui.overview.StackLab
            SettingsToggleRow(null, "Start page after 15 s away", on, lab.shortStartPage, onChange = lab::shortStartPage)
            SettingsDivider()
            StackLandingSlider(on)
            DesignLabRows(on)
            ui.onFakeUpdate?.let { fake ->
                SettingsDivider()
                val what = "A made-up newer version: the dock's strip, the row above and the gear's dot"
                SettingsRow(null, "Show the update card", on, subtitle = what, onClick = fake)
            }
        }
    }
}

/** The Mozilla account, on a card that holds your focus (gradient outline). */
@Composable
private fun AccountCard(ui: SettingsUi, on: Boolean, onClick: () -> Unit) {
    val palette = KoanTheme.colors
    val shape = RoundedCornerShape(SettingsTokens.CardRadius)
    // The gradient means "working / active": not while sync is failing (docs/UI_SPEC.md "Brand gradient").
    val failing = ui.email != null && ui.status.label()?.second == true
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.Card)
            .then(if (failing) Modifier else Modifier.brandOutline(shape))
            .then(if (on) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(SettingsTokens.CardPadding),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(SettingsTokens.Avatar)
                    .clip(CircleShape)
                    .background(palette.Glass),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    ui.email?.firstOrNull()?.uppercase() ?: "Z",
                    color = palette.TextPrimary,
                    fontSize = SettingsTokens.AvatarTextSize,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(Modifier.width(SettingsTokens.RowGlyphGap))
            Column(Modifier.weight(1f)) {
                Text(
                    if (ui.email == null) "Connect your Zen Spaces" else "Mozilla account",
                    color = palette.TextPrimary,
                    fontSize = SettingsTokens.RowTitleSize,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    ui.email ?: "Sign in with your Mozilla account",
                    color = palette.TextSecondary,
                    fontSize = SettingsTokens.RowSubtitleSize,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(KoanIcons.ChevronRight, null, tint = palette.TextSecondary, modifier = Modifier.size(SettingsTokens.RowGlyph))
        }
        val (text, attention) = ui.status.label()?.takeIf { ui.email != null } ?: return@Column
        Spacer(Modifier.height(SettingsTokens.Divider * 12))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (ui.status == DrawerStatus.Syncing) {
                BrandSpinner(FirstRunTokens.BadgeSpinner)
                Spacer(Modifier.width(SettingsTokens.Divider * 8))
            } else if (attention) {
                Box(Modifier.size(SettingsTokens.Divider * 6).clip(CircleShape).background(palette.Attention))
                Spacer(Modifier.width(SettingsTokens.Divider * 8))
            }
            Text(text.substringBefore(" · Sync now"), color = palette.TextPrimary, fontSize = SettingsTokens.RowValueSize)
        }
    }
}

/** Where downloads go: the phone's Download folder (default) or a folder picked once. */
@Composable
private fun FolderPage(ui: SettingsUi, on: Boolean, onBack: () -> Unit) {
    SettingsPageFrame("Save downloads to", on, onBack) {
        SettingsRow(null, "Download", on, subtitle = "The phone's Download folder", onClick = ui.onDefaultDownloadFolder) {
            if (ui.downloadFolder == null) Icon(KoanIcons.Check, null, tint = KoanTheme.colors.TextPrimary, modifier = Modifier.size(SettingsTokens.RowGlyph))
        }
        SettingsDivider()
        SettingsRow(null, ui.downloadFolder ?: "Choose a folder…", on, subtitle = if (ui.downloadFolder != null) "Tap to choose another folder" else null, onClick = ui.onPickDownloadFolder) {
            if (ui.downloadFolder != null) Icon(KoanIcons.Check, null, tint = KoanTheme.colors.TextPrimary, modifier = Modifier.size(SettingsTokens.RowGlyph))
        }
    }
}

@Composable
private fun AccountPage(ui: SettingsUi, on: Boolean, onBack: () -> Unit) {
    SettingsPageFrame("Mozilla account", on, onBack) {
        SettingsRow(null, ui.email.orEmpty(), on, subtitle = ui.status.label()?.first?.substringBefore(" · Sync now"))
        SettingsDivider()
        SettingsRow(null, "Sync now", on, onClick = ui.onSyncNow)
        SettingsDivider()
        SettingsRow(null, "Sign out", on, titleColor = KoanTheme.colors.Destructive, onClick = ui.onSignOut)

        // Two-way sync (docs/SYNC_WRITE.md): off by default; any surprise turns a switch off again.
        SettingsSection("Send to your Mozilla account")
        val choice = ui.syncBack
        SettingsToggleRow(
            null, "Passwords saved on this phone", on, checked = choice.passwords, onChange = { ui.onSyncBack(choice.copy(passwords = it)) },
            subtitle = ui.syncWriteStatus["passwords"] ?: "New ones only, added to the account",
        )
        SettingsDivider()
        SettingsToggleRow(
            null, "Change and delete passwords", on, checked = ui.syncBackPasswordEdits, onChange = ui.onSyncBackPasswordEdits,
            subtitle = "Edits and deletions made here change the account too",
        )
        SettingsDivider()
        SettingsToggleRow(
            null, "History, both ways", on, checked = choice.history, onChange = { ui.onSyncBack(choice.copy(history = it)) },
            subtitle = ui.syncWriteStatus["history"] ?: "Pages visited here; pages removed here are removed there too",
        )
        SettingsRow(null, "Before the first change, Koan keeps a copy of each collection on this phone.", false)
    }
}

/** A newer Koan, until it is installed (update/UpdateReminder.kt): neutral, under the account card. */
@Composable
private fun UpdateRow(update: UpdateStatus.Available, on: Boolean, onOpenUrl: (String) -> Unit) {
    SettingsSection("Update available")
    SettingsRow(
        null, "Koan ${update.version}", on, value = "Download", chevron = true,
        onClick = { onOpenUrl(update.url) },
        leading = {
            androidx.compose.foundation.Image(
                androidx.compose.ui.res.painterResource(dev.nerzouille.koan.R.drawable.koan_icon),
                null,
                Modifier.size(SettingsTokens.RowGlyph).clip(RoundedCornerShape(dev.nerzouille.koan.ui.theme.UpdateStripTokens.MarkRadius)),
            )
        },
    )
}

/** lab/landscape: the three designs, to compare on the phone. */
@Composable
internal fun LandscapeLayoutRows(layout: LandscapeLayout, on: Boolean, onLayout: (LandscapeLayout) -> Unit) {
    val how = when (layout) {
        LandscapeLayout.RailOverview -> "All tabs open in the overview"
        LandscapeLayout.RailDrawer -> "Swipe the rail toward the page for the tab drawer"
        LandscapeLayout.Expanded -> "The sidebar opens and folds with its arrow"
    }
    SettingsRow(KoanIcons.Sidebar, "Landscape layout", on, subtitle = how)
    Segmented(LandscapeLayout.entries.map { it to it.label }, layout, on, onLayout)
    Spacer(Modifier.height(SettingsTokens.Divider * 10))
    SettingsDivider()
}

/** The landscape sidebar's side and when it takes its space's colour. */
@Composable
internal fun SidebarRows(
    side: SidebarSide,
    tint: SidebarTint,
    on: Boolean,
    onSide: (SidebarSide) -> Unit,
    onTint: (SidebarTint) -> Unit,
) {
    val how = if (side == SidebarSide.AwayFromCamera) "Changes sides when you flip the phone" else "With the phone held sideways"
    SettingsRow(KoanIcons.Sidebar, "Sidebar side", on, subtitle = how)
    Segmented(SidebarSide.entries.map { it to it.label }, side, on, onSide)
    Spacer(Modifier.height(SettingsTokens.Divider * 10))
    SettingsDivider()
    val seen = if (tint == SidebarTint.Always) "Keeps the colour of its space" else "Takes the new space's colour for a moment"
    SettingsRow(KoanIcons.Spaces, "Sidebar colour", on, subtitle = seen)
    Segmented(SidebarTint.entries.map { it to it.label }, tint, on, onTint)
    Spacer(Modifier.height(SettingsTokens.Divider * 10))
    SettingsDivider()
}
