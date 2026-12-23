package dev.nerzouille.koan.data

import dev.nerzouille.koan.data.ZenPreset.Algorithm.ANALOGOUS
import dev.nerzouille.koan.data.ZenPreset.Algorithm.FLOAT

/**
 * One of Zen's preset themes, as its theme picker lists them (Zen's theme-picker.inc boxes:
 * `data-position`, `data-lightness`, `data-algo`, `data-type`, and the colours it shows). [rgbs]:
 * 0xRRGGBB, the primary first (one for "float", three for "analogous").
 */
data class ZenPreset(val x: Int, val y: Int, val lightness: Int?, val algorithm: Algorithm, val blackWhite: Boolean, val rgbs: List<Int>) {
    enum class Algorithm { FLOAT, ANALOGOUS }
}

/** Zen's 63 presets in its picker's order (bright, pastel, dark: single then analogous; then greys). */
@Suppress("MagicNumber", "LargeClass")
object ZenPresets {
    val all: List<ZenPreset> = listOf(
        ZenPreset(330, 248, 95, FLOAT, blackWhite = false, listOf(0xF2EAE4)),
        ZenPreset(282, 127, 95, FLOAT, blackWhite = false, listOf(0xF29BBB)),
        ZenPreset(255, 75, 65, FLOAT, blackWhite = false, listOf(0xA6729D)),
        ZenPreset(244, 165, 95, FLOAT, blackWhite = false, listOf(0xF25E6B)),
        ZenPreset(234, 190, 100, FLOAT, blackWhite = false, listOf(0xFF8558)),
        ZenPreset(217, 220, 97, FLOAT, blackWhite = false, listOf(0xF8D558)),
        ZenPreset(135, 191, 91, FLOAT, blackWhite = false, listOf(0x34E895)),
        ZenPreset(84, 145, 85, FLOAT, blackWhite = false, listOf(0x6CBAD9)),
        ZenPreset(99, 54, 54, FLOAT, blackWhite = false, listOf(0x666789)),
        ZenPreset(330, 248, 95, ANALOGOUS, blackWhite = false, listOf(0xF2EAE4, 0xEEF2E4, 0xF2E4EA)),
        ZenPreset(282, 127, 95, ANALOGOUS, blackWhite = false, listOf(0xF29BBB, 0xF2C49B, 0xE09BF2)),
        ZenPreset(255, 75, 65, ANALOGOUS, blackWhite = false, listOf(0xA6729D, 0xA67272, 0x8472A6)),
        ZenPreset(244, 165, 95, ANALOGOUS, blackWhite = false, listOf(0xF25E6B, 0xF2CC5E, 0xF25EE6)),
        ZenPreset(234, 190, 100, ANALOGOUS, blackWhite = false, listOf(0xFF8558, 0xEEFF58, 0xFF58B6)),
        ZenPreset(217, 220, 97, ANALOGOUS, blackWhite = false, listOf(0xF8D558, 0x96F858, 0xF85860)),
        ZenPreset(135, 191, 91, ANALOGOUS, blackWhite = false, listOf(0x34E895, 0x34A5E8, 0x69E834)),
        ZenPreset(84, 145, 85, ANALOGOUS, blackWhite = false, listOf(0x6CBAD9, 0x796CD9, 0x6CD99D)),
        ZenPreset(99, 54, 54, ANALOGOUS, blackWhite = false, listOf(0x666789, 0x826689, 0x668489)),
        ZenPreset(349, 219, 100, FLOAT, blackWhite = false, listOf(0xFEFBFA)),
        ZenPreset(323, 94, 100, FLOAT, blackWhite = false, listOf(0xFFE9F3)),
        ZenPreset(274, 47, 95, FLOAT, blackWhite = false, listOf(0xF1D1EC)),
        ZenPreset(319, 154, 100, FLOAT, blackWhite = false, listOf(0xFFCBD1)),
        ZenPreset(319, 219, 100, FLOAT, blackWhite = false, listOf(0xFFE0D3)),
        ZenPreset(288, 292, 100, FLOAT, blackWhite = false, listOf(0xFFF9E5)),
        ZenPreset(38, 265, 99, FLOAT, blackWhite = false, listOf(0xDEFDEB)),
        ZenPreset(17, 125, 99, FLOAT, blackWhite = false, listOf(0xDCF3FC)),
        ZenPreset(88, 36, 90, FLOAT, blackWhite = false, listOf(0xC5C6E5)),
        ZenPreset(349, 219, 100, ANALOGOUS, blackWhite = false, listOf(0xFEFBFA, 0xFEFEFA, 0xFEFAFC)),
        ZenPreset(323, 94, 100, ANALOGOUS, blackWhite = false, listOf(0xFFE9F3, 0xFFF1E9, 0xF9E9FF)),
        ZenPreset(274, 47, 95, ANALOGOUS, blackWhite = false, listOf(0xF1D1EC, 0xF1D1D1, 0xDBD1F1)),
        ZenPreset(319, 154, 100, ANALOGOUS, blackWhite = false, listOf(0xFFCBD1, 0xFFF0CB, 0xFFCBFC)),
        ZenPreset(319, 219, 100, ANALOGOUS, blackWhite = false, listOf(0xFFE0D3, 0xF9FFD3, 0xFFD3EB)),
        ZenPreset(288, 292, 100, ANALOGOUS, blackWhite = false, listOf(0xFFF9E5, 0xEFFFE5, 0xFFE5E7)),
        ZenPreset(38, 265, 99, ANALOGOUS, blackWhite = false, listOf(0xDEFDEB, 0xDEF5FD, 0xEBFDDE)),
        ZenPreset(17, 125, 99, ANALOGOUS, blackWhite = false, listOf(0xDCF3FC, 0xE0DCFC, 0xDCFCEA)),
        ZenPreset(88, 36, 90, ANALOGOUS, blackWhite = false, listOf(0xC5C6E5, 0xDFC5E5, 0xC5E1E5)),
        ZenPreset(188, 53, 35, FLOAT, blackWhite = false, listOf(0x4E3A5A)),
        ZenPreset(244, 111, 41, FLOAT, blackWhite = false, listOf(0x693558)),
        ZenPreset(255, 170, 56, FLOAT, blackWhite = false, listOf(0x8F4042)),
        ZenPreset(233, 199, 69, FLOAT, blackWhite = false, listOf(0xB16D40)),
        ZenPreset(232, 226, 84, FLOAT, blackWhite = false, listOf(0xD7B35D)),
        ZenPreset(250, 299, 80, FLOAT, blackWhite = false, listOf(0xCDCCA4)),
        ZenPreset(85, 275, 66, FLOAT, blackWhite = false, listOf(0x7AA982)),
        ZenPreset(112, 197, 38, FLOAT, blackWhite = false, listOf(0x226149)),
        ZenPreset(117, 136, 42, FLOAT, blackWhite = false, listOf(0x26456B)),
        ZenPreset(188, 53, 35, ANALOGOUS, blackWhite = false, listOf(0x4E3A5A, 0x5A3A4B, 0x3A415A)),
        ZenPreset(244, 111, 41, ANALOGOUS, blackWhite = false, listOf(0x693558, 0x693D35, 0x4F3569)),
        ZenPreset(255, 170, 56, ANALOGOUS, blackWhite = false, listOf(0x8F4042, 0x8F8040, 0x8F4084)),
        ZenPreset(233, 199, 69, ANALOGOUS, blackWhite = false, listOf(0xB16D40, 0x97B140, 0xB14071)),
        ZenPreset(232, 226, 84, ANALOGOUS, blackWhite = false, listOf(0xD7B35D, 0x95D75D, 0xD75D6D)),
        ZenPreset(250, 299, 80, ANALOGOUS, blackWhite = false, listOf(0xCDCCA4, 0xACCDA4, 0xCDAAA4)),
        ZenPreset(85, 275, 66, ANALOGOUS, blackWhite = false, listOf(0x7AA982, 0x7AA9A9, 0x99A97A)),
        ZenPreset(112, 197, 38, ANALOGOUS, blackWhite = false, listOf(0x226149, 0x224461, 0x2F6122)),
        ZenPreset(117, 136, 42, ANALOGOUS, blackWhite = false, listOf(0x26456B, 0x40266B, 0x266B57)),
        ZenPreset(340, 180, null, FLOAT, blackWhite = true, listOf(0xE0E0E0)),
        ZenPreset(337, 180, null, FLOAT, blackWhite = true, listOf(0xE0E0E0)),
        ZenPreset(315, 180, null, FLOAT, blackWhite = true, listOf(0xC0C0C0)),
        ZenPreset(292, 180, null, FLOAT, blackWhite = true, listOf(0xA0A0A0)),
        ZenPreset(270, 180, null, FLOAT, blackWhite = true, listOf(0x808080)),
        ZenPreset(247, 180, null, FLOAT, blackWhite = true, listOf(0x606060)),
        ZenPreset(225, 180, null, FLOAT, blackWhite = true, listOf(0x404040)),
        ZenPreset(202, 180, null, FLOAT, blackWhite = true, listOf(0x202020)),
        ZenPreset(180, 180, null, FLOAT, blackWhite = true, listOf(0x000000)),
    )
}
