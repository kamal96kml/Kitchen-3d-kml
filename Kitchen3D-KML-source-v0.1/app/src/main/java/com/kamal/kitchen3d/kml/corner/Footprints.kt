package com.kamal.kitchen3d.kml.corner

import com.kamal.kitchen3d.kml.catalog.CatalogItem
import com.kamal.kitchen3d.kml.catalog.Category
import com.kamal.kitchen3d.kml.catalog.catalogOf
import com.kamal.kitchen3d.kml.data.Design
import com.kamal.kitchen3d.kml.data.Placed
import com.kamal.kitchen3d.kml.data.WallId
import com.kamal.kitchen3d.kml.data.WallOpening
import kotlin.math.abs

/** Effective dimensions of a placed item (override or catalog value). */
fun Placed.height(cat: CatalogItem = catalogOf(type)): Double = h ?: cat.h
fun Placed.depth(cat: CatalogItem = catalogOf(type)): Double = d ?: cat.d
/** Bottom height above the floor in cm (wall-mounted items use mountY). */
fun Placed.bottom(cat: CatalogItem = catalogOf(type)): Double = y ?: (cat.mountY ?: 0.0)

/** True footprint polygon (world space) of a placed item, corners included. */
fun worldFootprint(p: Placed, cat: CatalogItem = catalogOf(type = p.type)): List<Pt> {
    val local = CornerGeometry.localFootprint(cat.shape, p.w, p.depth(cat), cat.leg)
    return CornerGeometry.toWorld(local, p.x, p.z, p.rot)
}

/** Convex collision parts (world space). */
fun worldParts(p: Placed, cat: CatalogItem = catalogOf(type = p.type)): List<List<Pt>> =
    CornerGeometry.convexParts(cat.shape, p.w, p.depth(cat), cat.leg)
        .map { CornerGeometry.toWorld(it, p.x, p.z, p.rot) }

/** Door/window style items cut wall openings; they only interact with wall logic. */
fun isOpeningItem(cat: CatalogItem): Boolean = cat.cat == Category.WINDOWS

object Placement {
    const val SNAP_MAX_GAP = 65.0

    /** Two items collide when footprints overlap AND their vertical ranges overlap. */
    fun collides(a: Placed, b: Placed): Boolean {
        val ca = catalogOf(a.type)
        val cb = catalogOf(b.type)
        if (isOpeningItem(ca) || isOpeningItem(cb)) return false
        val a0 = a.bottom(ca); val a1 = a0 + a.height(ca)
        val b0 = b.bottom(cb); val b1 = b0 + b.height(cb)
        if (a1 <= b0 + 0.01 || b1 <= a0 + 0.01) return false
        return CornerGeometry.partsOverlap(worldParts(a, ca), worldParts(b, cb))
    }

    /** Whether the footprint lies inside the room rectangle (with a small tolerance). */
    fun insideRoom(p: Placed, d: Design, tol: Double = 0.5): Boolean {
        val cat = catalogOf(p.type)
        if (isOpeningItem(cat)) return true
        return worldFootprint(p, cat).all {
            it.x >= -tol && it.x <= d.roomW + tol && it.z >= -tol && it.z <= d.roomD + tol
        }
    }

    fun isBlocked(p: Placed, d: Design): Boolean =
        !insideRoom(p, d) || d.items.any { it.id != p.id && collides(p, it) }

