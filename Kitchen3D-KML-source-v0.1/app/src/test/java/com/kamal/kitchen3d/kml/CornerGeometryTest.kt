package com.kamal.kitchen3d.kml

import com.kamal.kitchen3d.kml.catalog.Shape
import com.kamal.kitchen3d.kml.corner.CornerGeometry
import com.kamal.kitchen3d.kml.corner.Pt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CornerGeometryTest {

    @Test fun lShapeIsAHexagonWithTheInnerNotch() {
        val p = CornerGeometry.localFootprint(Shape.CORNER_L, 95.0, 95.0, 60.0)
        assertEquals(6, p.size)
        assertEquals(Pt(-47.5, -47.5), p[0])
        assertEquals(Pt(47.5, -47.5), p[1])
        assertEquals(Pt(47.5, 12.5), p[2])
        assertEquals(Pt(12.5, 12.5), p[3])   // inside corner where both doors meet
        assertEquals(Pt(12.5, 47.5), p[4])
        assertEquals(Pt(-47.5, 47.5), p[5])
        // square minus the 35 x 35 notch
        assertEquals(95.0 * 95.0 - 35.0 * 35.0, CornerGeometry.polygonArea(p), 1e-6)
    }

    @Test fun notchIsOutsideTheLButLegsAreInside() {
        val p = CornerGeometry.localFootprint(Shape.CORNER_L, 95.0, 95.0, 60.0)
        assertFalse(CornerGeometry.pointInPolygon(Pt(30.0, 30.0), p))     // in the notch
        assertTrue(CornerGeometry.pointInPolygon(Pt(0.0, -30.0), p))      // back leg
        assertTrue(CornerGeometry.pointInPolygon(Pt(-30.0, 30.0), p))     // side leg
    }

    @Test fun diagonalIsAPentagonCutAt45Degrees() {
        val p = CornerGeometry.localFootprint(Shape.CORNER_DIAG, 90.0, 90.0, 60.0)
        assertEquals(5, p.size)
        val a = p[2]; val b = p[3]
        assertEquals(-(b.x - a.x), b.z - a.z, 1e-9)       // |dx| == |dz|  -> 45 degrees
        assertEquals(90.0 * 90.0 - 0.5 * 30.0 * 30.0, CornerGeometry.polygonArea(p), 1e-6)
    }

    @Test fun blindCornerIsARectangle() {
        val p = CornerGeometry.localFootprint(Shape.CORNER_BLIND, 90.0, 60.0, 60.0)
        assertEquals(4, p.size)
        assertEquals(90.0 * 60.0, CornerGeometry.polygonArea(p), 1e-6)
        assertEquals(0.47, CornerGeometry.BLIND_DOOR, 0.0)
        assertEquals(0.06, CornerGeometry.BLIND_FILLER, 0.0)
        assertEquals(0.47, CornerGeometry.BLIND_PANEL, 0.0)
        assertEquals(1.0, CornerGeometry.BLIND_DOOR + CornerGeometry.BLIND_FILLER + CornerGeometry.BLIND_PANEL, 1e-12)
    }

    @Test fun dynamicFillerIsClampedTo2To15Cm() {
        assertEquals(2.0, CornerGeometry.fillerWidthCm(0.5), 0.0)
        assertEquals(7.5, CornerGeometry.fillerWidthCm(7.5), 0.0)
        assertEquals(15.0, CornerGeometry.fillerWidthCm(40.0), 0.0)
    }

    @Test fun lShapeCollisionPartsCoverTheHexagon() {
        val parts = CornerGeometry.convexParts(Shape.CORNER_L, 95.0, 95.0, 60.0)
        assertEquals(2, parts.size)
        val area = parts.sumOf { CornerGeometry.polygonArea(it) }
        assertEquals(95.0 * 95.0 - 35.0 * 35.0, area, 1e-6)
    }

    @Test fun rotationMapsFrontAndBackRightCorner() {
        // rot 90: local +z (front) faces world +x
        val f = CornerGeometry.toWorld(listOf(Pt(0.0, 10.0)), 0.0, 0.0, 90.0)[0]
        assertEquals(10.0, f.x, 1e-9); assertEquals(0.0, f.z, 1e-9)
        // rot 270 moves the back-left corner of the local frame to the back-RIGHT corner
        val c = CornerGeometry.toWorld(listOf(Pt(-45.0, -45.0)), 0.0, 0.0, 270.0)[0]
        assertEquals(45.0, c.x, 1e-9); assertEquals(-45.0, c.z, 1e-9)
    }

    @Test fun flushNeighboursDoNotCollideButOverlapsDo() {
        fun rect(x0: Double, z0: Double, x1: Double, z1: Double) =
            listOf(Pt(x0, z0), Pt(x1, z0), Pt(x1, z1), Pt(x0, z1))
        assertFalse(CornerGeometry.convexOverlap(rect(0.0, 0.0, 60.0, 60.0), rect(60.0, 0.0, 120.0, 60.0)))
        assertTrue(CornerGeometry.convexOverlap(rect(0.0, 0.0, 60.0, 60.0), rect(55.0, 0.0, 115.0, 60.0)))
        assertFalse(CornerGeometry.convexOverlap(rect(0.0, 0.0, 60.0, 60.0), rect(70.0, 70.0, 90.0, 90.0)))
    }
}
