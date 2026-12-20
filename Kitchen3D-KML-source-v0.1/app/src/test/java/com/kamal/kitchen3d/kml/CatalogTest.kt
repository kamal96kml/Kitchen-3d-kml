package com.kamal.kitchen3d.kml

import com.kamal.kitchen3d.kml.catalog.Catalog
import com.kamal.kitchen3d.kml.catalog.Category
import com.kamal.kitchen3d.kml.catalog.FrontKind
import com.kamal.kitchen3d.kml.catalog.Shape
import com.kamal.kitchen3d.kml.catalog.catalogOf
import com.kamal.kitchen3d.kml.catalog.wallMount
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogTest {

    @Test fun categoryCountsAre28_32_29_21_17_5_13_5_6_total156() {
        val expected = mapOf(
            Category.BASE to 28, Category.WALL to 32, Category.CORNER to 29, Category.TALL to 21,
            Category.APPLIANCE to 17, Category.WINDOWS to 5, Category.TABLES to 13,
            Category.WALLS to 5, Category.OTHER to 6
        )
        for ((cat, n) in expected) assertEquals("count of $cat", n, Catalog.byCategory(cat).size)
        assertEquals(156, Catalog.items.size)
        assertEquals(9, Catalog.categories.size)
    }

    @Test fun legacyCatalogHas42Items() {
        assertEquals(42, Catalog.legacy.size)
        assertTrue(Catalog.legacy.all { it.isLegacy })
    }

    @Test fun typesAreUniqueAcrossBothCatalogs() {
        val all = Catalog.items + Catalog.legacy
        assertEquals(all.size, all.map { it.type }.toSet().size)
        assertEquals(156, Catalog.items.map { it.code }.toSet().size)
    }

    @Test fun unknownTypeFallsBackToBase01() {
        assertEquals("base-01", catalogOf("does-not-exist").type)
    }

    @Test fun literalCodesNamesAndPrices() {
        val b4 = catalogOf("base-04")
        assertEquals("BU60-04", b4.code); assertEquals("سفلية بابين 60", b4.name); assertEquals(1890, b4.price)
        assertEquals(85.0, b4.h, 0.0); assertEquals(60.0, b4.d, 0.0); assertTrue(b4.worktop)
        assertEquals(5600, catalogOf("base-18").price); assertFalse(catalogOf("base-18").worktop)
        assertEquals("CU95-10", catalogOf("corner-10").code)
        assertEquals(8900, catalogOf("appliance-10").price)
        assertEquals("AP17-17", catalogOf("appliance-17").code)
        assertEquals(4600, catalogOf("tables-13").price)
        assertEquals("OT4-06", catalogOf("other-06").code)
    }

    private fun assertFalse(b: Boolean) = assertTrue(!b)

    @Test fun wallUnitsShareTheTopLineAt217() {
        assertEquals(145.0, wallMount(72.0), 0.0)
        assertEquals(125.0, wallMount(92.0), 0.0)
        assertEquals(185.0, wallMount(32.0), 0.0)
        assertEquals(145.0, catalogOf("wall-01").mountY!!, 0.0)
        assertEquals(125.0, catalogOf("wall-02").mountY!!, 0.0)
        assertEquals(185.0, catalogOf("wall-18").mountY!!, 0.0)
        assertEquals(60.0, wallMount(300.0), 0.0)
    }

    @Test fun cornerPriceFormula() {
        // round((1100 + 95*13 + 2*160) / 10) * 10 = round(265.5) * 10
        assertEquals(2660, catalogOf("corner-10").price)
        // glassy: 2430 * 1.18 = 2867.4 -> 2870
        assertEquals(2870, catalogOf("corner-20").price)
    }

    @Test fun cornerShapesAndSquareFootprints() {
        assertEquals(Shape.CORNER_DIAG, catalogOf("corner-01").shape)
        assertEquals(Shape.CORNER_L, catalogOf("corner-10").shape)
        assertEquals(Shape.CORNER_BLIND, catalogOf("corner-25").shape)
        assertEquals(95.0, catalogOf("corner-10").w, 0.0); assertEquals(95.0, catalogOf("corner-10").d, 0.0)
        assertEquals(60.0, catalogOf("corner-10").leg!!, 0.0)
        assertEquals(30.0, catalogOf("corner-12").leg!!, 0.0)
        assertEquals(234.0, catalogOf("corner-28").h, 0.0)
    }

    @Test fun frontsAreFractionsOfTheBody() {
        for (item in Catalog.items) for (f in item.fronts) {
            assertTrue("${item.type} x", f.x >= -1e-9 && f.x + f.w <= 1.0 + 1e-9)
            assertTrue("${item.type} y", f.y >= -1e-9 && f.y + f.h <= 1.0 + 1e-9)
        }
    }

    @Test fun blindCornerFrontSplitIs047_006_047() {
        val f = catalogOf("corner-25").fronts
        assertEquals(3, f.size)
        val blind = f.first { it.kind == FrontKind.FIXED && it.w > 0.1 }
        val filler = f.first { it.kind == FrontKind.FIXED && it.w < 0.1 }
        val door = f.first { it.kind == FrontKind.DOOR }
        assertEquals(0.47, blind.w, 1e-9); assertEquals(0.06, filler.w, 1e-9); assertEquals(0.47, door.w, 1e-9)
        assertEquals(1.0, blind.w + filler.w + door.w, 1e-9)
        assertNotNull(door.hinge)
    }

    @Test fun baseDrawerSplits() {
        val b11 = catalogOf("base-11").fronts.sortedByDescending { it.y }   // top -> bottom
        assertEquals(listOf(0.2, 0.2, 0.2, 0.4), b11.map { Math.round(it.h * 100) / 100.0 })
        assertEquals(5, catalogOf("base-13").fronts.size)
    }
}
