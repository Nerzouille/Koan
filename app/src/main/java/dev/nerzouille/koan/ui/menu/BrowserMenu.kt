package dev.nerzouille.koan.ui.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import dev.nerzouille.koan.engine.AppTarget
import dev.nerzouille.koan.search.EngineDraft
import dev.nerzouille.koan.search.displayHost
import dev.nerzouille.koan.ui.bar.PageInfo
import dev.nerzouille.koan.ui.icons.KoanIcons
import dev.nerzouille.koan.ui.kit.KoanIconButton
import dev.nerzouille.koan.ui.kit.KoanToggle
import dev.nerzouille.koan.ui.sheet.RowChevron
import dev.nerzouille.koan.ui.sheet.RowValue
import dev.nerzouille.koan.ui.sheet.SheetDivider
import dev.nerzouille.koan.ui.sheet.SheetGroup
import dev.nerzouille.koan.ui.sheet.SheetPageScope
import dev.nerzouille.koan.ui.sheet.SheetRow
import dev.nerzouille.koan.ui.sheet.SheetTile
import dev.nerzouille.koan.ui.sheet.SheetTiles
import dev.nerzouille.koan.ui.sheet.SheetToggleRow
import dev.nerzouille.koan.ui.theme.BarTokens
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.SheetTokens

/** The pages of the ⋯ menu sheet. */
sealed interface MenuPage {
    data object Root : MenuPage
    data object SiteSettings : MenuPage
    data object UBlock : MenuPage
    data object Translate : MenuPage
}

/** What "Add to Essentials" can do for the current tab. */
enum class EssentialsAction { Add, Remove, FromZen, None }

/** The current page as the menu shows it. */
@Immutable
data class MenuState(
    val bookmarked: Boolean = false,
    val readerAvailable: Boolean = false,
    val readerActive: Boolean = false,
    val essentials: EssentialsAction = EssentialsAction.None,
    val activeDownloads: Int = 0,
    val secure: Boolean = false,
    val ublock: UBlockUi? = null,
    /** A search engine the page declares and Koan doesn't have yet ("Add this search engine"). */
    val searchEngine: EngineDraft? = null,
    /** An installed app that opens this page's site (YouTube for youtube.com): "Open in YouTube". */
    val openInApp: AppTarget? = null,
    /** "Translate page" / "Show original"; null on a page Gecko can't translate (or no page). */
    val translate: String? = null,
    /** A private tab: no Essentials row; the site's Protections switch instead. */
    val private: Boolean = false,
    /** Private tabs: tracking protection on for this site (false = the owner turned it off here); null = not known yet. */
    val protections: Boolean? = null,
)

/** What the menu's root page does. Rows without an action yet show as "Soon". */
@Immutable
class MenuActions(
    val back: () -> Unit,
    val forward: () -> Unit,
    val reload: () -> Unit,
    val stop: () -> Unit,
    val editAddress: () -> Unit,
    val copyLink: () -> Unit,
    val newTab: () -> Unit,
    val bookmark: () -> Unit,
    val share: () -> Unit,
    val find: () -> Unit,
    val desktopSite: (Boolean) -> Unit,
    val reader: () -> Unit,
    val essentials: () -> Unit,
    val settings: () -> Unit,
    val downloads: () -> Unit,
    val history: () -> Unit,
    val siteSettings: () -> Unit,
    val ublockToggle: (Boolean) -> Unit,
    val ublockOpen: () -> Unit,
    val ublockInstall: () -> Unit,
    val addSearchEngine: () -> Unit,
    val openInApp: () -> Unit = {},
    val translate: () -> Unit = {},
    val protections: (Boolean) -> Unit = {},
    /** "Tabs overview", where the screen has no tab counter for it (landscape); null = no row. */
    val overview: (() -> Unit)? = null,
)

