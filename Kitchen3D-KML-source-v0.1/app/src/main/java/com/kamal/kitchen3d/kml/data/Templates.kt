package com.kamal.kitchen3d.kml.data

import com.kamal.kitchen3d.kml.catalog.catalogOf

/** A starter project: the 5 examples shown on the welcome dialog + the empty project. */
data class Template(val id: String, val nameAr: String, val itemCount: Int, val build: () -> Design)

/**
 * Templates are composed with a tiny layout engine so every unit sits FLUSH against the wall or
 * its neighbour (cursor-based runs), exactly as the sticky snapping would place them:
 *   run(...)      appends to the current run on a wall (floor units and wall units keep
 *                 separate cursors, decided by catalog mountY);
 *   atCenter(...) places an item at a given position along a wall (hob, hood, windows);
 *   corner(...)   places an L / diagonal corner in a room corner and advances both runs.
 */
private class Layout(val roomW: Double, val roomD: Double) {
    val items = ArrayList<Placed>()
    private val cursor = HashMap<String, Double>()

    private fun key(wall: WallId, upper: Boolean) = wall.name + if (upper) "-up" else ""
    private fun get(wall: WallId, upper: Boolean) = cursor[key(wall, upper)] ?: 0.0

    fun skip(wall: WallId, upper: Boolean, cm: Double) { cursor[key(wall, upper)] = get(wall, upper) + cm }
    private fun raise(wall: WallId, upper: Boolean, v: Double) {
        cursor[key(wall, upper)] = maxOf(get(wall, upper), v)
    }

    private fun placeAlong(wall: WallId, type: String, center: Double, w: Double, alignDepth: Double?): Placed {
        val depth = alignDepth ?: catalogOf(type).d
        return when (wall) {
            WallId.BACK -> Placed(IdGen.next(), type, center, depth / 2, 0.0, w)
            WallId.FRONT -> Placed(IdGen.next(), type, center, roomD - depth / 2, 180.0, w)
            WallId.LEFT -> Placed(IdGen.next(), type, depth / 2, center, 90.0, w)
            WallId.RIGHT -> Placed(IdGen.next(), type, roomW - depth / 2, center, 270.0, w)
        }
    }

    fun run(wall: WallId, type: String, w: Double? = null) {
        val c = catalogOf(type)
        val upper = c.mountY != null
        val width = w ?: c.w
        val start = get(wall, upper)
        items += placeAlong(wall, type, start + width / 2, width, null)
        cursor[key(wall, upper)] = start + width
    }

    fun atCenter(wall: WallId, type: String, center: Double, w: Double? = null, alignDepth: Double? = null) {
        items += placeAlong(wall, type, center, w ?: catalogOf(type).w, alignDepth)
    }

    /** Back-left (rot 0) or back-right (rot 270) corner unit. */
    fun corner(type: String, backRight: Boolean = false) {
        val c = catalogOf(type)
        val upper = c.mountY != null
        if (!backRight) {
            items += Placed(IdGen.next(), type, c.w / 2, c.d / 2, 0.0, c.w)
            raise(WallId.BACK, upper, c.w)
            raise(WallId.LEFT, upper, c.d)
        } else {
            // rot 270: local +z -> world -x, local +x -> world +z (see CornerGeometry.toWorld)
            items += Placed(IdGen.next(), type, roomW - c.d / 2, c.w / 2, 270.0, c.w)
            raise(WallId.RIGHT, upper, c.w)
        }
    }

    fun free(type: String, x: Double, z: Double, rot: Double = 0.0, w: Double? = null) {
        items += Placed(IdGen.next(), type, x, z, rot, w ?: catalogOf(type).w)
    }
}

object Templates {
    private const val NAVY = "#2e4057"
    private const val SAGE = "#7e9478"

    private fun design(
        w: Double, d: Double, color: String?, items: List<Placed>
    ): Design {
        val base = Design(roomW = w, roomD = d, roomH = 260.0, ledEnabled = true, items = items)
        return if (color == null) base else base.copy(
            frontColor = color, topDoorColor = color, gridDoorColor = color, glassDoorColor = color
        )
    }

    private fun straight(): Design {
        val l = Layout(480.0, 320.0)
        l.run(WallId.BACK, "appliance-09")            // fridge        0-60
        l.run(WallId.BACK, "tall-11")                 // oven column  60-120
        l.run(WallId.BACK, "base-04")                 //             120-180
        l.run(WallId.BACK, "base-sink")               // sink        180-260
        l.run(WallId.BACK, "base-09")                 //             260-300
        l.run(WallId.BACK, "base-04")                 // under hob   300-360
        l.run(WallId.BACK, "base-14")                 //             360-420
        l.run(WallId.BACK, "base-04")                 //             420-480
        l.atCenter(WallId.BACK, "appliance-06", 330.0, alignDepth = 60.0)   // hob
        l.atCenter(WallId.BACK, "appliance-02", 330.0)                       // hood
        l.skip(WallId.BACK, true, 120.0)
        l.run(WallId.BACK, "wall-06")
        l.run(WallId.BACK, "wall-08", 80.0)
        l.run(WallId.BACK, "wall-03")
        l.skip(WallId.BACK, true, 60.0)               // hood zone
        l.run(WallId.BACK, "wall-06")
        l.run(WallId.BACK, "wall-08")
        l.atCenter(WallId.RIGHT, "windows-04", 160.0)
        return design(480.0, 320.0, null, l.items)
    }

