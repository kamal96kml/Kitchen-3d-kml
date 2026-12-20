package com.kamal.kitchen3d.kml.catalog

/*
 * Base 28, Wall 32, Corner 29, Tall 21. Names / codes / widths / heights / prices are literal
 * from the specification. Front layouts follow the Arabic names (see README "Choices where the
 * prompt was silent" for the few interpretations).
 */
internal object CatalogCabinets {

    private fun base(
        n: Int, w: Int, name: String, price: Int, fronts: List<FrontSpec>,
        variant: String? = null, worktop: Boolean = true
    ) = CatalogItem(
        type = keyOf("base", n), code = codeOf("BU", w, n), name = name, cat = Category.BASE,
        w = w.toDouble(), h = 85.0, d = 60.0, price = price, resizable = true,
        worktop = worktop, shape = Shape.CABINET, fronts = fronts, variant = variant
    )

    val baseItems: List<CatalogItem> = listOf(
        base(1, 20, "سفلية مفتوحة ضيقة 20", 1120, stack(opn(1.0, 1))),
        base(2, 40, "سفلية باب واحد 40", 1420, stack(door(1.0, 2, -1))),
        base(3, 40, "سفلية باب واحد 40 (مفصلة يمين)", 1420, stack(door(1.0, 2, 1))),
        base(4, 60, "سفلية بابين 60", 1890, stack(door(1.0, 1, -1, cols = 2))),
        base(5, 40, "سفلية 2 مجورة 40", 1590, stack(drw(0.5), drw(0.5))),
        base(6, 50, "سفلية مجر وباب 50", 1740, stack(drw(0.22), door(0.78, 1))),
        base(7, 40, "سفلية مجر صغير وباب 40", 1590, stack(drw(0.15), door(0.85, 1))),
        base(8, 40, "سفلية 3 مجورة 40", 1760, stack(drw(0.25), drw(0.25), drw(0.5))),
        base(9, 40, "سفلية 3 مجورة متساوية 40", 1760, stack(drw(), drw(), drw())),
        base(10, 40, "سفلية 4 مجورة 40", 1930, stack(drw(), drw(), drw(), drw())),
        base(11, 40, "سفلية 4 مجورة (كبير لتحت) 40", 1930, stack(drw(0.2), drw(0.2), drw(0.2), drw(0.4))),
        base(12, 40, "سفلية 3 مجورة (صغير لفوق) 40", 1760, stack(drw(0.2), drw(0.4), drw(0.4))),
        base(13, 40, "سفلية 5 مجورة 40", 2100, stack(drw(), drw(), drw(), drw(), drw())),
        base(14, 60, "سفلية مجر وبابين 60", 2060, stack(drw(0.15), door(0.85, 1, -1, cols = 2))),
        base(15, 40, "سفلية مفتوحة مقصوصة الزاوية 40", 1420, stack(opn(1.0, 2)), variant = "chamfer"),
        base(16, 40, "سفلية باب مقصوصة الزاوية 40", 1420, stack(door(1.0, 2, -1)), variant = "chamfer"),
        base(17, 40, "سفلية مفتوحة مدوّرة 40", 1420, stack(opn(1.0, 2)), variant = "rounded"),
        base(18, 60, "سفلية الفرن ومجر 60", 5600, stack(oven(0.78), drw(0.22)), worktop = false),
        base(19, 60, "سفلية الفرن ومجر 60 (شاكر)", 5800, stack(oven(0.78), drw(0.22)), "shaker", false),
        base(20, 60, "سفلية الفرن ومجر 60 (مخططة)", 5800, stack(oven(0.78), drw(0.22)), "slatted", false),
        base(21, 60, "سفلية بابين 60 (شاكر)", 1890, stack(door(1.0, 1, -1, cols = 2)), "shaker"),
        base(22, 60, "سفلية باب واحد 60 (شاكر)", 1720, stack(door(1.0, 2, -1)), "shaker"),
        base(23, 60, "سفلية بابين 60 (مخططة)", 1890, stack(door(1.0, 1, -1, cols = 2)), "slatted"),
        base(24, 60, "سفلية باب واحد 60 (مخططة)", 1720, stack(door(1.0, 2, -1)), "slatted"),
        base(25, 60, "سفلية 2 مجورة 60 (شاكر)", 1890, stack(drw(0.5), drw(0.5)), "shaker"),
        base(26, 60, "سفلية بابين زجاج 60", 2230, stack(glass(1.0, 2, -1, cols = 2)), "glass"),
        base(27, 60, "سفلية باب زجاج 60", 2030, stack(glass(1.0, 2, -1)), "glass"),
        base(28, 60, "سفلية 2 مجورة 60 (مخططة)", 1890, stack(drw(0.5), drw(0.5)), "slatted")
    )

