package com.kamal.kitchen3d.kml.plan2d

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.sp
import com.kamal.kitchen3d.kml.catalog.Category
import com.kamal.kitchen3d.kml.catalog.Shape
import com.kamal.kitchen3d.kml.catalog.catalogOf
import com.kamal.kitchen3d.kml.corner.CornerGeometry
import com.kamal.kitchen3d.kml.corner.Placement
import com.kamal.kitchen3d.kml.corner.Pt
import com.kamal.kitchen3d.kml.corner.worldFootprint
import com.kamal.kitchen3d.kml.data.Design
import com.kamal.kitchen3d.kml.data.Units
import com.kamal.kitchen3d.kml.data.WallId
import com.kamal.kitchen3d.kml.ui.Glass
import com.kamal.kitchen3d.kml.ui.KitchenViewModel
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/** cm -> px transform that fits the room into the canvas. */
private class PlanXf(val s: Float, val ox: Float, val oz: Float) {
    fun x(cm: Double) = ox + cm.toFloat() * s
    fun z(cm: Double) = oz + cm.toFloat() * s
    fun toCmX(px: Float) = ((px - ox) / s).toDouble()
    fun toCmZ(px: Float) = ((px - oz) / s).toDouble()
}

private const val WALL_T = 12.0   // wall thickness, cm
private const val MARGIN = 96f

private fun xfFor(size: IntSize, d: Design): PlanXf {
    val s = min(
        (size.width - 2 * MARGIN) / (d.roomW.toFloat() + 2 * WALL_T.toFloat()),
        (size.height - 2 * MARGIN) / (d.roomD.toFloat() + 2 * WALL_T.toFloat())
    ).coerceAtLeast(0.1f)
    val ox = (size.width - d.roomW.toFloat() * s) / 2f
    val oz = (size.height - d.roomD.toFloat() * s) / 2f
    return PlanXf(s, ox, oz)
}

private fun polyPath(pts: List<Pt>, xf: PlanXf): Path {
    val p = Path()
    pts.forEachIndexed { i, q ->
        if (i == 0) p.moveTo(xf.x(q.x), xf.z(q.z)) else p.lineTo(xf.x(q.x), xf.z(q.z))
    }
    p.close()
    return p
}

private fun catColor(c: Category): Color = when (c) {
    Category.BASE -> Color(0xFFC9CED3)
    Category.WALL -> Color(0xFFDDE5EE)
    Category.CORNER -> Color(0xFFD3C6B4)
    Category.TALL -> Color(0xFFB8C2CC)
    Category.APPLIANCE -> Color(0xFFB9C7B6)
    Category.WINDOWS -> Color(0xFFBFE1F2)
    Category.TABLES, Category.FURNITURE -> Color(0xFFE3CDB0)
    else -> Color(0xFFD8D8DC)
}

/**
 * Top-down plan, native Canvas, cm-accurate. True corner polygons (L notch, pentagon, blind
 * rectangle with shaded blind zone), wall gaps at real openings, dimension lines, front ticks,
 * drag with 5 cm snap, red tint on collisions. Same state as 3D (one ViewModel).
 */
@Composable
fun Plan2D(vm: KitchenViewModel, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer()
    var size by remember { mutableStateOf(IntSize.Zero) }
    val dState = rememberUpdatedState(vm.design)
    val sizeState = rememberUpdatedState(size)
    val d = vm.design

    fun hit(px: Offset): String? {
        val dd = dState.value
        val xf = xfFor(sizeState.value, dd)
        val pt = Pt(xf.toCmX(px.x), xf.toCmZ(px.y))
        for (p in dd.items.asReversed()) {
            if (CornerGeometry.pointInPolygon(pt, worldFootprint(p))) return p.id
        }
        return null
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { size = it }
            .pointerInput(Unit) {
                detectTapGestures(onTap = { vm.select(hit(it)) })
            }
            .pointerInput(Unit) {
                var active = false
                detectDragGestures(
                    onDragStart = { start ->
                        val id = hit(start)
                        active = id != null &&
                            (dState.value.dragMode == com.kamal.kitchen3d.kml.data.DragMode.ALL ||
                                vm.moveMode || id == vm.selectedId)
                        if (id != null) {
                            if (active) vm.beginDrag(id) else vm.select(id)
                        }
                    },
                    onDragEnd = { if (active) vm.endDrag(); active = false },
                    onDragCancel = { if (active) vm.endDrag(); active = false }
                ) { change, drag ->
                    if (active) {
                        change.consume()
                        val xf = xfFor(sizeState.value, dState.value)
                        vm.dragBy((drag.x / xf.s).toDouble(), (drag.y / xf.s).toDouble())
                    }
                }
            }
    ) {
        if (size.width == 0) return@Canvas
        val xf = xfFor(size, d)
        drawRoom(d, xf)
        drawDims(d, xf, measurer)
        drawItems(vm, d, xf)
    }
}

