package com.kamal.kitchen3d.kml.quote

import com.kamal.kitchen3d.kml.catalog.CatalogItem
import com.kamal.kitchen3d.kml.catalog.Category
import com.kamal.kitchen3d.kml.catalog.FrontKind
import com.kamal.kitchen3d.kml.catalog.catalogOf
import com.kamal.kitchen3d.kml.data.Design
import com.kamal.kitchen3d.kml.data.HandleStyle
import com.kamal.kitchen3d.kml.data.Placed
import kotlin.math.ceil
import kotlin.math.roundToInt

data class CutSummary(
    val cabinets: Int,
    val fronts: Int,
    val shelves: Int,
    val areaM2: Double,       // total board area
    val boards: Int,          // 244 x 122 boards incl. 15% waste
    val edgeBandM: Double,
    val golaM: Double
)

/** One buildable panel. Dimensions are in millimetres. */
data class CutPanel(
    val unitCode: String,
    val part: String,
    val lengthMm: Int,
    val widthMm: Int,
    val thicknessMm: Int,
    val qty: Int,
    val material: String
)

/**
 * Cut-list engine.
 * Summary formula (cm): bodyH = h - 14 for base units and short (85H) base corners, else h;
 * per cabinet area = 2*bodyH*d (sides) + 2*w*d (bottom + top) + shelves*w*(d-4)
 *                    + 0.5*w*bodyH (back at half area) + sum of front areas.
 * Boards: ceil(area * 1.15 / (244*122)).
 * Edge banding: front perimeters + shelf fronts + side fronts + top/bottom fronts.
 * L / diagonal corners use their bounding box (documented limit; see README).
 */
object CutListEngine {
    const val BOARD_W = 244.0
    const val BOARD_H = 122.0
    const val WASTE = 1.15
    private const val T = 18  // carcass / front thickness, mm

    private fun isCabinet(c: CatalogItem) =
        c.cat == Category.BASE || c.cat == Category.WALL || c.cat == Category.CORNER || c.cat == Category.TALL

    private fun isPanelFront(k: FrontKind) =
        k != FrontKind.OPEN && k != FrontKind.OVEN && k != FrontKind.MICROWAVE

    fun bodyH(p: Placed, c: CatalogItem): Double {
        val h = p.h ?: c.h
        val shortBase = c.cat == Category.BASE || (c.cat == Category.CORNER && c.mountY == null && c.h <= 100.0)
        return if (shortBase) h - 14.0 else h
    }

    fun summary(d: Design): CutSummary {
        var cabinets = 0; var fronts = 0; var shelves = 0
        var area = 0.0; var edge = 0.0; var gola = 0.0
        for (p in d.items) {
            val c = catalogOf(p.type)
            if (!isCabinet(c)) continue
            cabinets++
            val bh = bodyH(p, c)
            val depth = p.d ?: c.d
            val w = p.w
            val sh = c.shelfCount
            shelves += sh
            area += 2 * bh * depth + 2 * w * depth + sh * w * (depth - 4) + 0.5 * w * bh
            edge += sh * w + 2 * bh + 2 * w
            for (f in c.fronts) {
                if (!isPanelFront(f.kind)) continue
                fronts++
                val fw = f.w * w
                val fh = f.h * bh
                area += fw * fh
                edge += 2 * (fw + fh)
            }
            if (d.handleStyle == HandleStyle.GOLA) gola += QuoteEngine.golaLengthCm(p, c)
        }
        val boards = if (area <= 0) 0 else ceil(area * WASTE / (BOARD_W * BOARD_H)).toInt()
        return CutSummary(cabinets, fronts, shelves, area / 10000.0, boards, edge / 100.0, gola / 100.0)
    }

    private fun mm(cm: Double) = (cm * 10).roundToInt()

