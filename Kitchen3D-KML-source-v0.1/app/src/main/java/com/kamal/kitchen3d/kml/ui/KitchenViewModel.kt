package com.kamal.kitchen3d.kml.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.kamal.kitchen3d.kml.catalog.CatalogItem
import com.kamal.kitchen3d.kml.catalog.catalogOf
import com.kamal.kitchen3d.kml.corner.Placement
import com.kamal.kitchen3d.kml.corner.depth
import com.kamal.kitchen3d.kml.corner.isOpeningItem
import com.kamal.kitchen3d.kml.corner.worldFootprint
import com.kamal.kitchen3d.kml.data.Design
import com.kamal.kitchen3d.kml.data.History
import com.kamal.kitchen3d.kml.data.IdGen
import com.kamal.kitchen3d.kml.data.Placed
import com.kamal.kitchen3d.kml.data.Template
import com.kamal.kitchen3d.kml.data.WallId
import kotlin.math.roundToInt

enum class ViewMode(val label: String) { D2("2D"), D3("3D"), RENDER("render"), PT("PT") }
enum class PanelKind { NONE, ADD }
enum class MenuKind { NONE, VIEW, MORE }

/**
 * ONE state for 2D and 3D: every edit goes through [commit]-style functions that push to the
 * shared undo history (limit 50).
 */
class KitchenViewModel : ViewModel() {
    var design by mutableStateOf(Design()); private set
    var selectedId by mutableStateOf<String?>(null); private set
    var projectName by mutableStateOf("Kitchen 1")
    var mode by mutableStateOf(ViewMode.D2)
    var panel by mutableStateOf(PanelKind.NONE)
    var menu by mutableStateOf(MenuKind.NONE)
    var drawerOpen by mutableStateOf(false)
    var moveMode by mutableStateOf(false)
    var presentation by mutableStateOf(false)
    var toast by mutableStateOf<String?>(null); private set
    var canUndo by mutableStateOf(false); private set
    var canRedo by mutableStateOf(false); private set

    private val history = History<Design>(50)

    fun showToast(msg: String) { toast = msg }
    fun clearToast() { toast = null }

    private fun refreshHistory() { canUndo = history.canUndo; canRedo = history.canRedo }

    private fun apply(newDesign: Design, record: Boolean = true) {
        if (record) history.push(design)
        design = newDesign
        refreshHistory()
    }

    private fun fixSelection() {
        if (design.items.none { it.id == selectedId }) selectedId = null
    }

    /** Generic undoable edit (settings toggles etc.). */
    fun commit(f: (Design) -> Design) = apply(f(design))

    fun undo() { history.undo(design)?.let { design = it; fixSelection(); refreshHistory() } }
    fun redo() { history.redo(design)?.let { design = it; fixSelection(); refreshHistory() } }

    fun select(id: String?) { selectedId = id }

    fun loadTemplate(t: Template) {
        history.clear()
        design = t.build()
        selectedId = null
        refreshHistory()
    }

    fun newProject() = loadTemplate(com.kamal.kitchen3d.kml.data.Templates.empty)

    fun clearAll() {
        apply(design.copy(items = emptyList()))
        selectedId = null
    }

    // ------------------------------------------------------------------ placement
    fun addCatalogItem(c: CatalogItem): Boolean {
        val cand = Placed(IdGen.next(), c.type, 0.0, 0.0, 0.0, c.w)
        val spot = Placement.findFreeSpot(design, cand)
        if (spot == null) {
            showToast("ما لقيت حتى بلاصة فارغة لهاد الوحدة")
            return false
        }
        apply(design.copy(items = design.items + spot))
        selectedId = spot.id
        return true
    }

    fun duplicateSelected() {
        val p = design.items.firstOrNull { it.id == selectedId } ?: return
        var copy = p.copy(id = IdGen.next(), x = p.x + 20.0, z = p.z + 20.0)
        if (Placement.isBlocked(copy, design)) {
            copy = Placement.findFreeSpot(design, copy.copy(x = 0.0, z = 0.0)) ?: run {
                showToast("ما لقيت حتى بلاصة فارغة لهاد الوحدة"); return
            }
        }
        apply(design.copy(items = design.items + copy))
        selectedId = copy.id
    }

    fun deleteSelected() {
        val id = selectedId ?: return
        apply(design.copy(items = design.items.filter { it.id != id }))
        selectedId = null
    }