    // ------------------------------------------------------------------ WALL (30 deep, top line 217)
    private fun wall(
        n: Int, w: Int, h: Int, name: String, price: Int, fronts: List<FrontSpec>,
        variant: String? = null
    ) = CatalogItem(
        type = keyOf("wall", n), code = codeOf("WU", w, n), name = name, cat = Category.WALL,
        w = w.toDouble(), h = h.toDouble(), d = 30.0, price = price,
        mountY = wallMount(h.toDouble()), resizable = true, worktop = false,
        shape = Shape.CABINET, fronts = fronts, variant = variant
    )

    val wallItems: List<CatalogItem> = listOf(
        wall(1, 20, 72, "علوية مفتوحة ضيقة 20", 860, stack(opn(1.0, 1))),
        wall(2, 20, 92, "علوية مفتوحة ضيقة طويلة 20", 860, stack(opn(1.0, 2))),
        wall(3, 40, 72, "علوية باب واحد 40", 1100, stack(door(1.0, 2, -1))),
        wall(4, 40, 72, "علوية باب شبكي 40", 1300, stack(grid(1.0, 2, -1)), "grid"),
        wall(5, 40, 72, "علوية باب زجاج 40", 1300, stack(glass(1.0, 2, -1)), "glass"),
        wall(6, 60, 72, "علوية بابين 60", 1480, stack(door(1.0, 2, -1, cols = 2))),
        wall(7, 60, 72, "علوية بابين شبك 60", 1750, stack(grid(1.0, 2, -1, cols = 2)), "grid"),
        wall(8, 60, 72, "علوية بابين زجاج 60", 1750, stack(glass(1.0, 2, -1, cols = 2)), "glass"),
        wall(9, 40, 72, "علوية بابين يطلعو 40", 1240, stack(flap(0.5), flap(0.5))),
        wall(10, 40, 72, "علوية باب يطلع + ثابت 40", 1240, stack(flap(0.5), fixedPanel(0.5))),
        wall(11, 40, 72, "علوية شبك يطلع ×2 40", 1460, stack(grid(0.5, lift = true), grid(0.5, lift = true)), "grid"),
        wall(12, 40, 72, "علوية شبك يطلع + ثابت 40", 1460, stack(grid(0.5, lift = true), fixedPanel(0.5)), "grid"),
        wall(13, 40, 72, "علوية باب + شبك يطلعو 40", 1460, stack(flap(0.5), grid(0.5, lift = true)), "grid"),
        wall(14, 40, 72, "علوية باب يطلع + شبك ثابت 40", 1460, stack(flap(0.5), grid(0.5, fixed = true)), "grid"),
        wall(15, 40, 72, "علوية شبك + باب يطلعو 40", 1460, stack(grid(0.5, lift = true), flap(0.5)), "grid"),
        wall(16, 40, 72, "علوية شبك يطلع + باب ثابت 40", 1460, stack(grid(0.5, lift = true), fixedPanel(0.5)), "grid"),
        wall(17, 40, 72, "علوية باب مقسوم 40", 1240, stack(door(0.5, 1, -1), door(0.5, 1, -1))),
        wall(18, 40, 32, "علوية مفتوحة قصيرة 40", 1100, stack(opn(1.0, 0))),
        wall(19, 40, 32, "علوية باب يطلع قصيرة 40", 1100, stack(flap(1.0))),
        wall(20, 40, 32, "علوية شبك يطلع قصيرة 40", 1300, stack(grid(1.0, 1, lift = true)), "grid"),
        wall(21, 40, 32, "علوية زجاج يطلع قصيرة 40", 1300, stack(glass(1.0, 1, lift = true)), "glass"),
        wall(22, 40, 92, "علوية طويلة باب + علوي 40", 1240, stack(flap(0.25), door(0.75, 2, -1))),
        wall(23, 40, 92, "علوية طويلة شبك + علوي 40", 1460, stack(flap(0.25), grid(0.75, 2, -1)), "grid"),
        wall(24, 40, 92, "علوية طويلة زجاج + علوي 40", 1460, stack(flap(0.25), glass(0.75, 2, -1)), "glass"),
        wall(25, 60, 92, "علوية طويلة بابين + علوي 60", 1620, stack(flap(0.25), door(0.75, 2, -1, cols = 2))),
        wall(26, 60, 92, "علوية طويلة شبك بابين + علوي 60", 1910, stack(flap(0.25), grid(0.75, 2, -1, cols = 2)), "grid"),
        wall(27, 60, 92, "علوية طويلة زجاج بابين + علوي 60", 1910, stack(flap(0.25), glass(0.75, 2, -1, cols = 2)), "glass"),
        wall(28, 30, 72, "علوية مفتوحة مقصوصة 30", 980, stack(opn(1.0, 1)), "chamfer"),
        wall(29, 30, 72, "علوية باب مقصوصة 30", 980, stack(door(1.0, 2, -1)), "chamfer"),
        wall(30, 30, 72, "علوية شبك مقصوصة 30", 1160, stack(grid(1.0, 2, -1)), "chamfer"),
        wall(31, 30, 72, "علوية زجاج مقصوصة 30", 1160, stack(glass(1.0, 2, -1)), "glass-chamfer"),
        wall(32, 30, 72, "علوية مفتوحة مدوّرة 30", 980, stack(opn(1.0, 1)), "rounded")
    )

