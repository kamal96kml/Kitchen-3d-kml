package com.kamal.kitchen3d.kml.data

/*
 * Data model, ported 1:1 from the Kitchen 3D KML specification.
 * ALL lengths are centimetres. Room coordinates: x = 0..roomW (left -> right),
 * z = 0..roomD (back wall -> front). (x, z) of an item is its CENTER.
 * rot: free angle in degrees; 0 faces +z, 90 faces +x, 180 faces -z, 270 faces -x.
 */

enum class FrontStyle { FLAT, SHAKER, SLATTED, GLASS, GRID }
enum class HandleStyle { BAR, KNOB, GOLA, EDGE, CUP, LONG, NONE }
enum class SinkStyle { STEEL, BLACK, CERAMIC, DOUBLE, FARMHOUSE }
enum class LengthUnit { CM, MM, INCH }
enum class Skybox { DARK, LIGHT, NONE }
enum class DragMode { ALL, SELECTED }
enum class GolaFinish { BLACK, WHITE, SILVER }

enum class WallId(val rotation: Int) {
    BACK(0), LEFT(90), FRONT(180), RIGHT(270)
}

/** Material editor adjustment for one part. scale 2.0 is neutral. */
data class MatAdj(
    val scale: Double = 2.0,          // 0.25..6
    val rotation: Double = 0.0,       // -360..360 degrees
    val offsetX: Double = 0.0,        // -100..100 %
    val offsetY: Double = 0.0,        // -100..100 %
    val tint: String = "#ffffff"      // multiplier colour
)

/** User photo texture stored inside the project JSON as a JPEG data URL. */
data class CustomTexture(
    val dataUrl: String,              // must start with "data:image/"
    val scale: Double = 1.0,          // 0.25..4
    val offsetX: Double = 0.0,        // -100..100 %
    val offsetY: Double = 0.0,
    val opacity: Double = 1.0         // 0.1..1
)

data class CameraState(
    val x: Double, val y: Double, val z: Double,
    val tx: Double, val ty: Double, val tz: Double
)

/** One placed item. */
data class Placed(
    val id: String,
    val type: String,
    val x: Double,
    val z: Double,
    val rot: Double = 0.0,
    val w: Double,
    val h: Double? = null,
    val d: Double? = null,
    val open: Double = 0.0,
    val lockedPos: Boolean? = null,
    val lockedRot: Boolean? = null,
    val lockedY: Boolean? = null,
    val sticky: Boolean? = null,
    val flip: Boolean? = null,
    val customColor: String? = null,
    val y: Double? = null,
    val mats: Map<String, String>? = null   // keys: cabinet/door/handle/worktop/plinth
) {
    val isSticky: Boolean get() = sticky ?: true
}

/** Wall opening cut by a door / window item. u0..u1 along the wall in cm, y0..y1 from floor. */
data class WallOpening(
    val itemId: String,
    val wall: WallId,
    val u0: Double, val u1: Double,
    val y0: Double, val y1: Double
)

/** Whole project state, including settings. Defaults = a NEW EMPTY project. */
data class Design(
    val roomW: Double = 440.0,
    val roomD: Double = 320.0,
    val roomH: Double = 260.0,

    val frontColor: String = "#0a7182",       // Door: base/tall fronts
    val topDoorColor: String = "#0a7182",     // Top Door: wall fronts
    val cabinetColor: String = "#f2f0eb",
    val glassColor: String = "#cfe0e2",
    val frontStyle: FrontStyle = FrontStyle.FLAT,
    val handleStyle: HandleStyle = HandleStyle.BAR,
    val handleColor: String = "#1c1c1e",
    val handleAlt: Boolean = false,
    val plinthColor: String = "#efece5",
    val legsColor: String = "#232428",
    val gridDoorColor: String = "#0a7182",
    val glassDoorColor: String = "#0a7182",

    val worktopThickness: Double = 4.0,
    val plinthHeight: Double = 10.0,
    val showPlinth: Boolean = true,
    val showLegs: Boolean = false,
    val topUnit: Boolean = false,
    val topUnitHeight: Double = 40.0,

    val ledEnabled: Boolean = true,
    val ledColor: String = "#ffd9a0",
    val ledBrightness: Int = 70,              // 0..100

    val sinkStyle: SinkStyle = SinkStyle.STEEL,
    val unit: LengthUnit = LengthUnit.CM,
    val skybox: Skybox = Skybox.LIGHT,
    val showDims: Boolean = false,
    val dimFont: Int = 16,                    // 10..30
    val rotateOpacity: Int = 100,             // 0..100
    val dragMode: DragMode = DragMode.SELECTED,

    val matAdj: Map<String, MatAdj> = emptyMap(),
    val customTextures: Map<String, CustomTexture> = emptyMap(),
    val camera: CameraState? = null,

    val worktop: String = "marble",
    val floor: String = "oak",
    val wallColor: String = "#e8dcc8",
    val wallpaper: String = "beige-leaf",
    val backsplash: String = "none",

    val items: List<Placed> = emptyList(),
    val priceOverrides: Map<String, Int> = emptyMap(),   // key "${type}@${w}"
    val worktopPricePerM: Int = 950,          // MAD per linear metre
    val tva: Boolean = true,                  // 20% VAT

    // --- Gola (Gap 3). The prompt requires separate base / wall+tall finishes and per-metre
    // pricing but defines no default price; 180 MAD/m is an editable assumption.
    val golaBaseFinish: GolaFinish = GolaFinish.BLACK,
    val golaWallFinish: GolaFinish = GolaFinish.BLACK,
    val golaPricePerM: Int = 180
)

object IdGen {
    private var counter = 0
    /** Ids look like `it-<base36 timestamp>-<counter>`. */
    fun next(): String {
        counter += 1
        return "it-" + java.lang.Long.toString(System.currentTimeMillis(), 36) + "-" + counter
    }
}

/** Formats a width the way the web version printed it inside priceOverrides keys (60.0 -> "60"). */
fun widthKey(w: Double): String =
    if (w == Math.floor(w) && !w.isInfinite()) w.toLong().toString() else w.toString()

fun priceKey(type: String, w: Double): String = "$type@${widthKey(w)}"
