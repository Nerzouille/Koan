package dev.nerzouille.koan.ui.overview

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.core.content.edit
import dev.nerzouille.koan.BuildConfig
import dev.nerzouille.koan.ui.theme.KoanPalette
import dev.nerzouille.koan.ui.theme.StackShadowTokens
import dev.nerzouille.koan.ui.theme.StackTokens

/** The stack's looks: Cast (owner, 2026-11-26) and Before, kept in dev builds to compare. */
enum class StackStyle(val label: String, val short: String) {
    /** The stack exactly as in beta.1: its dim, its key shadow and its contact shadow. */
    Before("Before", "Before"),

    /**
     * Light from above: each card casts a soft shadow around it and onto the card behind, has a
     * thin darker edge (its thickness) and a header a little lighter at the top.
     */
    Cast("Cast shadows", "Cast"),
}

/**
 * The stack's look: Cast in every build. Dev and debug builds (never a release build) can switch
 * to Before in Settings › Debug › Stack style, kept in the app's own preferences. In both looks
 * the cards themselves are beta.1's (same dim, same header grey). [style] is read in composition
 * or in layers: switching never recomposes a frame of the stack.
 */
object StackLab {
    /** Dev, debug and staging ("Koan Test", R8, for frame checks) builds; never a release build. */
    val available: Boolean = BuildConfig.DEBUG || BuildConfig.BUILD_TYPE == "dev" || BuildConfig.BUILD_TYPE == "staging"

    var style by mutableStateOf(StackStyle.Cast)
        private set

    /**
     * Debug: the landing spring's damping ratio (0.7–1.0), to tune by finger. A release build
     * always uses StackTokens.LAND_DAMPING.
     */
    var landDamping by mutableFloatStateOf(StackTokens.LAND_DAMPING)
        private set

    private var prefs: android.content.SharedPreferences? = null

    fun load(context: Context) {
        if (!available || prefs != null) return
        val p = context.getSharedPreferences("stack_lab", Context.MODE_PRIVATE)
        prefs = p
        style = StackStyle.entries.firstOrNull { it.name == p.getString("style", null) } ?: StackStyle.Cast
        shortStartPage = p.getBoolean("short_start_page", false)
        landDamping = p.getFloat("land_damping", StackTokens.LAND_DAMPING).coerceIn(LAND_DAMPING_MIN, 1f)
    }

    fun landDamping(ratio: Float) {
        landDamping = ratio.coerceIn(LAND_DAMPING_MIN, 1f)
        prefs?.edit { putFloat("land_damping", landDamping) }
    }

    /** Debug: the start page comes back after [SHORT_START_PAGE_MS] away instead of the setting. */
    var shortStartPage by mutableStateOf(false)
        private set

    fun shortStartPage(on: Boolean) {
        shortStartPage = on
        prefs?.edit { putBoolean("short_start_page", on) }
    }

    const val SHORT_START_PAGE_MS = 15_000L

    const val LAND_DAMPING_MIN = 0.7f

    fun select(s: StackStyle) {
        style = s
        prefs?.edit { putString("style", s.name) }
    }

    /** After StackGeometry.applyTo, for a card at depth [d]: Before's key shadow (beta.1). */
    fun adjust(layer: GraphicsLayerScope, d: Float, lift: Float, density: Float, palette: KoanPalette) = with(layer) {
        if (style != StackStyle.Before) return@with
        shadowElevation = (palette.CardElevation.value + lift * StackTokens.LiftShadow.value) * density
        // Back cards' key shadow softens with depth (beta.1).
        val key = (1f - StackShadowTokens.KEY_SHADOW_STEP * d.coerceAtLeast(0f)).coerceAtLeast(StackShadowTokens.KEY_SHADOW_MIN)
        val c = palette.CardShadowColor.copy(alpha = palette.CardShadowColor.alpha * key)
        ambientShadowColor = c
        spotShadowColor = c
    }
}