private fun DrawScope.drawRoom(d: Design, xf: PlanXf) {
    val wallColor = Color(0xFF55585E)
    // Outer wall slab, then inner floor.
    drawRect(
        wallColor,
        topLeft = Offset(xf.x(-WALL_T), xf.z(-WALL_T)),
        size = Size((d.roomW + 2 * WALL_T).toFloat() * xf.s, (d.roomD + 2 * WALL_T).toFloat() * xf.s)
    )
    drawRect(
        Color(0xFFFAFAF7),
        topLeft = Offset(xf.x(0.0), xf.z(0.0)),
        size = Size(d.roomW.toFloat() * xf.s, d.roomD.toFloat() * xf.s)
    )
    // Real openings: gaps cut through the wall slab.
    for (o in Placement.wallOpenings(d)) {
        val gap = Color(0xFFBFE1F2)
        when (o.wall) {
            WallId.BACK -> drawRect(gap, Offset(xf.x(o.u0), xf.z(-WALL_T)), Size(((o.u1 - o.u0) * xf.s).toFloat(), WALL_T.toFloat() * xf.s))
            WallId.FRONT -> drawRect(gap, Offset(xf.x(o.u0), xf.z(d.roomD)), Size(((o.u1 - o.u0) * xf.s).toFloat(), WALL_T.toFloat() * xf.s))
            WallId.LEFT -> drawRect(gap, Offset(xf.x(-WALL_T), xf.z(o.u0)), Size(WALL_T.toFloat() * xf.s, ((o.u1 - o.u0) * xf.s).toFloat()))
            WallId.RIGHT -> drawRect(gap, Offset(xf.x(d.roomW), xf.z(o.u0)), Size(WALL_T.toFloat() * xf.s, ((o.u1 - o.u0) * xf.s).toFloat()))
        }
    }
}

private fun DrawScope.drawDims(d: Design, xf: PlanXf, measurer: androidx.compose.ui.text.TextMeasurer) {
    val col = Color(0xFF3A3A3C)
    val style = TextStyle(fontSize = 12.sp, color = col)
    val yTop = xf.z(-WALL_T) - 26f
    drawLine(col, Offset(xf.x(0.0), yTop), Offset(xf.x(d.roomW), yTop), 1.5f)
    drawLine(col, Offset(xf.x(0.0), yTop - 6f), Offset(xf.x(0.0), yTop + 6f), 1.5f)
    drawLine(col, Offset(xf.x(d.roomW), yTop - 6f), Offset(xf.x(d.roomW), yTop + 6f), 1.5f)
    val tw = Units.format(d.roomW, d.unit)
    val twSize = measurer.measure(tw, style).size
    drawText(measurer, tw, Offset((xf.x(0.0) + xf.x(d.roomW)) / 2f - twSize.width / 2f, yTop - twSize.height - 4f), style)

    val xLeft = xf.x(-WALL_T) - 26f
    drawLine(col, Offset(xLeft, xf.z(0.0)), Offset(xLeft, xf.z(d.roomD)), 1.5f)
    drawLine(col, Offset(xLeft - 6f, xf.z(0.0)), Offset(xLeft + 6f, xf.z(0.0)), 1.5f)
    drawLine(col, Offset(xLeft - 6f, xf.z(d.roomD)), Offset(xLeft + 6f, xf.z(d.roomD)), 1.5f)
    val dw = Units.format(d.roomD, d.unit)
    val dwSize = measurer.measure(dw, style).size
    drawText(measurer, dw, Offset(xLeft - dwSize.width - 8f, (xf.z(0.0) + xf.z(d.roomD)) / 2f - dwSize.height / 2f), style)
}

private fun DrawScope.drawItems(vm: KitchenViewModel, d: Design, xf: PlanXf) {
    val blocked = d.items.filter { Placement.isBlocked(it, d) }.map { it.id }.toSet()
    for (p in d.items) {
        val cat = catalogOf(p.type)
        val poly = worldFootprint(p, cat)
        val path = polyPath(poly, xf)
        val isBlocked = p.id in blocked
        drawPath(path, if (isBlocked) Color(0x66E5484D) else catColor(cat.cat))
        // Blind corner: shade the blind zone (the first 47% of the width, at the corner side).
        if (cat.shape == Shape.CORNER_BLIND) {
            val dep = p.d ?: cat.d
            val local = listOf(
                Pt(-p.w / 2, -dep / 2), Pt(-p.w / 2 + p.w * CornerGeometry.BLIND_DOOR, -dep / 2),
                Pt(-p.w / 2 + p.w * CornerGeometry.BLIND_DOOR, dep / 2), Pt(-p.w / 2, dep / 2)
            )
            drawPath(polyPath(CornerGeometry.toWorld(local, p.x, p.z, p.rot), xf), Color(0x33000000))
        }
        drawPath(path, if (isBlocked) Color(0xFFE5484D) else Color(0xFF55585E), style = Stroke(width = 1.5f))
        // Front direction tick: local +z rotated into the world.
        val r = Math.toRadians(p.rot)
        val len = min(p.w, p.d ?: cat.d) * 0.3
        drawLine(
            Color(0xFF55585E),
            Offset(xf.x(p.x), xf.z(p.z)),
            Offset(xf.x(p.x + sin(r) * len), xf.z(p.z + cos(r) * len)),
            2f
        )
        if (p.id == vm.selectedId) {
            drawPath(path, Glass.Purple, style = Stroke(width = 5f))
        }
    }
}
