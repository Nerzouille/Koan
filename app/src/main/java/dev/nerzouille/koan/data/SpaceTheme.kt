package dev.nerzouille.koan.data

import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * A space theme in Zen's own shape (`space.data.theme`, what Zen syncs; reference/Z-Sync SPEC
 * §3.2, Zen's ZenGradientGenerator.mjs `getTheme`). The phone only picks one of Zen's presets
 * ([ZenPresets], [of]); it's stored as JSON in [SpaceEntity.theme] so a later write-back sends it
 * as it is. A Zen space's theme is Zen's own synced JSON, never rebuilt here.
 */
data class SpaceTheme(
    val dots: List<Dot>,
    /** Zen's `useAlgo` after a preset: "floating" (one point) or "analogous" (three). */
    val algorithm: String,
    /** "explicit-lightness", or "explicit-black-white" for the grey presets. */
    val type: String,
    val lightness: Int,
    val opacity: Double = DEFAULT_OPACITY,
    val texture: Double = 0.0,
    val textureType: String = DEFAULT_TEXTURE,
) {
    /** One colour point: [x], [y] on Zen's picker canvas (px), [rgb] what Zen stores in `c`. */
    data class Dot(val x: Int, val y: Int, val rgb: Int)

    /** The gradient as Room's `gradientColors` (ARGB longs, primary first). */
    val colors: List<Long> get() = dots.map { it.rgb.toLong() or OPAQUE }

    fun toJson(): String {
        val dotsJson = JSONArray()
        dots.forEachIndexed { i, d ->
            dotsJson.put(
                JSONObject()
                    .put("c", JSONArray(listOf(d.rgb shr RED and CHANNEL, d.rgb shr GREEN and CHANNEL, d.rgb and CHANNEL)))
                    .put("isCustom", false)
                    .put("algorithm", algorithm)
                    .put("isPrimary", i == 0)
                    .put("lightness", lightness)
                    .put("position", JSONObject().put("x", d.x).put("y", d.y))
                    .put("type", type),
            )
        }
        return JSONObject()
            .put("type", "gradient")
            .put("gradientColors", dotsJson)
            .put("opacity", opacity)
            .put("texture", texture)
            .put("textureType", textureType)
            .toString()
    }

    companion object {
        /** Zen's defaults for a theme (`getTheme`) and for its lightness before any preset. */
        const val DEFAULT_OPACITY = 0.5
        const val DEFAULT_TEXTURE = "grain"
        const val DEFAULT_LIGHTNESS = 50

        /** Zen's picker canvas (its dot pad) is this many px square; points turn around its middle. */
        const val CANVAS = 342

        /** The analogous harmony: the two extra points sit this many degrees either side of the primary. */
        private val ANALOGOUS = listOf(50.0, 310.0)

        /**
         * The theme Zen saves when [preset] is clicked (`initPredefinedColors` +
         * `calculateCompliments`): the primary at the preset's position with its exact colour, the
         * analogous points at the same distance from the middle, ±50°.
         */
        fun of(preset: ZenPreset): SpaceTheme {
            val centre = CANVAS / 2.0
            val angle = atan2(preset.y - centre, preset.x - centre) * DEGREES
            val distance = minOf(hypot(preset.x - centre, preset.y - centre), centre)
            val others = if (preset.algorithm == ZenPreset.Algorithm.ANALOGOUS) ANALOGOUS else emptyList()
            val dots = listOf(Dot(preset.x, preset.y, preset.rgbs[0])) + others.mapIndexed { i, offset ->
                val rad = (angle + offset) / DEGREES
                Dot((centre + distance * cos(rad)).roundToInt(), (centre + distance * sin(rad)).roundToInt(), preset.rgbs[i + 1])
            }
            return SpaceTheme(
                dots = dots,
                algorithm = if (preset.algorithm == ZenPreset.Algorithm.ANALOGOUS) "analogous" else "floating",
                type = if (preset.blackWhite) "explicit-black-white" else "explicit-lightness",
                lightness = preset.lightness ?: DEFAULT_LIGHTNESS,
            )
        }

        private const val OPAQUE = 0xFF000000L
        private const val RED = 16
        private const val GREEN = 8
        private const val CHANNEL = 0xFF
        private const val DEGREES = 180 / PI
    }
}