    /**
     * Finds a collision-free spot for a new item: first scanning along the back wall
     * (against the end of the existing run), then the other walls, then the room interior.
     * Returns null when no free spot exists (caller reports it).
     */
    fun findFreeSpot(d: Design, candidate: Placed): Placed? {
        val cat = catalogOf(candidate.type)
        val depth = candidate.depth(cat)
        if (isOpeningItem(cat)) {
            val s = snapOpeningToWall(candidate, d) ?: candidate.copy(x = d.roomW / 2, z = depth / 2)
            return s
        }
        val w = candidate.w
        val step = 5.0
        // 1) back wall, left -> right
        var x = w / 2
        while (x <= d.roomW - w / 2 + 0.01) {
            val t = candidate.copy(x = x, z = depth / 2, rot = 0.0)
            if (!isBlocked(t, d)) return t
            x += step
        }
        // 2) left wall (rot 90) and right wall (rot 270)
        var z = w / 2
        while (z <= d.roomD - w / 2 + 0.01) {
            val l = candidate.copy(x = depth / 2, z = z, rot = 90.0)
            if (!isBlocked(l, d)) return l
            val r = candidate.copy(x = d.roomW - depth / 2, z = z, rot = 270.0)
            if (!isBlocked(r, d)) return r
            z += step
        }
        // 3) front wall (rot 180)
        x = w / 2
        while (x <= d.roomW - w / 2 + 0.01) {
            val t = candidate.copy(x = x, z = d.roomD - depth / 2, rot = 180.0)
            if (!isBlocked(t, d)) return t
            x += step
        }
        // 4) free interior scan
        z = depth / 2 + 10
        while (z <= d.roomD - depth / 2 - 10) {
            x = w / 2 + 10
            while (x <= d.roomW - w / 2 - 10) {
                val t = candidate.copy(x = x, z = z, rot = 0.0)
                if (!isBlocked(t, d)) return t
                x += step * 2
            }
            z += step * 2
        }
        return null
    }

    /**
     * Opening items (doors / windows) snap to the nearest wall within 65 cm and auto-rotate to
     * face into the room (back=0, left=90, front=180, right=270) unless rotation is locked.
     */
    fun snapOpeningToWall(p: Placed, d: Design, maxGap: Double = SNAP_MAX_GAP): Placed? {
        val cat = catalogOf(p.type)
        val depth = p.depth(cat)
        val gaps = mapOf(
            WallId.BACK to abs(p.z - depth / 2),
            WallId.FRONT to abs(d.roomD - p.z - depth / 2),
            WallId.LEFT to abs(p.x - depth / 2),
            WallId.RIGHT to abs(d.roomW - p.x - depth / 2)
        )
        val best = gaps.minByOrNull { it.value } ?: return null
        if (best.value > maxGap) return null
        val rot = if (p.lockedRot == true) p.rot else best.key.rotation.toDouble()
        return when (best.key) {
            WallId.BACK -> p.copy(z = depth / 2, rot = rot, x = p.x.coerceIn(p.w / 2, d.roomW - p.w / 2))
            WallId.FRONT -> p.copy(z = d.roomD - depth / 2, rot = rot, x = p.x.coerceIn(p.w / 2, d.roomW - p.w / 2))
            WallId.LEFT -> p.copy(x = depth / 2, rot = rot, z = p.z.coerceIn(p.w / 2, d.roomD - p.w / 2))
            WallId.RIGHT -> p.copy(x = d.roomW - depth / 2, rot = rot, z = p.z.coerceIn(p.w / 2, d.roomD - p.w / 2))
        }
    }

    /** Computes the real wall openings for all door/window items (segmented-wall input). */
    fun wallOpenings(d: Design): List<WallOpening> {
        val out = ArrayList<WallOpening>()
        for (p in d.items) {
            val cat = catalogOf(p.type)
            if (!isOpeningItem(cat)) continue
            val wall = wallOf(p.rot)
            val y0 = p.bottom(cat)
            val y1 = y0 + p.height(cat)
            val c = if (wall == WallId.BACK || wall == WallId.FRONT) p.x else p.z
            out += WallOpening(p.id, wall, c - p.w / 2, c + p.w / 2, y0, y1)
        }
        return out
    }

    fun wallOf(rotDeg: Double): WallId {
        val r = ((rotDeg % 360) + 360) % 360
        return when {
            r < 45 || r >= 315 -> WallId.BACK
            r < 135 -> WallId.LEFT
            r < 225 -> WallId.FRONT
            else -> WallId.RIGHT
        }
    }
}
