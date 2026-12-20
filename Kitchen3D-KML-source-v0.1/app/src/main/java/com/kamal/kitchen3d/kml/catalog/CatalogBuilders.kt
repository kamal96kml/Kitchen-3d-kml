package com.kamal.kitchen3d.kml.catalog

import kotlin.math.roundToInt

/*
 * Small DSL used to declare fronts. A Seg is one horizontal band of the cabinet; `stack`
 * takes bands listed TOP -> BOTTOM (the way humans read the catalog) and converts them to
 * FrontSpec fractions with y measured from the BOTTOM of the body.
 */
internal class Seg(
    val kind: FrontKind,
    val h: Double = 1.0,
    val shelves: Int? = null,
    val hinge: Int? = null,
    val lift: Boolean = false,
    val fixed: Boolean = false,
    val cols: Int = 1
)

internal fun door(h: Double = 1.0, shelves: Int? = 1, hinge: Int = -1, cols: Int = 1) =
    Seg(FrontKind.DOOR, h, shelves, hinge, cols = cols)

internal fun drw(h: Double = 1.0, cols: Int = 1) = Seg(FrontKind.DRAWER, h, cols = cols)
internal fun opn(h: Double = 1.0, shelves: Int = 1) = Seg(FrontKind.OPEN, h, shelves)
internal fun glass(h: Double = 1.0, shelves: Int = 2, hinge: Int = -1, cols: Int = 1, lift: Boolean = false) =
    Seg(FrontKind.GLASS, h, shelves, hinge, lift = lift, cols = cols)

internal fun grid(
    h: Double = 1.0, shelves: Int = 2, hinge: Int = -1, cols: Int = 1,
    lift: Boolean = false, fixed: Boolean = false
) = Seg(FrontKind.GRID, h, shelves, hinge, lift = lift, fixed = fixed, cols = cols)

internal fun flap(h: Double = 1.0, cols: Int = 1) = Seg(FrontKind.FLAP, h, null, null, lift = true, cols = cols)
internal fun fixedPanel(h: Double = 1.0) = Seg(FrontKind.FIXED, h, fixed = true)
internal fun oven(h: Double) = Seg(FrontKind.OVEN, h)
internal fun mic(h: Double) = Seg(FrontKind.MICROWAVE, h)

private fun defaultHandle(s: Seg): HandlePos = when {
    s.fixed -> HandlePos.NONE
    s.kind == FrontKind.DOOR || s.kind == FrontKind.GLASS || s.kind == FrontKind.GRID ->
        if (s.lift) HandlePos.TOP else HandlePos.SIDE
    s.kind == FrontKind.DRAWER || s.kind == FrontKind.FLAP || s.kind == FrontKind.OVEN -> HandlePos.TOP
    else -> HandlePos.NONE               // open / microwave / fixed panel
}

internal fun stack(vararg segs: Seg): List<FrontSpec> {
    val total = segs.sumOf { it.h }
    var top = 1.0
    val out = ArrayList<FrontSpec>()
    for (s in segs) {
        val fh = s.h / total
        val y = top - fh
        val fw = 1.0 / s.cols
        for (c in 0 until s.cols) {
            // Side-by-side doors form a French pair: left leaf hinged left, right leaf hinged right.
            val hinge: Int? = when {
                s.hinge == null -> null
                s.cols == 2 -> if (c == 0) -1 else 1
                else -> s.hinge
            }
            out += FrontSpec(
                kind = s.kind, x = c * fw, y = y, w = fw, h = fh,
                shelves = s.shelves, handle = defaultHandle(s), hinge = hinge,
                lift = s.lift, fixed = s.fixed
            )
        }
        top = y
    }
    return out
}

internal fun codeOf(prefix: String, w: Int, n: Int): String = "$prefix$w-" + n.toString().padStart(2, '0')
internal fun keyOf(cat: String, n: Int): String = cat + "-" + n.toString().padStart(2, '0')

/** Corner price formula from the spec: round((1100 + w*13 + fronts*160) * (glassy?1.18:1) / 10) * 10. */
fun cornerPrice(w: Double, fronts: List<FrontSpec>): Int {
    val glassy = fronts.any { it.kind == FrontKind.GLASS || it.kind == FrontKind.GRID }
    val raw = (1100 + w * 13 + fronts.size * 160) * (if (glassy) 1.18 else 1.0)
    return (raw / 10.0).roundToInt() * 10
}

/** Blind corner front split: blind fixed panel 0.47 | filler 0.06 | door 0.47 (blind sits at the corner side). */
internal fun blindFronts(doorHinge: Int, shelves: Int = 2): List<FrontSpec> = listOf(
    FrontSpec(FrontKind.FIXED, 0.0, 0.0, 0.47, 1.0, handle = HandlePos.NONE, fixed = true),
    FrontSpec(FrontKind.FIXED, 0.47, 0.0, 0.06, 1.0, handle = HandlePos.NONE, fixed = true),
    FrontSpec(FrontKind.DOOR, 0.53, 0.0, 0.47, 1.0, shelves = shelves, handle = HandlePos.SIDE, hinge = doorHinge)
)
