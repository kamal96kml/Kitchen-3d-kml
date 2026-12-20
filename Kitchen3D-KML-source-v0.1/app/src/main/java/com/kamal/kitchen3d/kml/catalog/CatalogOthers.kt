package com.kamal.kitchen3d.kml.catalog

/*
 * Appliances 17, Windows/Doors 5, Tables/Stools 13, Walls/Floor 5, Other 6.
 * Sizes are W x H x D in cm. Where the specification gives only a width (e.g. hood heights),
 * the value chosen is listed in the README under "Choices where the prompt was silent".
 */
internal object CatalogOthers {

    private fun item(
        cat: Category, prefix: String, n: Int, w: Int, name: String,
        h: Double, d: Double, price: Int, shape: Shape,
        mountY: Double? = null, resizable: Boolean = false, worktop: Boolean = false,
        variant: String? = null, fronts: List<FrontSpec> = emptyList()
    ) = CatalogItem(
        type = keyOf(cat.key, n), code = codeOf(prefix, w, n), name = name, cat = cat,
        w = w.toDouble(), h = h, d = d, price = price, mountY = mountY,
        resizable = resizable, worktop = worktop, shape = shape, fronts = fronts, variant = variant
    )

    private fun ap(
        n: Int, w: Int, name: String, h: Double, d: Double, price: Int, shape: Shape,
        mountY: Double? = null, worktop: Boolean = false, variant: String? = null
    ) = item(Category.APPLIANCE, "AP", n, w, name, h, d, price, shape, mountY, false, worktop, variant)

    val appliances: List<CatalogItem> = listOf(
        ap(1, 60, "شفاط هرمي 60", 30.0, 60.0, 2200, Shape.HOOD, 150.0, variant = "pyramid"),
        ap(2, 60, "شفاط مدخنة 60", 35.0, 50.0, 2600, Shape.HOOD, 150.0, variant = "chimney"),
        ap(3, 60, "شفاط زجاج مائل 60", 30.0, 50.0, 2900, Shape.HOOD, 150.0, variant = "slanted"),
        ap(4, 60, "شفاط مسطح تحت الخزانة 60", 18.0, 43.0, 1500, Shape.HOOD, 168.0, variant = "flat"),
        ap(5, 54, "طاولة طهي زجاج 54", 2.0, 54.0, 2400, Shape.HOB, 89.0, variant = "glass"),
        ap(6, 54, "طاولة طهي غاز 54", 4.0, 54.0, 2100, Shape.HOB, 89.0, variant = "gas"),
        ap(7, 60, "فرن قائم بالغاز 60", 85.0, 60.0, 4800, Shape.STOVE),
        ap(8, 60, "غسالة ملابس 60", 85.0, 60.0, 4200, Shape.WASHER, worktop = true),
        ap(9, 60, "ثلاجة باب واحد طويلة 60", 202.0, 60.0, 5900, Shape.FRIDGE, variant = "single"),
        ap(10, 91, "ثلاجة بابين عريضة 91", 202.0, 60.0, 8900, Shape.FRIDGE, variant = "double"),
        ap(11, 60, "ثلاجة قصيرة 60", 150.0, 60.0, 4400, Shape.FRIDGE, variant = "short"),
        ap(12, 45, "غسالة أواني ضيقة 45", 85.0, 60.0, 3400, Shape.DISHWASHER, worktop = true),
        ap(13, 49, "ميكروويف 49", 27.0, 35.0, 1400, Shape.MICROWAVE, 90.0),
        ap(14, 57, "تلفاز حائطي 57 (أسود)", 33.0, 4.0, 1800, Shape.TV, 140.0, variant = "black"),
        ap(15, 57, "تلفاز حائطي 57 (فضي)", 33.0, 4.0, 1900, Shape.TV, 140.0, variant = "silver"),
        ap(16, 47, "سخان ماء 47", 80.0, 45.0, 2100, Shape.BOILER, 120.0),
        ap(17, 17, "براد / غلاية 17", 22.0, 17.0, 350, Shape.TEAPOT, 93.0)
    )

    private fun wd(
        n: Int, w: Int, name: String, h: Double, d: Double, price: Int, shape: Shape,
        mountY: Double?, variant: String? = null
    ) = item(Category.WINDOWS, "WD", n, w, name, h, d, price, shape, mountY, true, false, variant)

    val windows: List<CatalogItem> = listOf(
        wd(1, 60, "باب خشبي 60", 210.0, 5.0, 1900, Shape.DOOR, null, "wood"),
        wd(2, 60, "باب زجاج 60", 210.0, 5.0, 2300, Shape.DOOR, null, "glass"),
        wd(3, 80, "نافذة 80×120", 120.0, 5.0, 1400, Shape.WINDOW, 95.0),
        wd(4, 120, "نافذة كبيرة 120×150", 150.0, 5.0, 2200, Shape.WINDOW, 80.0),
        wd(5, 120, "نافذة كبيرة بإطار عريض 120×150", 150.0, 10.0, 2500, Shape.WINDOW, 80.0, "wide-frame")
    )

