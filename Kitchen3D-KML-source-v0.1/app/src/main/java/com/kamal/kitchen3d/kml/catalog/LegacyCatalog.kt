package com.kamal.kitchen3d.kml.catalog

/**
 * 42-item LEGACY catalog. Kept ONLY so old saved projects / templates load; never shown in
 * "Add Unit". Fronts are inferred from the type name so legacy units still render as sensible
 * parametric cabinets.
 */
internal object LegacyCatalog {

    private fun fronts(type: String): List<FrontSpec> = when {
        type == "base-door2" || type == "wall-door2" -> stack(door(1.0, 1, -1, cols = 2))
        type == "base-door" || type == "wall-door" || type == "tall-pantry" -> stack(door(1.0, 2, -1))
        type == "base-drawers2" -> stack(drw(), drw())
        type == "base-drawers" -> stack(drw(), drw(), drw())
        type == "base-sink" -> stack(door(1.0, 1, -1, cols = 2))
        type == "base-corner" || type == "wall-corner" -> stack(door(1.0, 1, -1, cols = 2))
        type == "base-open" || type == "wall-open" -> stack(opn(1.0, 1))
        type == "base-bottle" -> stack(drw())
        type == "base-glass" || type == "wall-glass" || type == "tall-glass" -> stack(glass(1.0, 2, -1))
        type == "base-grid" || type == "wall-grid" -> stack(grid(1.0, 2, -1))
        type == "wall-flap" -> stack(flap(1.0))
        type == "tall-oven" -> stack(door(0.36, 2), oven(0.24), door(0.40, 2))
        type == "tall-broom" -> stack(door(1.0, 3, -1))
        type == "hob-oven" -> stack(oven(0.78), drw(0.22))
        else -> emptyList()
    }

    private fun leg(
        type: String, code: String, cat: Category, w: Int, h: Int, d: Int, price: Int,
        mountY: Int? = null, worktop: Boolean = false
    ) = CatalogItem(
        type = type, code = code, name = code, cat = cat,
        w = w.toDouble(), h = h.toDouble(), d = d.toDouble(), price = price,
        mountY = mountY?.toDouble(), resizable = true, worktop = worktop,
        shape = Shape.LEGACY, fronts = fronts(type)
    )

    val items: List<CatalogItem> = listOf(
        // base (10)
        leg("base-door", "BU1D", Category.BASE, 60, 86, 56, 1450, worktop = true),
        leg("base-door2", "BU2D", Category.BASE, 80, 86, 56, 1750, worktop = true),
        leg("base-drawers", "BU3DR", Category.BASE, 60, 86, 56, 2100, worktop = true),
        leg("base-drawers2", "BU2DR", Category.BASE, 60, 86, 56, 2300, worktop = true),
        leg("base-sink", "BUSK", Category.BASE, 80, 86, 56, 2600, worktop = true),
        leg("base-corner", "BUC", Category.BASE, 90, 86, 90, 2400, worktop = true),
        leg("base-open", "BUOP", Category.BASE, 60, 86, 56, 1100, worktop = true),
        leg("base-bottle", "BUBT", Category.BASE, 30, 86, 56, 950, worktop = true),
        leg("base-glass", "BUGL", Category.BASE, 60, 86, 56, 1750, worktop = true),
        leg("base-grid", "BUGR", Category.BASE, 60, 86, 56, 1650, worktop = true),
        // wall (7)
        leg("wall-door", "WU1D", Category.WALL, 60, 72, 35, 1150, 145),
        leg("wall-door2", "WU2D", Category.WALL, 80, 72, 35, 1400, 145),
        leg("wall-glass", "WUGL", Category.WALL, 60, 72, 35, 1500, 145),
        leg("wall-open", "WUOP", Category.WALL, 60, 72, 35, 800, 145),
        leg("wall-flap", "WUFL", Category.WALL, 80, 48, 35, 1350, 169),
        leg("wall-grid", "WUGR", Category.WALL, 60, 72, 35, 1450, 145),
        leg("wall-corner", "WUC", Category.WALL, 65, 72, 65, 1600, 145),
        // tall (4)
        leg("tall-pantry", "TU2D", Category.TALL, 60, 210, 56, 3200),
        leg("tall-oven", "TUOV", Category.TALL, 60, 210, 56, 6900),
        leg("tall-broom", "TUBR", Category.TALL, 40, 210, 56, 2400),
        leg("tall-glass", "TUGL", Category.TALL, 60, 210, 40, 3800),
        // appliances (9)
        leg("fridge", "FR", Category.APPLIANCE, 70, 190, 65, 6500),
        leg("fridge-single", "FR1", Category.APPLIANCE, 60, 185, 62, 4900),
        leg("hob-oven", "HOB", Category.APPLIANCE, 60, 86, 60, 4800),
        leg("dishwasher", "DW", Category.APPLIANCE, 60, 86, 60, 3900),
        leg("washer", "WM", Category.APPLIANCE, 60, 86, 60, 4200),
        leg("hood", "HOOD", Category.APPLIANCE, 60, 70, 45, 2200, 160),
        leg("microwave", "MW", Category.APPLIANCE, 50, 32, 35, 1400, 150),
        leg("tv", "TV", Category.APPLIANCE, 110, 65, 8, 3200, 130),
        leg("heater", "WH", Category.APPLIANCE, 45, 80, 45, 2100, 140),
        // island + furniture (8)
        leg("island", "ISL", Category.ISLAND, 150, 90, 90, 5200, worktop = true),
        leg("island-sink", "ISLSK", Category.ISLAND, 180, 90, 90, 7400, worktop = true),
        leg("table", "TBL", Category.FURNITURE, 130, 75, 80, 1800),
        leg("round-table", "RTBL", Category.FURNITURE, 105, 75, 105, 2100),
        leg("stool", "STL", Category.FURNITURE, 42, 76, 42, 550),
        leg("chair", "CHR", Category.FURNITURE, 45, 85, 50, 450),
        leg("sofa", "SFA", Category.FURNITURE, 180, 85, 85, 5400),
        leg("plant", "PLT", Category.FURNITURE, 40, 110, 40, 300),
        // openings + misc (4)
        leg("window", "WIN", Category.WINDOWS, 120, 110, 10, 1600, 105),
        leg("door", "DOR", Category.WINDOWS, 90, 210, 10, 1900),
        leg("shelf", "SHF", Category.OTHER, 80, 30, 26, 450, 160),
        leg("rod", "ROD", Category.OTHER, 80, 12, 12, 250, 138)
    )
}