    /** Panel-by-panel list. A carpenter can cut every part from this. */
    fun panels(d: Design): List<CutPanel> {
        val out = ArrayList<CutPanel>()
        for (p in d.items) {
            val c = catalogOf(p.type)
            if (!isCabinet(c)) continue
            val bh = bodyH(p, c)
            val depth = p.d ?: c.d
            val w = p.w
            val code = c.code
            val isBase = c.cat == Category.BASE || (c.cat == Category.CORNER && c.mountY == null && c.h <= 100.0)
            out += CutPanel(code, "Side", mm(bh), mm(depth), T, 2, "Carcass 18")
            out += CutPanel(code, "Bottom", mm(w) - 2 * T, mm(depth), T, 1, "Carcass 18")
            if (isBase) out += CutPanel(code, "Top rail", mm(w) - 2 * T, 100, T, 2, "Carcass 18")
            else out += CutPanel(code, "Top", mm(w) - 2 * T, mm(depth), T, 1, "Carcass 18")
            out += CutPanel(code, "Back", mm(bh) - 4, mm(w) - 4, 8, 1, "HDF 8")
            val sh = c.shelfCount
            if (sh > 0) out += CutPanel(code, "Shelf", mm(w) - 2 * T - 2, mm(depth - 4), T, sh, "Carcass 18")
            for (f in c.fronts) {
                if (!isPanelFront(f.kind)) continue
                val fw = mm(f.w * w) - 3     // 3 mm reveal
                val fh = mm(f.h * bh) - 3
                val part = when (f.kind) {
                    FrontKind.DRAWER -> "Drawer front"
                    FrontKind.FLAP -> "Flap"
                    FrontKind.GLASS -> "Glass door frame"
                    FrontKind.GRID -> "Grid door frame"
                    FrontKind.FIXED -> if (f.w < 0.1) "Filler" else "Fixed panel"
                    else -> "Door"
                }
                out += CutPanel(code, part, fh, fw, T, 1, "Front 18")
                if (f.kind == FrontKind.DRAWER) {
                    val boxW = fw - 2 * 13 - 2 * T            // runner clearance + sides
                    val boxD = mm(depth) - 100
                    out += CutPanel(code, "Drawer box side", boxD, 120, 16, 2, "Carcass 16")
                    out += CutPanel(code, "Drawer box back", boxW, 100, 16, 1, "Carcass 16")
                    out += CutPanel(code, "Drawer box bottom", boxD, boxW, 8, 1, "HDF 8")
                }
            }
            if (isBase && d.showPlinth && d.plinthHeight > 0)
                out += CutPanel(code, "Plinth", mm(w), mm(d.plinthHeight), T, 1, "Plinth 18")
            if (d.handleStyle == HandleStyle.GOLA) {
                val g = QuoteEngine.golaLengthCm(p, c)
                if (g > 0) out += CutPanel(code, "Gola profile", mm(g), 0, 0, 1, "Aluminium")
            }
        }
        return out
    }

    fun toCsv(panels: List<CutPanel>): String {
        val sb = StringBuilder("unit,part,length_mm,width_mm,thickness_mm,qty,material\n")
        for (p in panels) {
            sb.append(p.unitCode).append(',').append('"').append(p.part).append('"').append(',')
                .append(p.lengthMm).append(',').append(p.widthMm).append(',').append(p.thicknessMm)
                .append(',').append(p.qty).append(',').append('"').append(p.material).append('"').append('\n')
        }
        return sb.toString()
    }

    fun toText(s: CutSummary, panels: List<CutPanel>): String {
        val sb = StringBuilder()
        sb.append("Cabinets: ${s.cabinets}  Fronts: ${s.fronts}  Shelves: ${s.shelves}\n")
        sb.append("Board area: ${"%.2f".format(s.areaM2)} m2  Boards 244x122 (+15%): ${s.boards}\n")
        sb.append("Edge band: ${"%.2f".format(s.edgeBandM)} m")
        if (s.golaM > 0) sb.append("  Gola: ${"%.2f".format(s.golaM)} m")
        sb.append("\n\n")
        for (p in panels) {
            sb.append("${p.unitCode} | ${p.part} | ${p.lengthMm} x ${p.widthMm} x ${p.thicknessMm} mm | qty ${p.qty} | ${p.material}\n")
        }
        return sb.toString()
    }
}
