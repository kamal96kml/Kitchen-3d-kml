package com.kamal.kitchen3d.kml.catalog

/** Catalog category. ISLAND and FURNITURE exist only for the load-only legacy catalog. */
enum class Category(val key: String, val labelEn: String, val labelAr: String, val shown: Boolean = true) {
    BASE("base", "Base cabinet", "سفلية"),
    WALL("wall", "Wall cabinet", "علوية"),
    CORNER("corner", "Corner cabinet", "ركنية"),
    TALL("tall", "Tall cabinet", "طويلة"),
    APPLIANCE("appliance", "Appliances", "أجهزة"),
    WINDOWS("windows", "Windows, Doors", "نوافذ وأبواب"),
    TABLES("tables", "Tables, Stools", "طاولات وكراسي"),
    WALLS("walls", "Walls, Floor", "حيطان وأرضية"),
    OTHER("other", "Other", "أخرى"),
    ISLAND("island", "Island", "island", false),
    FURNITURE("furniture", "Furniture", "furniture", false);
}

enum class FrontKind { DOOR, DRAWER, GLASS, GRID, OPEN, OVEN, MICROWAVE, FLAP, FIXED }

enum class HandlePos { SIDE, TOP, NONE }

enum class Shape {
    CABINET, CORNER_DIAG, CORNER_L, CORNER_BLIND, HOOD, HOB, STOVE, WASHER, FRIDGE, DISHWASHER,
    MICROWAVE, TV, BOILER, TEAPOT, DOOR, WINDOW, TABLE, TABLE_ROUND, STOOL, CHAIR, SOFA,
    PANEL_WALL, PANEL_FLOOR, SHELF_UNIT, SHELF_BOARD, SIDE_PANEL, ROD, LEGACY;

    val isCorner: Boolean get() = this == CORNER_DIAG || this == CORNER_L || this == CORNER_BLIND
}

/**
 * One front on a cabinet body. x/y/w/h are fractions 0..1 of the cabinet body, y measured from
 * the BOTTOM of the body. hinge: -1 = left, +1 = right.
 *
 * `lift` and `fixed` are two small additions needed to express the catalog names that the
 * FrontKind list alone cannot: "grid that lifts up" (lift) and "fixed grid / fixed panel" (fixed).
 */
data class FrontSpec(
    val kind: FrontKind,
    val x: Double, val y: Double, val w: Double, val h: Double,
    val shelves: Int? = null,
    val handle: HandlePos? = null,
    val hinge: Int? = null,
    val lift: Boolean = false,
    val fixed: Boolean = false
)

data class CatalogItem(
    val type: String,
    val code: String,
    val name: String,            // Arabic
    val cat: Category,
    val w: Double, val h: Double, val d: Double,   // cm
    val price: Int,              // MAD at default width
    val mountY: Double? = null,  // bottom height for wall-mounted items, cm
    val resizable: Boolean = true,
    val worktop: Boolean = false, // joins the continuous worktop run
    val shape: Shape = Shape.CABINET,
    val fronts: List<FrontSpec> = emptyList(),
    val variant: String? = null, // shaker / slatted / glass / chamfer / rounded / bifold / pyramid ...
    val leg: Double? = null      // corner leg / run depth, cm
) {
    val isLegacy: Boolean get() = shape == Shape.LEGACY
    val shelfCount: Int get() = fronts.sumOf { it.shelves ?: 0 }
}

/** Wall cabinets share a common top line at 217 cm. */
fun wallMount(h: Double): Double = maxOf(60.0, 217.0 - h)

const val STANDARD_TALL_HEIGHT = 234.0