    private fun tb(
        n: Int, w: Int, name: String, h: Double, d: Double, price: Int, shape: Shape,
        resizable: Boolean = false, variant: String? = null
    ) = item(Category.TABLES, "TB", n, w, name, h, d, price, shape, null, resizable, false, variant)

    val tables: List<CatalogItem> = listOf(
        tb(1, 120, "طاولة مستطيلة 120×80", 75.0, 80.0, 1800, Shape.TABLE, resizable = true),
        tb(2, 120, "طاولة بيضاوية 120×80", 75.0, 80.0, 2100, Shape.TABLE_ROUND, variant = "oval"),
        tb(3, 100, "طاولة مربعة زجاج 100", 75.0, 100.0, 2300, Shape.TABLE, variant = "glass"),
        tb(4, 100, "طاولة مربعة خشب 100", 75.0, 100.0, 1950, Shape.TABLE, variant = "wood"),
        tb(5, 100, "طاولة مربعة معدن 100", 75.0, 100.0, 1700, Shape.TABLE, variant = "metal"),
        tb(6, 35, "كرسي بار عالي 35", 85.0, 35.0, 650, Shape.STOOL, variant = "bar"),
        tb(7, 32, "كرسي قصير مدوّر 32", 42.0, 32.0, 320, Shape.STOOL, variant = "round"),
        tb(8, 32, "كرسي قصير مربع 32", 42.0, 32.0, 300, Shape.STOOL, variant = "square"),
        tb(9, 32, "كرسي بار متوسط 32", 72.0, 32.0, 550, Shape.STOOL, variant = "mid"),
        tb(10, 46, "كرسي بظهر 46", 85.0, 46.0, 700, Shape.CHAIR, variant = "back"),
        tb(11, 40, "كرسي أكل 40 (خشب)", 90.0, 42.0, 450, Shape.CHAIR, variant = "wood"),
        tb(12, 40, "كرسي أكل 40 (مبطن)", 90.0, 42.0, 520, Shape.CHAIR, variant = "padded"),
        tb(13, 150, "أريكة 150", 77.0, 70.0, 4600, Shape.SOFA)
    )

    private fun wf(
        n: Int, w: Int, name: String, h: Double, d: Double, price: Int, shape: Shape,
        mountY: Double? = null, worktop: Boolean = false, variant: String? = null
    ) = item(Category.WALLS, "WF", n, w, name, h, d, price, shape, mountY, true, worktop, variant)

    val wallsFloor: List<CatalogItem> = listOf(
        wf(1, 50, "وحدة رفوف حائطية 50", 60.0, 25.0, 650, Shape.SHELF_UNIT, 140.0),
        wf(2, 120, "لوح حائطي 120×60", 60.0, 2.0, 480, Shape.PANEL_WALL, 95.0),
        wf(3, 40, "وحدة رفوف سفلية 40", 85.0, 40.0, 950, Shape.SHELF_UNIT, null, true, "base"),
        wf(4, 120, "لوح أرضية 120×60", 2.0, 60.0, 420, Shape.PANEL_FLOOR),
        wf(5, 50, "وحدة رفوف حائطية 50 (مقسومة)", 60.0, 25.0, 720, Shape.SHELF_UNIT, 140.0, false, "split")
    )

    private fun ot(
        n: Int, w: Int, name: String, h: Double, d: Double, price: Int, shape: Shape,
        mountY: Double?, resizable: Boolean = true
    ) = item(Category.OTHER, "OT", n, w, name, h, d, price, shape, mountY, resizable)

    val other: List<CatalogItem> = listOf(
        ot(1, 2, "لوح جانبي 50×50", 50.0, 50.0, 260, Shape.SIDE_PANEL, 140.0),
        ot(2, 60, "رف لوحي 60×60", 2.0, 60.0, 300, Shape.SHELF_BOARD, 150.0),
        ot(3, 60, "رف لوحي 60×30", 2.0, 30.0, 240, Shape.SHELF_BOARD, 150.0),
        ot(4, 40, "رف لوحي 40×60", 2.0, 60.0, 260, Shape.SHELF_BOARD, 150.0),
        ot(5, 120, "لوح فاصل 120×60", 60.0, 2.0, 480, Shape.PANEL_WALL, 95.0),
        ot(6, 4, "عمود تعليق 100", 100.0, 4.0, 220, Shape.ROD, 120.0, resizable = false)
    )
}