/**
 * The menu's root page (design 7k compact / 7l full): the page's navigation row, quick actions,
 * the page rows, and the content blocker's card at the bottom (peeking in compact).
 */
@Composable
fun MenuRoot(page: PageInfo, state: MenuState, actions: MenuActions, scope: SheetPageScope) {
    val on = scope.interactive
    val hasPage = page.url.isNotEmpty()
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = SheetTokens.Padding)
            .padding(bottom = SheetTokens.Padding),
        verticalArrangement = Arrangement.spacedBy(SheetTokens.Gap),
    ) {
        NavRow(page, actions, on)
        SheetTiles {
            SheetTile(KoanIcons.Plus, "New tab", on, onClick = actions.newTab)
            SheetTile(
                if (state.bookmarked) KoanIcons.StarFilled else KoanIcons.Star,
                if (state.bookmarked) "Bookmarked" else "Bookmark",
                on, enabled = hasPage, onClick = actions.bookmark,
            )
            SheetTile(KoanIcons.Share, "Share", on, enabled = hasPage, onClick = actions.share)
            SheetTile(KoanIcons.Search, "Find", on, enabled = hasPage, onClick = actions.find)
        }
        actions.overview?.let { open -> SheetGroup { SheetRow(KoanIcons.Spaces, "Tabs overview", on, onClick = open) } }
        state.openInApp?.let { app -> OpenInAppRow(app, on, actions.openInApp) }
        // Order (owner, 2026-12-09): what's used daily first, so History shows without a scroll.
        // The page: Translate, Desktop site, Reader view (only when the page has one).
        SheetGroup {
            state.translate?.let { label ->
                SheetRow(KoanIcons.Translate, label, on, onClick = actions.translate) { RowChevron() }
                SheetDivider()
            }
            SheetToggleRow(KoanIcons.Desktop, "Desktop site", on, checked = page.desktopSite, onChange = actions.desktopSite)
            if (state.readerAvailable || state.readerActive) {
                SheetDivider()
                SheetRow(
                    KoanIcons.Reader, if (state.readerActive) "Leave reader view" else "Reader view", on,
                    onClick = actions.reader,
                ) { if (state.readerActive) RowValue("On") }
            }
            if (state.private) {
                SheetDivider()
                ProtectionsRow(state, hasPage, on, actions)
            }
        }
        // Koan's lists, then what this page can add.
        SheetGroup {
            SheetRow(KoanIcons.History, "History", on, onClick = actions.history) { RowChevron() }
            SheetDivider()
            SheetRow(KoanIcons.Download, "Downloads", on, onClick = actions.downloads) {
                if (state.activeDownloads > 0) RowValue("${state.activeDownloads} active") else RowChevron()
            }
            if (!state.private) {
                SheetDivider()
                when (state.essentials) {
                    EssentialsAction.Add -> SheetRow(KoanIcons.Essentials, "Add to Essentials", on, onClick = actions.essentials)
                    EssentialsAction.Remove -> SheetRow(KoanIcons.Essentials, "Remove from Essentials", on, onClick = actions.essentials)
                    EssentialsAction.FromZen -> SheetRow(KoanIcons.Essentials, "In Essentials", on) { RowValue("From Zen") }
                    EssentialsAction.None -> SheetRow(KoanIcons.Essentials, "Add to Essentials", on) { RowValue("No page") }
                }
            }
            if (state.searchEngine != null) {
                SheetDivider()
                SheetRow(KoanIcons.Search, "Add this search engine", on, subtitle = state.searchEngine.name, onClick = actions.addSearchEngine) { RowChevron() }
            }
        }
        // At the bottom: the content blocker, the site's settings (with its security), Settings.
        SheetGroup {
            UBlockRow(state.ublock, on, actions.ublockToggle, actions.ublockOpen, actions.ublockInstall)
            SheetDivider()
            SheetRow(
                KoanIcons.Lock, "Site settings", on,
                subtitle = if (!hasPage) null else if (state.secure) "Secure" else "Not secure",
                onClick = if (hasPage) actions.siteSettings else null,
            ) { if (hasPage) RowChevron() }
            SheetDivider()
            SheetRow(KoanIcons.Settings, "Settings", on, onClick = actions.settings) { RowChevron() }
        }
    }
}

