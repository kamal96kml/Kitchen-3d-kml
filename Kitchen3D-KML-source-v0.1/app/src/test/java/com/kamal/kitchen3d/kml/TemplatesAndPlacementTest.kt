package com.kamal.kitchen3d.kml

import com.kamal.kitchen3d.kml.catalog.Catalog
import com.kamal.kitchen3d.kml.corner.Placement
import com.kamal.kitchen3d.kml.data.Design
import com.kamal.kitchen3d.kml.data.Placed
import com.kamal.kitchen3d.kml.data.Templates
import com.kamal.kitchen3d.kml.data.WallId
import com.kamal.kitchen3d.kml.materials.MatCategory
import com.kamal.kitchen3d.kml.materials.MaterialLibrary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TemplatesAndPlacementTest {

    @Test fun templateItemCountsAndRooms() {
        assertEquals(0, Templates.empty.build().items.size)
        val expected = mapOf(
            "straight" to Triple(16, 480.0, 320.0), "l-island" to Triple(19, 440.0, 360.0),
            "u-island" to Triple(21, 460.0, 380.0), "compact" to Triple(31, 320.0, 280.0),
            "glass-grid" to Triple(36, 460.0, 340.0)
        )
        assertEquals(5, Templates.examples.size)
        for (t in Templates.examples) {
            val (n, w, d) = expected.getValue(t.id)
            val design = t.build()
            assertEquals("${t.id} items", n, design.items.size)
            assertEquals(n, t.itemCount)
            assertEquals(w, design.roomW, 0.0); assertEquals(d, design.roomD, 0.0); assertEquals(260.0, design.roomH, 0.0)
            assertTrue(design.ledEnabled)
        }
        assertEquals("#2e4057", Templates.examples[2].build().frontColor)   // U: navy
        assertEquals("#7e9478", Templates.examples[3].build().frontColor)   // compact: sage
    }

    @Test fun templatesOnlyUseKnownTypesAndStayInsideTheRoom() {
        for (t in Templates.examples) {
            val d = t.build()
            for (p in d.items) {
                assertNotNull("${t.id}: ${p.type}", Catalog.find(p.type))
                assertTrue("${t.id}: ${p.type} (${p.x},${p.z}) outside room", Placement.insideRoom(p, d))
            }
        }
    }

    @Test fun templatesHaveNoInterpenetration() {
        for (t in Templates.examples) {
            val d = t.build()
            val bad = ArrayList<String>()
            for (i in d.items.indices) for (j in i + 1 until d.items.size) {
                if (Placement.collides(d.items[i], d.items[j])) bad += "${d.items[i].type}<->${d.items[j].type}"
            }
            assertTrue("${t.id} collisions: $bad", bad.isEmpty())
        }
    }

    @Test fun freeSpotScansTheBackWallAndAvoidsCollisions() {
        var d = Design()
        val first = Placement.findFreeSpot(d, Placed("n1", "base-04", 0.0, 0.0, 0.0, 60.0))!!
        assertEquals(30.0, first.x, 1e-9); assertEquals(30.0, first.z, 1e-9)
        d = d.copy(items = listOf(first))
        val second = Placement.findFreeSpot(d, Placed("n2", "base-04", 0.0, 0.0, 0.0, 60.0))!!
        assertEquals(90.0, second.x, 1e-9)
        // a wall unit may sit above a base unit (different height range)
        val wall = Placement.findFreeSpot(d, Placed("n3", "wall-06", 0.0, 0.0, 0.0, 60.0))!!
        assertEquals(30.0, wall.x, 1e-9)
    }

    @Test fun fullRoomReportsNoFreeSpot() {
        val tiny = Design(roomW = 100.0, roomD = 100.0)
        val d = tiny.copy(items = listOf(Placed("big", "tall-01", 50.0, 50.0, 0.0, 100.0, d = 100.0)))
        assertNull(Placement.findFreeSpot(d, Placed("n", "tall-01", 0.0, 0.0, 0.0, 60.0)))
    }

    @Test fun windowOpeningsFollowTheItem() {
        val w = Placed("w1", "windows-03", 200.0, 2.5, 0.0, 80.0)
        val o = Placement.wallOpenings(Design(items = listOf(w))).single()
        assertEquals(WallId.BACK, o.wall)
        assertEquals(160.0, o.u0, 1e-9); assertEquals(240.0, o.u1, 1e-9)
        assertEquals(95.0, o.y0, 1e-9); assertEquals(215.0, o.y1, 1e-9)
        val moved = Placement.wallOpenings(Design(items = listOf(w.copy(x = 300.0)))).single()
        assertEquals(260.0, moved.u0, 1e-9)
        val right = Placement.wallOpenings(Design(items = listOf(w.copy(rot = 270.0, z = 100.0)))).single()
        assertEquals(WallId.RIGHT, right.wall); assertEquals(60.0, right.u0, 1e-9)
    }

    @Test fun openingsSnapToTheNearestWallWithin65cmAndRotate() {
        val d = Design()
        val near = Placement.snapOpeningToWall(Placed("w", "windows-03", 200.0, 40.0, 0.0, 80.0), d)!!
        assertEquals(WallId.BACK.rotation.toDouble(), near.rot, 0.0)
        assertEquals(2.5, near.z, 1e-9)
        val right = Placement.snapOpeningToWall(Placed("w", "windows-03", 420.0, 160.0, 0.0, 80.0), d)!!
        assertEquals(270.0, right.rot, 0.0)
        assertNull(Placement.snapOpeningToWall(Placed("w", "windows-03", 220.0, 160.0, 0.0, 80.0), d))
        val locked = Placement.snapOpeningToWall(Placed("w", "windows-03", 420.0, 160.0, 33.0, 80.0, lockedRot = true), d)!!
        assertEquals(33.0, locked.rot, 0.0)
    }

    @Test fun materialLibraryHas840DeterministicMaterials() {
        val all = MaterialLibrary.all
        assertEquals(840, all.size)
        assertEquals(840, all.map { it.id }.toSet().size)
        val counts = all.groupingBy { it.category }.eachCount()
        assertEquals(180, counts[MatCategory.FLOOR]); assertEquals(180, counts[MatCategory.WALL])
        assertEquals(180, counts[MatCategory.WORKTOP])
        assertEquals(300, counts.getValue(MatCategory.TILE) + counts.getValue(MatCategory.FRONT) + counts.getValue(MatCategory.COLOR))
        assertTrue(all.filter { it.category == MatCategory.FLOOR }.all { it.hue in 18f..45f && it.sat in 0.18f..0.55f && it.light in 0.28f..0.72f })
        assertTrue(all.filter { it.category == MatCategory.WALL }.all { it.sat in 0.06f..0.40f && it.light in 0.55f..0.90f })
        assertTrue(MaterialLibrary.search("floor-001").isNotEmpty())
        assertTrue(MaterialLibrary.search("", MatCategory.WORKTOP).size == 180)
    }
}