    // ------------------------------------------------------------------ CORNER (true square footprints)
    private const val BASE_H = 85
    private const val WALL_H = 72
    private const val LONG_H = 92
    private const val TALL_H = 234

    private fun corner(
        n: Int, w: Int, h: Int, d: Int, name: String, shape: Shape, fronts: List<FrontSpec>,
        leg: Int, wallMounted: Boolean = false, tall: Boolean = false, variant: String? = null
    ) = CatalogItem(
        type = keyOf("corner", n), code = codeOf("CU", w, n), name = name, cat = Category.CORNER,
        w = w.toDouble(), h = h.toDouble(), d = d.toDouble(),
        price = cornerPrice(w.toDouble(), fronts),
        mountY = if (wallMounted) wallMount(h.toDouble()) else null,
        resizable = true, worktop = !wallMounted && !tall && h == BASE_H,
        shape = shape, fronts = fronts, variant = variant, leg = leg.toDouble()
    )

    val cornerItems: List<CatalogItem> = listOf(
        corner(1, 90, BASE_H, 90, "ركنية مائلة باب 90", Shape.CORNER_DIAG, stack(door(1.0, 2, -1)), 60),
        corner(2, 90, BASE_H, 90, "ركنية مائلة باب 90 (مفصلة يمين)", Shape.CORNER_DIAG, stack(door(1.0, 2, 1)), 60),
        corner(3, 90, BASE_H, 90, "ركنية مائلة بابين 90", Shape.CORNER_DIAG, stack(door(1.0, 2, -1, cols = 2)), 60),
        corner(4, 60, WALL_H, 60, "ركنية علوية مائلة باب 60", Shape.CORNER_DIAG, stack(door(1.0, 2, -1)), 30, wallMounted = true),
        corner(5, 60, WALL_H, 60, "ركنية علوية مائلة باب 60 (يمين)", Shape.CORNER_DIAG, stack(door(1.0, 2, 1)), 30, wallMounted = true),
        corner(6, 60, WALL_H, 60, "ركنية علوية مائلة شبك 60", Shape.CORNER_DIAG, stack(grid(1.0, 2, -1)), 30, wallMounted = true, variant = "grid"),
        corner(7, 60, WALL_H, 60, "ركنية علوية مائلة شبك 60 (يمين)", Shape.CORNER_DIAG, stack(grid(1.0, 2, 1)), 30, wallMounted = true, variant = "grid"),
        corner(8, 60, WALL_H, 60, "ركنية علوية مائلة بابين 60", Shape.CORNER_DIAG, stack(door(1.0, 2, -1, cols = 2)), 30, wallMounted = true),
        corner(9, 60, WALL_H, 60, "ركنية علوية مائلة شبك بابين 60", Shape.CORNER_DIAG, stack(grid(1.0, 2, -1, cols = 2)), 30, wallMounted = true, variant = "grid"),
        corner(10, 95, BASE_H, 95, "ركنية L بابين 95", Shape.CORNER_L, stack(door(1.0, 1, -1, cols = 2)), 60),
        corner(11, 95, BASE_H, 95, "ركنية L بابين مطوية 95", Shape.CORNER_L, stack(door(1.0, 1, -1, cols = 2)), 60, variant = "bifold"),
        corner(12, 60, WALL_H, 60, "ركنية علوية L بابين 60", Shape.CORNER_L, stack(door(1.0, 2, -1, cols = 2)), 30, wallMounted = true),
        corner(13, 60, WALL_H, 60, "ركنية علوية L شبك بابين 60", Shape.CORNER_L, stack(grid(1.0, 2, -1, cols = 2)), 30, wallMounted = true, variant = "grid"),
        corner(14, 60, WALL_H, 60, "ركنية علوية L بابين مطوية 60", Shape.CORNER_L, stack(door(1.0, 2, -1, cols = 2)), 30, wallMounted = true, variant = "bifold"),
        corner(15, 60, WALL_H, 60, "ركنية علوية L شبك مطوية 60", Shape.CORNER_L, stack(grid(1.0, 2, -1, cols = 2)), 30, wallMounted = true, variant = "grid-bifold"),
        corner(16, 60, LONG_H, 60, "ركنية علوية L طويلة بابين 60", Shape.CORNER_L, stack(door(1.0, 2, -1, cols = 2)), 30, wallMounted = true),
        corner(17, 60, LONG_H, 60, "ركنية علوية L طويلة شبك 60", Shape.CORNER_L, stack(grid(1.0, 2, -1, cols = 2)), 30, wallMounted = true, variant = "grid"),
        corner(18, 90, BASE_H, 90, "ركنية مائلة باب 90 (شاكر)", Shape.CORNER_DIAG, stack(door(1.0, 2, -1)), 60, variant = "shaker"),
        corner(19, 90, BASE_H, 90, "ركنية مائلة باب 90 (مخططة)", Shape.CORNER_DIAG, stack(door(1.0, 2, -1)), 60, variant = "slatted"),
        corner(20, 90, BASE_H, 90, "ركنية مائلة باب زجاج 90", Shape.CORNER_DIAG, stack(glass(1.0, 2, -1)), 60, variant = "glass"),
        corner(21, 90, BASE_H, 90, "ركنية مائلة باب 90 شاكر (يمين)", Shape.CORNER_DIAG, stack(door(1.0, 2, 1)), 60, variant = "shaker"),
        corner(22, 90, BASE_H, 90, "ركنية مائلة باب 90 مخططة (يمين)", Shape.CORNER_DIAG, stack(door(1.0, 2, 1)), 60, variant = "slatted"),
        corner(23, 90, BASE_H, 90, "ركنية مائلة زجاج 90 (يمين)", Shape.CORNER_DIAG, stack(glass(1.0, 2, 1)), 60, variant = "glass"),
        corner(24, 95, BASE_H, 95, "ركنية L بابين 95 (شاكر)", Shape.CORNER_L, stack(door(1.0, 1, -1, cols = 2)), 60, variant = "shaker"),
        corner(25, 90, BASE_H, 60, "ركنية عمياء باب 90", Shape.CORNER_BLIND, blindFronts(-1), 60),
        corner(26, 90, BASE_H, 60, "ركنية عمياء باب 90 (يمين)", Shape.CORNER_BLIND, blindFronts(1), 60),
        corner(27, 60, WALL_H, 30, "ركنية علوية عمياء باب 60", Shape.CORNER_BLIND, blindFronts(-1), 30, wallMounted = true),
        corner(28, 95, TALL_H, 95, "ركنية طويلة L بابين 95", Shape.CORNER_L, stack(door(0.5, 2, -1, cols = 2), door(0.5, 2, -1, cols = 2)), 60, tall = true),
        corner(29, 90, TALL_H, 90, "ركنية طويلة مائلة باب 90", Shape.CORNER_DIAG, stack(door(0.5, 3, -1), door(0.5, 3, -1)), 60, tall = true)
    )