    private fun lShaped(): Design {
        val l = Layout(440.0, 360.0)
        l.corner("corner-10")
        l.run(WallId.BACK, "base-04")                 //  95-155
        l.run(WallId.BACK, "base-sink")               // 155-235
        l.run(WallId.BACK, "base-04")                 // 235-295 (hob)
        l.run(WallId.BACK, "base-09")                 // 295-335
        l.run(WallId.BACK, "appliance-09")            // 335-395
        l.run(WallId.BACK, "tall-01", 45.0)           // 395-440
        l.atCenter(WallId.BACK, "appliance-06", 265.0, alignDepth = 60.0)
        l.atCenter(WallId.BACK, "appliance-02", 265.0)
        l.run(WallId.LEFT, "base-04")                 //  95-155
        l.run(WallId.LEFT, "base-21")                 // 155-215
        l.run(WallId.LEFT, "base-09")                 // 215-255
        l.atCenter(WallId.LEFT, "windows-01", 300.0)  // door
        l.free("island", 270.0, 235.0)
        l.corner("corner-12")                         // wall L corner
        l.run(WallId.BACK, "wall-06", 95.0)           //  60-155
        l.run(WallId.BACK, "wall-08", 80.0)           // 155-235
        l.skip(WallId.BACK, true, 60.0)               // hood zone
        l.run(WallId.BACK, "wall-03")                 // 295-335
        l.run(WallId.LEFT, "wall-06")                 //  60-120
        return design(440.0, 360.0, null, l.items)
    }

    private fun uShaped(): Design {
        val l = Layout(460.0, 380.0)
        l.corner("corner-10")
        l.corner("corner-10", backRight = true)
        l.run(WallId.BACK, "base-04")                 //  95-155
        l.run(WallId.BACK, "base-sink")               // 155-235
        l.run(WallId.BACK, "base-04")                 // 235-295 (hob)
        l.run(WallId.BACK, "base-09", 70.0)           // 295-365
        l.atCenter(WallId.BACK, "appliance-06", 265.0, alignDepth = 60.0)
        l.atCenter(WallId.BACK, "appliance-02", 265.0)
        l.run(WallId.LEFT, "base-04")
        l.run(WallId.LEFT, "base-21")
        l.run(WallId.LEFT, "appliance-09")
        l.run(WallId.RIGHT, "base-04")
        l.run(WallId.RIGHT, "base-09")
        l.run(WallId.RIGHT, "base-04")
        l.corner("corner-12")
        l.corner("corner-12", backRight = true)
        l.run(WallId.BACK, "wall-06", 95.0)           //  60-155
        l.run(WallId.BACK, "wall-08", 80.0)           // 155-235
        l.skip(WallId.BACK, true, 60.0)               // hood zone
        l.run(WallId.BACK, "wall-06", 105.0)          // 295-400
        l.free("island", 230.0, 260.0)
        l.atCenter(WallId.FRONT, "windows-04", 230.0)
        return design(460.0, 380.0, NAVY, l.items)
    }

