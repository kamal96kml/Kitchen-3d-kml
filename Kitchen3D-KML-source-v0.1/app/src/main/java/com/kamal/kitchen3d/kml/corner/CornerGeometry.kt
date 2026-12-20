package com.kamal.kitchen3d.kml.corner

import com.kamal.kitchen3d.kml.catalog.Shape
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

data class Pt(val x: Double, val z: Double)

/**
 * ONE shared corner-geometry module. The 3D builder, 2D plan, catalog previews,
 * selection outline and collision all call this so corners are never approximated four ways.
 *
 * Local frame (all corner types): the origin is the center of the w x d bounding box.
 * Backs are flush to the walls at x = -w/2 (left wall) and z = -d/2 (back wall); the room is
 * toward +x / +z. rot = 0 puts the unit in the BACK-LEFT corner.
 */
object CornerGeometry {

    // Blind corner front split: door 0.47 / filler 0.06 / blind fixed panel 0.47.
    const val BLIND_DOOR = 0.47
    const val BLIND_FILLER = 0.06
    const val BLIND_PANEL = 0.47

    /** Dynamic filler (Gap 1): equals the real gap to neighbour/wall, clamped to 2..15 cm. */
    fun fillerWidthCm(gapCm: Double): Double = gapCm.coerceIn(2.0, 15.0)

    /**
     * Footprint polygon in the local frame.
     *  - CORNER_L: hexagon (square minus inner notch); both legs have depth `leg`.
     *  - CORNER_DIAG: pentagon (square with the inner corner cut at 45 degrees).
     *  - everything else: the plain w x d rectangle (blind corners are rectangles).
     */
    fun localFootprint(shape: Shape, w: Double, d: Double, leg: Double?): List<Pt> {
        val hw = w / 2
        val hd = d / 2
        val l = (leg ?: minOf(w, d)).coerceIn(1.0, minOf(w, d))
        return when (shape) {
            Shape.CORNER_L -> listOf(
                Pt(-hw, -hd), Pt(hw, -hd),
                Pt(hw, -hd + l),
                Pt(-hw + l, -hd + l),   // inside corner of the notch
                Pt(-hw + l, hd),
                Pt(-hw, hd)
            )
            Shape.CORNER_DIAG -> listOf(
                Pt(-hw, -hd), Pt(hw, -hd),
                Pt(hw, -hd + l),
                Pt(-hw + l, hd),        // 45 degree chamfer when w - l == d - l
                Pt(-hw, hd)
            )
            else -> listOf(Pt(-hw, -hd), Pt(hw, -hd), Pt(hw, hd), Pt(-hw, hd))
        }
    }

    /** Convex pieces used for collision (the L hexagon is concave -> two rectangles). */
    fun convexParts(shape: Shape, w: Double, d: Double, leg: Double?): List<List<Pt>> {
        val hw = w / 2
        val hd = d / 2
        val l = (leg ?: minOf(w, d)).coerceIn(1.0, minOf(w, d))
        return when (shape) {
            Shape.CORNER_L -> listOf(
                // leg along the back wall
                listOf(Pt(-hw, -hd), Pt(hw, -hd), Pt(hw, -hd + l), Pt(-hw, -hd + l)),
                // leg along the left wall (below the back leg)
                listOf(Pt(-hw, -hd + l), Pt(-hw + l, -hd + l), Pt(-hw + l, hd), Pt(-hw, hd))
            )
            else -> listOf(localFootprint(shape, w, d, leg))
        }
    }

    /** local -> world. rot 0 faces +z, 90 faces +x (so local +z maps to (sin, cos)). */
    fun toWorld(local: List<Pt>, cx: Double, cz: Double, rotDeg: Double): List<Pt> {
        val r = Math.toRadians(rotDeg)
        val c = cos(r)
        val s = sin(r)
        return local.map { Pt(it.x * c + it.z * s + cx, -it.x * s + it.z * c + cz) }
    }

    /** Pushes a local point into world space (used for fronts, hinge pivots, doors...). */
    fun pointToWorld(p: Pt, cx: Double, cz: Double, rotDeg: Double): Pt =
        toWorld(listOf(p), cx, cz, rotDeg)[0]

    fun pointInPolygon(p: Pt, poly: List<Pt>): Boolean {
        var inside = false
        var j = poly.size - 1
        for (i in poly.indices) {
            val a = poly[i]
            val b = poly[j]
            if ((a.z > p.z) != (b.z > p.z) &&
                p.x < (b.x - a.x) * (p.z - a.z) / (b.z - a.z) + a.x
            ) inside = !inside
            j = i
        }
        return inside
    }

    /**
     * Separating-axis overlap test for two CONVEX polygons. Touching edges (flush items) do NOT
     * count as an overlap; only penetration deeper than `eps` cm does.
     */
    fun convexOverlap(a: List<Pt>, b: List<Pt>, eps: Double = 0.05): Boolean {
        for (poly in listOf(a, b)) {
            for (i in poly.indices) {
                val p1 = poly[i]
                val p2 = poly[(i + 1) % poly.size]
                var nx = -(p2.z - p1.z)
                var nz = p2.x - p1.x
                val len = Math.hypot(nx, nz)
                if (len < 1e-9) continue
                nx /= len; nz /= len
                var minA = Double.MAX_VALUE; var maxA = -Double.MAX_VALUE
                var minB = Double.MAX_VALUE; var maxB = -Double.MAX_VALUE
                for (p in a) { val v = p.x * nx + p.z * nz; if (v < minA) minA = v; if (v > maxA) maxA = v }
                for (p in b) { val v = p.x * nx + p.z * nz; if (v < minB) minB = v; if (v > maxB) maxB = v }
                if (maxA - minB <= eps || maxB - minA <= eps) return false
            }
        }
        return true
    }

    /** Overlap between two lists of convex parts. */
    fun partsOverlap(a: List<List<Pt>>, b: List<List<Pt>>, eps: Double = 0.05): Boolean =
        a.any { pa -> b.any { pb -> convexOverlap(pa, pb, eps) } }

    fun polygonArea(poly: List<Pt>): Double {
        var s = 0.0
        for (i in poly.indices) {
            val p = poly[i]
            val q = poly[(i + 1) % poly.size]
            s += p.x * q.z - q.x * p.z
        }
        return abs(s) / 2
    }
}
