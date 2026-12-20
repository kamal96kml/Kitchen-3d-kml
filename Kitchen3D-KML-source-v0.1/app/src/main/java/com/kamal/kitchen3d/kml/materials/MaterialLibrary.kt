package com.kamal.kitchen3d.kml.materials

import java.util.Random

enum class MatCategory(val key: String, val labelAr: String) {
    FLOOR("floor", "أرضية"),
    WALL("wall", "حائط"),
    WORKTOP("worktop", "سطح"),
    TILE("tile", "بلاط"),
    FRONT("front", "واجهات خشب"),
    COLOR("color", "ألوان")
}

enum class MatPattern(val labelAr: String) {
    WOOD("خشب"), PLANKS("باركيه"), MARBLE("رخام"), GRANITE("غرانيت"), TILE("زليج"),
    CHECKER("شطرنج"), LEAF("ورق"), STRIPES("خطوط"), DIAMOND("معين"), NOISE("حبيبات"),
    SLATTED("مخطط"), PLAIN("سادة")
}

data class MaterialDef(
    val id: String,
    val name: String,
    val category: MatCategory,
    val pattern: MatPattern,
    val hue: Float,          // 0..360
    val sat: Float,          // 0..1
    val light: Float,        // 0..1
    val roughness: Float,    // PBR roughness matching the pattern
    val seed: Long
)

/**
 * 840 procedural materials generated from deterministic seeds: the SAME library on every launch.
 *   floor 180 · wall 180 · worktop 180 · tile 100 · front 100 · color 100  = 840
 * Only the definitions are generated here (cheap). Bitmaps are rendered lazily by
 * [MaterialTextures] when a swatch / surface actually needs them.
 */
object MaterialLibrary {
    private class Recipe(
        val cat: MatCategory, val count: Int, val patterns: List<MatPattern>,
        val hue: ClosedFloatingPointRange<Float>, val sat: ClosedFloatingPointRange<Float>,
        val light: ClosedFloatingPointRange<Float>
    )

    private val recipes = listOf(
        Recipe(MatCategory.FLOOR, 180,
            listOf(MatPattern.PLANKS, MatPattern.WOOD, MatPattern.TILE, MatPattern.CHECKER, MatPattern.NOISE),
            18f..45f, 0.18f..0.55f, 0.28f..0.72f),
        Recipe(MatCategory.WALL, 180,
            listOf(MatPattern.LEAF, MatPattern.STRIPES, MatPattern.DIAMOND, MatPattern.NOISE, MatPattern.PLAIN),
            0f..360f, 0.06f..0.40f, 0.55f..0.90f),
        Recipe(MatCategory.WORKTOP, 180,
            listOf(MatPattern.MARBLE, MatPattern.GRANITE, MatPattern.WOOD, MatPattern.NOISE),
            0f..360f, 0.02f..0.45f, 0.12f..0.92f),
        Recipe(MatCategory.TILE, 100,
            listOf(MatPattern.TILE, MatPattern.CHECKER, MatPattern.DIAMOND),
            0f..360f, 0.05f..0.60f, 0.30f..0.90f),
        Recipe(MatCategory.FRONT, 100,
            listOf(MatPattern.WOOD, MatPattern.SLATTED, MatPattern.PLAIN, MatPattern.PLANKS),
            10f..50f, 0.10f..0.50f, 0.20f..0.80f),
        Recipe(MatCategory.COLOR, 100,
            listOf(MatPattern.PLAIN, MatPattern.NOISE),
            0f..360f, 0.10f..0.70f, 0.20f..0.80f)
    )

    private fun roughnessFor(p: MatPattern): Float = when (p) {
        MatPattern.MARBLE, MatPattern.TILE -> 0.25f
        MatPattern.GRANITE -> 0.35f
        MatPattern.WOOD, MatPattern.PLANKS, MatPattern.SLATTED -> 0.55f
        MatPattern.CHECKER, MatPattern.DIAMOND -> 0.45f
        MatPattern.PLAIN -> 0.5f
        else -> 0.7f
    }

    val all: List<MaterialDef> by lazy {
        val out = ArrayList<MaterialDef>(840)
        for ((ri, r) in recipes.withIndex()) {
            for (i in 0 until r.count) {
                val seed = (ri + 1) * 100_000L + i
                val rnd = Random(seed)
                fun pick(range: ClosedFloatingPointRange<Float>) =
                    range.start + rnd.nextFloat() * (range.endInclusive - range.start)
                val pattern = r.patterns[i % r.patterns.size]
                out += MaterialDef(
                    id = r.cat.key + "-" + (i + 1).toString().padStart(3, '0'),
                    name = pattern.labelAr + " " + (i + 1).toString().padStart(3, '0'),
                    category = r.cat, pattern = pattern,
                    hue = pick(r.hue), sat = pick(r.sat), light = pick(r.light),
                    roughness = roughnessFor(pattern), seed = seed
                )
            }
        }
        out
    }

    private val byId: Map<String, MaterialDef> by lazy { all.associateBy { it.id } }

    fun find(id: String): MaterialDef? = byId[id]

    /** Filter chips + search box of the material library (search lives ONLY here). */
    fun search(query: String, category: MatCategory? = null): List<MaterialDef> {
        val q = query.trim().lowercase()
        return all.filter { m ->
            (category == null || m.category == category) &&
                (q.isEmpty() || m.id.contains(q) || m.name.lowercase().contains(q) ||
                    m.pattern.labelAr.contains(q) || m.pattern.name.lowercase().contains(q) ||
                    m.category.labelAr.contains(q))
        }
    }
}
