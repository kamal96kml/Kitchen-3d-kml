package com.kamal.kitchen3d.kml.quote

import com.kamal.kitchen3d.kml.catalog.CatalogItem
import com.kamal.kitchen3d.kml.catalog.Category
import com.kamal.kitchen3d.kml.catalog.Shape
import com.kamal.kitchen3d.kml.catalog.cornerPrice
import com.kamal.kitchen3d.kml.catalog.catalogOf
import com.kamal.kitchen3d.kml.data.Design
import com.kamal.kitchen3d.kml.data.HandleStyle
import com.kamal.kitchen3d.kml.data.Placed
import com.kamal.kitchen3d.kml.data.priceKey
import kotlin.math.roundToInt

data class QuoteLine(
    val key: String,          // type@width, or "worktop" / "gola"
    val code: String,
    val label: String,
    val qty: Int,
    val unitPrice: Int,
    val total: Int,
    val unitLabel: String = "وحدة"   // shown in the PDF "unit" column
)

data class Quote(
    val lines: List<QuoteLine>,   // sorted by total, descending
    val ht: Int,
    val tva: Int,
    val ttc: Int,
    val worktopMeters: Double,
    val golaMeters: Double
)

/**
 * Quote engine (MAD). Formulas, exactly as specified:
 *  - unit price scales linearly with width, rounded to the nearest 10 MAD
 *    (corners use the corner price formula at the actual width);
 *  - priceOverrides["type@width"] win over the computed price;
 *  - worktop priced per linear metre (worktopPricePerM) over the total worktop run length;
 *  - Gola priced per linear metre when the Gola handle style is selected;
 *  - lines grouped by type + width, sorted by total descending;
 *  - HT, TVA 20% (toggle), TTC.
 */
object QuoteEngine {
    const val TVA_RATE = 0.20

    fun roundTo10(v: Double): Int = (v / 10.0).roundToInt() * 10

    fun unitPrice(p: Placed, d: Design): Int {
        d.priceOverrides[priceKey(p.type, p.w)]?.let { return it }
        val c = catalogOf(p.type)
        return if (c.cat == Category.CORNER) cornerPrice(p.w, c.fronts)
        else roundTo10(c.price * p.w / c.w)
    }

    /** Length (cm) of worktop a unit contributes to the continuous run. */
    fun worktopLengthCm(p: Placed, c: CatalogItem): Double {
        if (!c.worktop) return 0.0
        val depth = p.d ?: c.d
        return when (c.shape) {
            // L / diagonal corners add their second leg (minus the overlap with the first).
            // Run length = back-wall leg (w) + the part of the side leg beyond the first (d - leg).
            Shape.CORNER_L, Shape.CORNER_DIAG -> p.w + (depth - (c.leg ?: depth)).coerceAtLeast(0.0)
            else -> p.w
        }
    }

    /** Gola channel length (cm): top edge of base units with fronts; bottom edge of wall/tall units. */
    fun golaLengthCm(p: Placed, c: CatalogItem): Double {
        if (c.fronts.isEmpty()) return 0.0
        return when (c.cat) {
            Category.BASE, Category.WALL, Category.TALL, Category.CORNER -> p.w
            else -> 0.0
        }
    }

    fun compute(d: Design): Quote {
        val groups = LinkedHashMap<String, MutableList<Placed>>()
        for (p in d.items) groups.getOrPut(priceKey(p.type, p.w)) { mutableListOf() } += p

        val lines = ArrayList<QuoteLine>()
        for ((key, list) in groups) {
            val first = list[0]
            val c = catalogOf(first.type)
            val unit = unitPrice(first, d)
            lines += QuoteLine(key, c.code, c.name, list.size, unit, unit * list.size)
        }

        var worktopCm = 0.0
        var golaCm = 0.0
        for (p in d.items) {
            val c = catalogOf(p.type)
            worktopCm += worktopLengthCm(p, c)
            golaCm += golaLengthCm(p, c)
        }
        val worktopM = worktopCm / 100.0
        if (worktopM > 0) {
            val total = (worktopM * d.worktopPricePerM).roundToInt()
            lines += QuoteLine("worktop", "WT", "سطح العمل", 1, total, total, "م.ط")
        }
        val golaM = if (d.handleStyle == HandleStyle.GOLA) golaCm / 100.0 else 0.0
        if (golaM > 0) {
            val total = (golaM * d.golaPricePerM).roundToInt()
            lines += QuoteLine("gola", "GOLA", "Gola", 1, total, total, "م.ط")
        }
        // Stable sort: descending by total, ties keep insertion order.
        val sorted = lines.sortedByDescending { it.total }
        val ht = sorted.sumOf { it.total }
        val tva = if (d.tva) (ht * TVA_RATE).roundToInt() else 0
        return Quote(sorted, ht, tva, ht + tva, worktopM, golaM)
    }
}