/**
 * Private tabs: tracking protection (and what follows it: fingerprinting protection, link
 * cleaning) can be turned off for a site that breaks; kept until Private ends.
 */
@Composable
private fun ProtectionsRow(state: MenuState, hasPage: Boolean, on: Boolean, actions: MenuActions) {
    val protected = state.protections != false
    SheetRow(
        KoanIcons.Shield, "Protections", on,
        subtitle = if (!hasPage) null else if (protected) "Trackers blocked" else "Off for this site",
        onClick = if (hasPage && state.protections != null) ({ actions.protections(!protected) }) else null,
    ) { if (hasPage) KoanToggle(checked = protected, onCheckedChange = if (on && state.protections != null) actions.protections else null) }
}

/** back · forward · the page's address · copy link · reload/stop. Tap the address to edit it. */
@Composable
private fun NavRow(page: PageInfo, actions: MenuActions, on: Boolean) {
    val palette = KoanTheme.colors
    val host = displayHost(page.url)
    Row(
        Modifier
            .fillMaxWidth()
            .height(SheetTokens.NavRowHeight),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NavIcon(KoanIcons.Back, "Back", page.canGoBack, on, actions.back)
        NavIcon(KoanIcons.Forward, "Forward", page.canGoForward, on, actions.forward)
        Row(
            Modifier
                .weight(1f)
                .height(SheetTokens.NavFieldHeight)
                .clip(CircleShape)
                .background(palette.BarField)
                .then(if (on) Modifier.clickable(onClick = actions.editAddress) else Modifier)
                .padding(horizontal = SheetTokens.RowPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (page.url.startsWith("https://")) {
                Icon(KoanIcons.Lock, null, tint = palette.TextSecondary, modifier = Modifier.size(SheetTokens.NavLockGlyph))
                Spacer(Modifier.width(SheetTokens.TileLabelGap * 2))
            }
            Text(
                host.ifEmpty { "New tab" },
                color = if (host.isEmpty()) palette.FieldHint else palette.TextPrimary,
                fontSize = SheetTokens.NavFieldTextSize,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        NavIcon(KoanIcons.Link, "Copy link", page.url.isNotEmpty(), on, actions.copyLink)
        if (page.loading) {
            NavIcon(KoanIcons.Close, "Stop loading", true, on, actions.stop)
        } else {
            NavIcon(KoanIcons.Reload, "Reload", page.url.isNotEmpty(), on, actions.reload)
        }
    }
}

@Composable
private fun NavIcon(icon: ImageVector, label: String, enabled: Boolean, interactive: Boolean, onClick: () -> Unit) {
    KoanIconButton(
        icon, onClick, BarTokens.IconTouch, BarTokens.Icon, KoanTheme.colors.Icon,
        enabled = enabled, interactive = interactive, disabledTint = KoanTheme.colors.TextDisabled, contentDescription = label,
    )
}

/** "Open in YouTube": the app's own icon and name, on its own group above the page rows. */
@Composable
private fun OpenInAppRow(app: AppTarget, on: Boolean, onClick: () -> Unit) {
    val palette = KoanTheme.colors
    SheetGroup {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = SheetTokens.RowHeight)
                .then(if (on) Modifier.clickable(onClick = onClick) else Modifier)
                .padding(horizontal = SheetTokens.RowPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppIcon(app.icon, SheetTokens.RowIconBox)
            Spacer(Modifier.width(SheetTokens.RowPadding))
            Text("Open in ${app.label}", color = palette.TextPrimary, fontSize = SheetTokens.RowTitleSize, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            RowChevron()
        }
    }
}