    private fun compact(): Design {
        val l = Layout(320.0, 280.0)
        l.run(WallId.BACK, "appliance-09")            //   0-60
        l.run(WallId.BACK, "base-04")                 //  60-120
        l.run(WallId.BACK, "base-sink")               // 120-200
        l.run(WallId.BACK, "base-04")                 // 200-260 (hob)
        l.run(WallId.BACK, "base-09", 60.0)           // 260-320
        l.atCenter(WallId.BACK, "appliance-06", 230.0, alignDepth = 60.0)
        l.atCenter(WallId.BACK, "appliance-02", 230.0)
        l.skip(WallId.BACK, true, 60.0)
        l.run(WallId.BACK, "wall-06")                 //  60-120
        l.run(WallId.BACK, "wall-08", 80.0)           // 120-200
        l.skip(WallId.BACK, true, 60.0)               // hood zone
        l.run(WallId.BACK, "wall-03", 60.0)           // 260-320
        // left wall (starts after the back run depth of 60)
        l.skip(WallId.LEFT, false, 60.0)
        l.run(WallId.LEFT, "base-04")
        l.run(WallId.LEFT, "base-09")
        l.run(WallId.LEFT, "base-21")
        l.run(WallId.LEFT, "tall-01")
        l.skip(WallId.LEFT, true, 60.0)
        l.run(WallId.LEFT, "wall-06")
        l.run(WallId.LEFT, "wall-06")
        l.run(WallId.LEFT, "wall-03")                 // stops before the tall unit
        // right wall
        l.skip(WallId.RIGHT, false, 60.0)
        l.run(WallId.RIGHT, "base-04")
        l.run(WallId.RIGHT, "base-02")
        l.run(WallId.RIGHT, "base-04")
        l.run(WallId.RIGHT, "base-24")
        l.skip(WallId.RIGHT, true, 60.0)
        l.run(WallId.RIGHT, "wall-06")
        l.run(WallId.RIGHT, "wall-06")
        l.run(WallId.RIGHT, "wall-06")
        l.atCenter(WallId.FRONT, "windows-01", 250.0)  // door
        l.atCenter(WallId.FRONT, "windows-03", 100.0)  // window
        l.free("tables-01", 160.0, 170.0)
        l.free("tables-07", 130.0, 112.0)
        l.free("tables-07", 190.0, 112.0)
        l.free("tables-07", 130.0, 228.0, 180.0)
        l.free("tables-07", 190.0, 228.0, 180.0)
        return design(320.0, 280.0, SAGE, l.items)
    }

    private fun glassGrid(): Design {
        val l = Layout(460.0, 340.0)
        l.corner("corner-20")                         // glass diagonal base corner
        l.run(WallId.BACK, "base-26")                 //  90-150
        l.run(WallId.BACK, "base-sink")               // 150-230
        l.run(WallId.BACK, "base-04")                 // 230-290 (hob)
        l.run(WallId.BACK, "base-27")                 // 290-350
        l.run(WallId.BACK, "appliance-09")            // 350-410
        l.run(WallId.BACK, "tall-06", 50.0)           // 410-460
        l.atCenter(WallId.BACK, "appliance-06", 260.0, alignDepth = 60.0)
        l.atCenter(WallId.BACK, "appliance-02", 260.0)
        l.corner("corner-06")                         // grid diagonal wall corner
        l.run(WallId.BACK, "wall-07", 90.0)           //  60-150
        l.run(WallId.BACK, "wall-08", 80.0)           // 150-230
        l.skip(WallId.BACK, true, 60.0)               // hood zone
        l.run(WallId.BACK, "wall-05", 60.0)           // 290-350
        // left wall
        l.run(WallId.LEFT, "base-26")
        l.run(WallId.LEFT, "base-09")
        l.run(WallId.LEFT, "base-04")
        l.run(WallId.LEFT, "base-26")
        l.run(WallId.LEFT, "base-02", 30.0)
        l.run(WallId.LEFT, "wall-05", 60.0)
        l.run(WallId.LEFT, "wall-08", 60.0)
        l.run(WallId.LEFT, "wall-07", 60.0)
        l.run(WallId.LEFT, "wall-05", 60.0)
        // right wall
        l.skip(WallId.RIGHT, false, 60.0)
        l.run(WallId.RIGHT, "base-04")
        l.run(WallId.RIGHT, "base-26")
        l.run(WallId.RIGHT, "base-09")
        l.run(WallId.RIGHT, "base-27")
        l.run(WallId.RIGHT, "base-04")
        l.skip(WallId.RIGHT, true, 60.0)
        l.run(WallId.RIGHT, "wall-07", 60.0)
        l.run(WallId.RIGHT, "wall-05", 60.0)
        l.run(WallId.RIGHT, "wall-08", 60.0)
        l.free("island", 230.0, 215.0)
        l.atCenter(WallId.FRONT, "windows-02", 230.0)  // glass door
        l.atCenter(WallId.FRONT, "windows-04", 130.0)
        l.atCenter(WallId.FRONT, "windows-03", 330.0)
        l.free("tables-06", 200.0, 282.0, 180.0)
        l.free("tables-06", 260.0, 282.0, 180.0)
        return design(460.0, 340.0, NAVY, l.items)
    }

    val empty: Template = Template("empty", "مشروع فارغ", 0) { Design() }

    /** The 5 examples shown in the welcome dialog and in the drawer. */
    val examples: List<Template> = listOf(
        Template("straight", "مطبخ مستقيم", 16) { straight() },
        Template("l-island", "مطبخ L مع جزيرة", 19) { lShaped() },
        Template("u-island", "مطبخ U مع جزيرة", 21) { uShaped() },
        Template("compact", "مطبخ صغير", 31) { compact() },
        Template("glass-grid", "مطبخ زجاج وشبك", 36) { glassGrid() }
    )

    val all: List<Template> = listOf(empty) + examples
}