    /** Room resize: clamps items inside the new room; openings follow their wall. */
    fun setRoom(w: Double, d: Double, h: Double) {
        val nd = design.copy(roomW = w, roomD = d, roomH = h)
        val moved = nd.items.map { clampInside(it, nd) }
        apply(nd.copy(items = moved))
    }

    private fun clampInside(p: Placed, d: Design): Placed {
        val cat = catalogOf(p.type)
        val depth = p.depth(cat)
        if (isOpeningItem(cat)) {
            return when (Placement.wallOf(p.rot)) {
                WallId.BACK -> p.copy(z = depth / 2, x = p.x.coerceIn(p.w / 2, d.roomW - p.w / 2))
                WallId.FRONT -> p.copy(z = d.roomD - depth / 2, x = p.x.coerceIn(p.w / 2, d.roomW - p.w / 2))
                WallId.LEFT -> p.copy(x = depth / 2, z = p.z.coerceIn(p.w / 2, d.roomD - p.w / 2))
                WallId.RIGHT -> p.copy(x = d.roomW - depth / 2, z = p.z.coerceIn(p.w / 2, d.roomD - p.w / 2))
            }
        }
        val fp = worldFootprint(p, cat)
        var dx = 0.0
        var dz = 0.0
        val minX = fp.minOf { it.x }; val maxX = fp.maxOf { it.x }
        val minZ = fp.minOf { it.z }; val maxZ = fp.maxOf { it.z }
        if (minX < 0) dx = -minX else if (maxX > d.roomW) dx = d.roomW - maxX
        if (minZ < 0) dz = -minZ else if (maxZ > d.roomD) dz = d.roomD - maxZ
        return p.copy(x = p.x + dx, z = p.z + dz)
    }

    // ------------------------------------------------------------------ dragging (2D plan)
    private var dragId: String? = null
    private var rawX = 0.0
    private var rawZ = 0.0
    private var dragPushed = false

    fun beginDrag(id: String) {
        val p = design.items.firstOrNull { it.id == id } ?: return
        dragId = id; rawX = p.x; rawZ = p.z; dragPushed = false
        selectedId = id
    }

    /** dx/dz in cm. 5 cm grid snap, sticky wall snap (20 cm), collision blocks + slides. */
    fun dragBy(dx: Double, dz: Double) {
        val id = dragId ?: return
        val p = design.items.firstOrNull { it.id == id } ?: return
        if (p.lockedPos == true) return
        rawX += dx; rawZ += dz
        val cat = catalogOf(p.type)
        var cand = p.copy(x = snap5(rawX), z = snap5(rawZ))
        cand = if (isOpeningItem(cat)) {
            Placement.snapOpeningToWall(cand, design) ?: cand
        } else if (p.isSticky) stickToWalls(cand) else cand

        val chosen = when {
            !Placement.isBlocked(cand, design) -> cand
            // Slide along obstacles: try each axis alone.
            !Placement.isBlocked(cand.copy(z = p.z), design) -> cand.copy(z = p.z)
            !Placement.isBlocked(cand.copy(x = p.x), design) -> cand.copy(x = p.x)
            else -> return
        }
        if (chosen.x == p.x && chosen.z == p.z && chosen.rot == p.rot) return
        if (!dragPushed) { history.push(design); dragPushed = true; refreshHistory() }
        design = design.copy(items = design.items.map { if (it.id == id) chosen else it })
    }

    fun endDrag() { dragId = null }

    private fun snap5(v: Double) = (v / 5.0).roundToInt() * 5.0

    private fun stickToWalls(p: Placed): Placed {
        val fp = worldFootprint(p)
        val thr = 20.0
        var dx = 0.0
        var dz = 0.0
        val minX = fp.minOf { it.x }; val maxX = fp.maxOf { it.x }
        val minZ = fp.minOf { it.z }; val maxZ = fp.maxOf { it.z }
        if (minX in -thr..thr) dx = -minX
        else if (design.roomW - maxX in -thr..thr) dx = design.roomW - maxX
        if (minZ in -thr..thr) dz = -minZ
        else if (design.roomD - maxZ in -thr..thr) dz = design.roomD - maxZ
        return p.copy(x = p.x + dx, z = p.z + dz)
    }
}
