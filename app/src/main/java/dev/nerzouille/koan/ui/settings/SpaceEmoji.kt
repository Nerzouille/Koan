package dev.nerzouille.koan.ui.settings

import android.content.Context
import android.graphics.Paint
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
import androidx.emoji2.text.EmojiCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.emoji2.emojipicker.R as PickerR

/**
 * The emoji the space sheet offers, by category: emoji2-emojipicker's bundled Unicode lists
 * (res/raw/emoji_category_*.csv, one emoji per line, its skin-tone variants after commas), drawn
 * through EmojiCompat like every Compose text. Only those this phone can draw are kept.
 */
object SpaceEmoji {
    data class Category(val id: String, val label: String, val res: Int)

    val categories = listOf(
        Category("smileys", "Smileys", PickerR.raw.emoji_category_emotions),
        Category("people", "People", PickerR.raw.emoji_category_people),
        Category("nature", "Nature", PickerR.raw.emoji_category_animals_nature),
        Category("food", "Food", PickerR.raw.emoji_category_food_drink),
        Category("travel", "Travel", PickerR.raw.emoji_category_travel_places),
        Category("activities", "Activities", PickerR.raw.emoji_category_activity),
        Category("objects", "Objects", PickerR.raw.emoji_category_objects),
        Category("symbols", "Symbols", PickerR.raw.emoji_category_symbols),
        Category("flags", "Flags", PickerR.raw.emoji_category_flags),
    )

    /** One file's emoji: the first of each line (its base form), blank lines skipped. */
    fun parse(text: String): List<String> =
        text.lineSequence().map { it.substringBefore(',').trim() }.filter { it.isNotEmpty() }.toList()

    /** The last [load], kept for the process: the sheet opens with its emoji already there. */
    @Volatile
    var latest: Map<String, List<String>>? = null
        private set

    /** [latest] once read with EmojiCompat ready: final, never read again. */
    @Volatile
    private var loaded: Map<String, List<String>>? = null

    /** Every category's drawable emoji, by id (read off the main thread, once EmojiCompat is ready: then kept). */
    suspend fun load(context: Context): Map<String, List<String>> = loaded ?: withContext(Dispatchers.IO) {
        val paint = Paint()
        val compat = if (EmojiCompat.isConfigured()) EmojiCompat.get() else null
        val viaCompat = compat?.loadState == EmojiCompat.LOAD_STATE_SUCCEEDED
        fun drawable(e: String) =
            paint.hasGlyph(e) || (viaCompat && compat.getEmojiMatch(e, Int.MAX_VALUE) == EmojiCompat.EMOJI_SUPPORTED)
        val lists = categories.associate { c ->
            val text = context.resources.openRawResource(c.res).bufferedReader().use { it.readText() }
            c.id to parse(text).filter(::drawable)
        }
        // Before EmojiCompat has its font, newer emoji look undrawable: read them again next time.
        latest = lists
        if (compat == null || viaCompat) loaded = lists
        lists
    }
}

/** [SpaceEmoji.load]: what was read before at once, else empty until it's read. */
@Composable
fun rememberSpaceEmoji(): State<Map<String, List<String>>> {
    val context = LocalContext.current
    return produceState(SpaceEmoji.latest.orEmpty(), context) { value = SpaceEmoji.load(context) }
}
