package com.kamal.kitchen3d.kml.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kamal.kitchen3d.kml.catalog.Catalog
import com.kamal.kitchen3d.kml.catalog.CatalogItem
import com.kamal.kitchen3d.kml.catalog.Category
import com.kamal.kitchen3d.kml.catalog.FrontKind
import com.kamal.kitchen3d.kml.catalog.HandlePos
import com.kamal.kitchen3d.kml.catalog.Shape
import com.kamal.kitchen3d.kml.corner.CornerGeometry
import com.kamal.kitchen3d.kml.corner.Pt

@Composable
fun panelWidth(fraction: Float, maxDp: Int): Dp {
    val w = LocalConfiguration.current.screenWidthDp
    return minOf((w * fraction).dp, maxDp.dp)
}

/** Round 36dp glass chip with an icon (back / close in panel headers). */
@Composable
fun ChipIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, desc: String, onClick: () -> Unit) {
    Box(
        Modifier.size(36.dp).glassChip().clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Icon(icon, contentDescription = desc, tint = Glass.Ink, modifier = Modifier.size(20.dp)) }
}

@Composable
fun PanelHeader(title: String, onBack: (() -> Unit)?, onClose: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(start = 16.dp, end = 12.dp, top = 14.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            ChipIcon(Icons.Outlined.ArrowBack, "رجوع", onBack)
            Spacer(Modifier.width(10.dp))
        }
        Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Glass.Ink, modifier = Modifier.weight(1f), maxLines = 1)
        ChipIcon(Icons.Outlined.Close, "إغلاق", onClose)
    }
    Box(Modifier.fillMaxWidth().height(1.dp).background(Glass.Hairline))
}

/**
 * Add Unit: category list (EN + AR + count) -> single-column item list with LARGE native
 * previews. No search box here (search lives only in the material library).
 * Tap places the item at a collision-free spot. Long-press-drag placement is Phase 1.
 */
@Composable
fun AddUnitPanel(vm: KitchenViewModel, modifier: Modifier = Modifier) {
    var category by remember { mutableStateOf<Category?>(null) }
    val cat = category
    val width = if (cat == null) panelWidth(0.72f, 320) else panelWidth(0.78f, 340)
    Column(
        modifier
            .width(width)
            .glass(RoundedCornerShape(Glass.PanelRadius), strong = true)
    ) {
        PanelHeader(
            title = if (cat == null) "Add Unit" else cat.labelEn + " · " + cat.labelAr,
            onBack = if (cat == null) null else ({ category = null }),
            onClose = { vm.panel = PanelKind.NONE }
        )
        if (cat == null) {
            LazyColumn(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(Catalog.categories) { c ->
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                            .background(Color(0x66FFFFFF)).clickable { category = c }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(c.labelEn, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Glass.Ink)
                            Text(c.labelAr, fontSize = 14.sp, color = Glass.InkSoft)
                        }
                        Text(Catalog.byCategory(c).size.toString(), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Glass.Ink)
                    }
                }
            }
        } else {
            val list = remember(cat) { Catalog.byCategory(cat) }
            LazyColumn(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(list, key = { it.type }) { item ->
                    ItemRow(item) {
                        if (vm.addCatalogItem(item)) vm.showToast(item.name)
                    }
                }
            }
        }
    }
}

@Composable
private fun ItemRow(item: CatalogItem, onClick: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
            .background(Color(0x66FFFFFF)).clickable(onClick = onClick).padding(10.dp)
    ) {
        ItemPreview(item, Modifier.fillMaxWidth().height(116.dp))
        Spacer(Modifier.height(8.dp))
        Text(item.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Glass.Ink)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(item.code, fontSize = 12.sp, color = Glass.InkSoft)
            Text("${fmt(item.w)}×${fmt(item.h)}×${fmt(item.d)} cm", fontSize = 12.sp, color = Glass.InkSoft)
        }
        Text("${item.price} MAD", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Glass.Ink)
    }
}

private fun fmt(v: Double) = if (v == Math.floor(v)) v.toLong().toString() else v.toString()

private val BODY = Color(0xFFB9BDC3)
private val FRONT = Color(0xFFEAECEF)
private val LINE = Color(0xFF3A3A3C)
private val WORKTOP = Color(0xFF1C1C1E)

/**
 * Preview drawn natively from the item's own definition: grey body, black worktop, fronts and
 * handles simplified. Corners show their TRUE footprint (L notch, pentagon, blind with the
 * blind part shaded) from the shared CornerGeometry module.
 */
@Composable
fun ItemPreview(item: CatalogItem, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        when {
            item.shape.isCorner -> drawFootprint(item)
            item.h < 5.0 -> drawTopView(item)
            else -> drawElevation(item)
        }
    }
}

