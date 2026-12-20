package com.kamal.kitchen3d.kml

import com.kamal.kitchen3d.kml.data.Design
import com.kamal.kitchen3d.kml.data.HandleStyle
import com.kamal.kitchen3d.kml.data.Placed
import com.kamal.kitchen3d.kml.quote.CutListEngine
import com.kamal.kitchen3d.kml.quote.QuoteEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuoteCutListTest {

    private fun base04(id: String, x: Double, w: Double) = Placed(id, "base-04", x, 30.0, 0.0, w)

    // Worked example: two base-04 @ 60 cm and one @ 80 cm.
    private val design = Design(items = listOf(base04("a", 30.0, 60.0), base04("b", 90.0, 60.0), base04("c", 160.0, 80.0)))

    @Test fun workedQuoteExample() {
        val q = QuoteEngine.compute(design)
        // 1890 * 2 = 3780 ; 1890 * 80/60 = 2520 ; worktop (60+60+80)=2.0 m * 950 = 1900
        assertEquals(listOf("base-04@60", "base-04@80", "worktop"), q.lines.map { it.key })
        assertEquals(listOf(3780, 2520, 1900), q.lines.map { it.total })
        assertEquals(2, q.lines[0].qty)
        assertEquals(8200, q.ht)
        assertEquals(1640, q.tva)
        assertEquals(9840, q.ttc)
        assertEquals(2.0, q.worktopMeters, 1e-9)
    }

    @Test fun tvaToggleAndOverrides() {
        val noTva = QuoteEngine.compute(design.copy(tva = false))
        assertEquals(0, noTva.tva); assertEquals(noTva.ht, noTva.ttc)
        val ov = QuoteEngine.compute(design.copy(priceOverrides = mapOf("base-04@60" to 2000)))
        assertEquals(4000, ov.lines.first { it.key == "base-04@60" }.total)
        assertEquals(4000 + 2520 + 1900, ov.ht)
    }

    @Test fun golaIsPricedPerMeterOnlyWhenSelected() {
        val off = QuoteEngine.compute(design)
        assertTrue(off.lines.none { it.key == "gola" })
        val on = QuoteEngine.compute(design.copy(handleStyle = HandleStyle.GOLA, golaPricePerM = 100))
        val g = on.lines.first { it.key == "gola" }
        assertEquals(200, g.total)           // 2.0 m * 100
    }

    @Test fun cutListSummaryFormula() {
        val one = Design(items = listOf(base04("a", 30.0, 60.0)))
        val s = CutListEngine.summary(one)
        assertEquals(1, s.cabinets); assertEquals(2, s.fronts); assertEquals(2, s.shelves)
        // bodyH = 85 - 14 = 71 -> 8520 + 7200 + 6720 + 2130 + 4260 = 28830 cm2
        assertEquals(2.883, s.areaM2, 1e-9)
        assertEquals(2, s.boards)            // ceil(2.883 * 1.15 / 2.9768)
        assertEquals(7.86, s.edgeBandM, 1e-9)
    }

    @Test fun cutListPanelsAreBuildable() {
        val one = Design(items = listOf(base04("a", 30.0, 60.0)), plinthHeight = 10.0)
        val panels = CutListEngine.panels(one)
        val side = panels.first { it.part == "Side" }
        assertEquals(710, side.lengthMm); assertEquals(600, side.widthMm); assertEquals(2, side.qty)
        val doors = panels.filter { it.part == "Door" }
        assertEquals(2, doors.size)
        assertEquals(707, doors[0].lengthMm); assertEquals(297, doors[0].widthMm)   // 3 mm reveal
        val plinth = panels.first { it.part == "Plinth" }
        assertEquals(600, plinth.lengthMm); assertEquals(100, plinth.widthMm)
        assertTrue(CutListEngine.toCsv(panels).startsWith("unit,part,length_mm"))
    }
}
