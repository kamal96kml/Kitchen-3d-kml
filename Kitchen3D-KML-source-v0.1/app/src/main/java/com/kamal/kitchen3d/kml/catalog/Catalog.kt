package com.kamal.kitchen3d.kml.catalog

/**
 * Public catalog API.
 * 156 visible items: Base 28 / Wall 32 / Corner 29 / Tall 21 / Appliances 17 / Windows+Doors 5 /
 * Tables+Stools 13 / Walls+Floor 5 / Other 6, plus 42 load-only legacy items.
 */
object Catalog {
    /** The 156 items shown in Add Unit, in category order. */
    val items: List<CatalogItem> by lazy {
        CatalogCabinets.baseItems + CatalogCabinets.wallItems + CatalogCabinets.cornerItems +
            CatalogCabinets.tallItems + CatalogOthers.appliances + CatalogOthers.windows +
            CatalogOthers.tables + CatalogOthers.wallsFloor + CatalogOthers.other
    }

    val legacy: List<CatalogItem> get() = LegacyCatalog.items

    /** The nine categories shown in Add Unit, in display order. */
    val categories: List<Category> = listOf(
        Category.BASE, Category.WALL, Category.CORNER, Category.TALL, Category.APPLIANCE,
        Category.WINDOWS, Category.TABLES, Category.WALLS, Category.OTHER
    )

    private val index: Map<String, CatalogItem> by lazy {
        val m = HashMap<String, CatalogItem>()
        for (i in legacy) m[i.type] = i
        for (i in items) m[i.type] = i
        m
    }

    fun byCategory(cat: Category): List<CatalogItem> = items.filter { it.cat == cat }

    fun find(type: String): CatalogItem? = index[type]
}

/** Falls back to base-01 silently for unknown types (old projects must always load). */
fun catalogOf(type: String): CatalogItem = Catalog.find(type) ?: Catalog.find("base-01")!!