private fun DrawScope.drawFootprint(item: CatalogItem) {
    val poly = CornerGeometry.localFootprint(item.shape, item.w, item.d, item.leg)
    val pad = 10f
    val s = minOf((size.width - 2 * pad) / item.w.toFloat(), (size.height - 2 * pad) / item.d.toFloat())
    val ox = (size.width - item.w.toFloat() * s) / 2f
    val oy = (size.height - item.d.toFloat() * s) / 2f
    fun px(p: Pt) = Offset(ox + (p.x.toFloat() + item.w.toFloat() / 2f) * s, oy + (p.z.toFloat() + item.d.toFloat() / 2f) * s)
    val path = Path()
    poly.forEachIndexed { i, p -> val o = px(p); if (i == 0) path.moveTo(o.x, o.y) else path.lineTo(o.x, o.y) }
    path.close()
    drawPath(path, if (item.worktop) WORKTOP else BODY)
    if (item.worktop) {
        // Inset lighter body so the black worktop reads as an edge band.
        drawPath(path, Color(0x40FFFFFF))
    }
    if (item.shape == Shape.CORNER_BLIND) {
        val hw = item.w / 2
        val hd = item.d / 2
        val blind = listOf(
            Pt(-hw, -hd), Pt(-hw + item.w * CornerGeometry.BLIND_DOOR, -hd),
            Pt(-hw + item.w * CornerGeometry.BLIND_DOOR, hd), Pt(-hw, hd)
        )
        val bp = Path()
        blind.forEachIndexed { i, p -> val o = px(p); if (i == 0) bp.moveTo(o.x, o.y) else bp.lineTo(o.x, o.y) }
        bp.close()
        drawPath(bp, Color(0x55000000))
    }
    drawPath(path, LINE, style = Stroke(width = 3f))
    // Door faces: draw the inside edges as thick lines (what the user stands in front of).
    val faceColor = Color(0xFF0A7182)
    when (item.shape) {
        Shape.CORNER_L -> {
            val a = px(poly[2]); val b = px(poly[3]); val c = px(poly[4])
            drawLine(faceColor, a, b, 6f); drawLine(faceColor, b, c, 6f)
        }
        Shape.CORNER_DIAG -> drawLine(faceColor, px(poly[2]), px(poly[3]), 6f)
        else -> {
            val a = px(Pt(-item.w / 2 + item.w * (CornerGeometry.BLIND_DOOR + CornerGeometry.BLIND_FILLER), item.d / 2))
            val b = px(Pt(item.w / 2, item.d / 2))
            drawLine(faceColor, a, b, 6f)
        }
    }
}

private fun DrawScope.drawTopView(item: CatalogItem) {
    val pad = 10f
    val s = minOf((size.width - 2 * pad) / item.w.toFloat(), (size.height - 2 * pad) / item.d.toFloat())
    val w = item.w.toFloat() * s
    val d = item.d.toFloat() * s
    val tl = Offset((size.width - w) / 2f, (size.height - d) / 2f)
    drawRect(BODY, tl, Size(w, d))
    drawRect(LINE, tl, Size(w, d), style = Stroke(width = 3f))
}

private fun DrawScope.drawElevation(item: CatalogItem) {
    val pad = 10f
    val wt = if (item.worktop) 4.0 else 0.0
    val totalH = item.h + wt
    val s = minOf((size.width - 2 * pad) / item.w.toFloat(), (size.height - 2 * pad) / totalH.toFloat())
    val w = item.w.toFloat() * s
    val h = item.h.toFloat() * s
    val left = (size.width - w) / 2f
    val bottom = size.height - (size.height - (totalH.toFloat() * s)) / 2f
    val top = bottom - h
    drawRect(BODY, Offset(left, top), Size(w, h))
    if (item.worktop) drawRect(WORKTOP, Offset(left - 2f, top - wt.toFloat() * s), Size(w + 4f, wt.toFloat() * s))
    val inset = 2f
    for (f in item.fronts) {
        val fx = left + f.x.toFloat() * w
        val fw = f.w.toFloat() * w
        val fh = f.h.toFloat() * h
        val fy = top + (1f - (f.y.toFloat() + f.h.toFloat())) * h
        val tlF = Offset(fx + inset, fy + inset)
        val sz = Size(fw - 2 * inset, fh - 2 * inset)
        val fill = when (f.kind) {
            FrontKind.OVEN, FrontKind.MICROWAVE -> Color(0xFF26262A)
            FrontKind.GLASS -> Color(0xFFCFE0E2)
            FrontKind.OPEN -> Color(0xFF8D9197)
            else -> FRONT
        }
        drawRect(fill, tlF, sz)
        drawRect(LINE, tlF, sz, style = Stroke(width = 1.5f))
        if (f.kind == FrontKind.GRID) {
            val n = 4
            for (i in 1 until n) {
                val xx = tlF.x + sz.width * i / n
                drawLine(LINE, Offset(xx, tlF.y), Offset(xx, tlF.y + sz.height), 1f)
                val yy = tlF.y + sz.height * i / n
                drawLine(LINE, Offset(tlF.x, yy), Offset(tlF.x + sz.width, yy), 1f)
            }
        }
        if (f.kind == FrontKind.OPEN || f.kind == FrontKind.GLASS || f.kind == FrontKind.GRID) {
            val shelves = f.shelves ?: 0
            for (i in 1..shelves) {
                val yy = tlF.y + sz.height * i / (shelves + 1)
                drawLine(LINE, Offset(tlF.x, yy), Offset(tlF.x + sz.width, yy), 2f)
            }
        }
        when (f.handle) {
            HandlePos.SIDE -> {
                val hx = if (f.hinge == 1) tlF.x + 10f else tlF.x + sz.width - 10f
                drawLine(LINE, Offset(hx, tlF.y + sz.height * 0.4f), Offset(hx, tlF.y + sz.height * 0.6f), 4f)
            }
            HandlePos.TOP -> {
                val cx = tlF.x + sz.width / 2f
                val hy = tlF.y + 10f
                drawLine(LINE, Offset(cx - sz.width * 0.2f, hy), Offset(cx + sz.width * 0.2f, hy), 4f)
            }
            else -> Unit
        }
    }
    if (item.fronts.isEmpty()) {
        // Appliances / furniture: simple silhouette from w x h.
        drawRect(LINE, Offset(left, top), Size(w, h), style = Stroke(width = 3f))
    } else {
        drawRect(LINE, Offset(left, top), Size(w, h), style = Stroke(width = 3f))
    }
    if (item.mountY != null && item.cat == Category.WALL) {
        // Wall units get a thin mounting rail hint at the top.
        drawLine(LINE, Offset(left, top), Offset(left + w, top), 4f)
    }
}