    // ------------------------------------------------------------------ TALL
    private fun tall(
        n: Int, w: Int, h: Int, name: String, price: Int, fronts: List<FrontSpec>, variant: String? = null
    ) = CatalogItem(
        type = keyOf("tall", n), code = codeOf("TU", w, n), name = name, cat = Category.TALL,
        w = w.toDouble(), h = h.toDouble(), d = 60.0, price = price, resizable = true,
        worktop = false, shape = Shape.CABINET, fronts = fronts, variant = variant
    )

    private val T = 234

    val tallItems: List<CatalogItem> = listOf(
        tall(1, 60, T, "طويلة باب واحد 60", 3960, stack(door(1.0, 4, -1))),
        tall(2, 60, T, "طويلة بابين فوق بعض 60", 4160, stack(door(0.5, 2, -1), door(0.5, 2, -1))),
        tall(3, 60, T, "طويلة 3 أبواب 60", 4360, stack(door(1.0, 1), door(1.0, 1), door(1.0, 1))),
        tall(4, 60, T, "طويلة شبك + بابين 60", 5140, stack(grid(0.34, 1), door(0.33, 1), door(0.33, 1)), "grid"),
        tall(5, 60, T, "طويلة شبك مقسوم + أبواب 60", 5850, stack(grid(0.2, 1), grid(0.2, 1), door(0.3, 1), door(0.3, 1)), "grid"),
        tall(6, 60, T, "طويلة شبك كاملة مقسومة 60", 5850, stack(grid(0.25, 1), grid(0.25, 1), grid(0.25, 1), grid(0.25, 1)), "grid"),
        tall(7, 60, T, "طويلة باب + 2 مجورة 60", 4360, stack(door(0.6, 3, -1), drw(0.2), drw(0.2))),
        tall(8, 60, T, "طويلة بابين + 2 مجورة 60", 4560, stack(door(0.3, 2, -1), door(0.3, 2, -1), drw(0.2), drw(0.2))),
        tall(9, 80, T, "طويلة عريضة بابين + مجورة 80", 5000, stack(door(0.8, 3, -1, cols = 2), drw(0.2))),
        tall(10, 80, T, "طويلة عريضة 4 أبواب 80", 5000, stack(door(0.5, 2, -1, cols = 2), door(0.5, 2, -1, cols = 2))),
        tall(11, 60, T, "عمود الفرن وبابين 60", 6900, stack(door(0.36, 2), oven(0.24), door(0.40, 2))),
        tall(12, 60, T, "عمود الفرن ورف مفتوح 60", 7200, stack(opn(0.36, 2), oven(0.24), door(0.40, 2))),
        tall(13, 60, T, "عمود فرن وميكروويف ومجر 60", 8400, stack(opn(0.20, 1), mic(0.16), oven(0.24), drw(0.40))),
        tall(14, 60, T, "عمود فرن وميكروويف وباب 60", 8400, stack(opn(0.15, 1), mic(0.16), oven(0.24), door(0.45, 2))),
        tall(15, 60, T, "عمود فرن وميكروويف ومجورة 60", 8700, stack(opn(0.15, 1), mic(0.16), oven(0.24), drw(0.225), drw(0.225))),
        tall(16, 60, T, "عمود الفرن و2 مجورة 60", 7200, stack(door(0.40, 2), oven(0.24), drw(0.18), drw(0.18))),
        tall(17, 60, T, "عمود الفرن و3 مجورة 60", 7500, stack(door(0.40, 2), oven(0.24), drw(0.12), drw(0.12), drw(0.12))),
        tall(18, 60, 144, "عمود فرن قصير 60", 5900, stack(oven(0.42), drw(0.29), drw(0.29))),
        tall(19, 60, 123, "عمود ميكروويف قصير 60", 4200, stack(mic(0.30), door(0.70, 2))),
        tall(20, 60, 184, "عمود فرن وميكروويف متوسط 60", 7900, stack(mic(0.20), oven(0.30), door(0.50, 2))),
        tall(21, 60, 184, "عمود فرن وميكروويف ومجورة متوسط 60", 8200, stack(mic(0.20), oven(0.30), drw(0.25), drw(0.25)))
    )
}
