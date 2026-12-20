package com.kamal.kitchen3d.kml.data

import com.kamal.kitchen3d.kml.catalog.catalogOf
import org.json.JSONArray
import org.json.JSONObject

/**
 * Project JSON (also the `.kml` format: .kml is simply this JSON with a different extension).
 * Schema: see README. `version` is written on save and used by [migrate] on load so future
 * versions stay compatible. Parsing clamps every value to its legal range.
 */
object DesignJson {
    const val SCHEMA_VERSION = 1
    const val APP_ID = "Kitchen3DKML"

    // ------------------------------------------------------------------ write
    fun serialize(d: Design, pretty: Boolean = false): String {
        val o = toJson(d)
        return if (pretty) o.toString(2) else o.toString()
    }

    fun toJson(d: Design): JSONObject {
        val o = JSONObject()
        o.put("app", APP_ID)
        o.put("version", SCHEMA_VERSION)
        o.put("roomW", d.roomW); o.put("roomD", d.roomD); o.put("roomH", d.roomH)
        o.put("frontColor", d.frontColor); o.put("topDoorColor", d.topDoorColor)
        o.put("cabinetColor", d.cabinetColor); o.put("glassColor", d.glassColor)
        o.put("frontStyle", d.frontStyle.name.lowercase())
        o.put("handleStyle", d.handleStyle.name.lowercase())
        o.put("handleColor", d.handleColor); o.put("handleAlt", d.handleAlt)
        o.put("plinthColor", d.plinthColor); o.put("legsColor", d.legsColor)
        o.put("gridDoorColor", d.gridDoorColor); o.put("glassDoorColor", d.glassDoorColor)
        o.put("worktopThickness", d.worktopThickness); o.put("plinthHeight", d.plinthHeight)
        o.put("showPlinth", d.showPlinth); o.put("showLegs", d.showLegs)
        o.put("topUnit", d.topUnit); o.put("topUnitHeight", d.topUnitHeight)
        o.put("ledEnabled", d.ledEnabled); o.put("ledColor", d.ledColor)
        o.put("ledBrightness", d.ledBrightness)
        o.put("sinkStyle", d.sinkStyle.name.lowercase())
        o.put("unit", d.unit.name.lowercase())
        o.put("skybox", d.skybox.name.lowercase())
        o.put("showDims", d.showDims); o.put("dimFont", d.dimFont)
        o.put("rotateOpacity", d.rotateOpacity)
        o.put("dragMode", d.dragMode.name.lowercase())

        val adj = JSONObject()
        for ((k, v) in d.matAdj) {
            adj.put(k, JSONObject().put("scale", v.scale).put("rotation", v.rotation)
                .put("offsetX", v.offsetX).put("offsetY", v.offsetY).put("tint", v.tint))
        }
        o.put("matAdj", adj)

        val tex = JSONObject()
        for ((k, v) in d.customTextures) {
            tex.put(k, JSONObject().put("dataUrl", v.dataUrl).put("scale", v.scale)
                .put("offsetX", v.offsetX).put("offsetY", v.offsetY).put("opacity", v.opacity))
        }
        o.put("customTextures", tex)

        d.camera?.let {
            o.put("camera", JSONObject().put("x", it.x).put("y", it.y).put("z", it.z)
                .put("tx", it.tx).put("ty", it.ty).put("tz", it.tz))
        }

        o.put("worktop", d.worktop); o.put("floor", d.floor)
        o.put("wallColor", d.wallColor); o.put("wallpaper", d.wallpaper)
        o.put("backsplash", d.backsplash)

        val items = JSONArray()
        for (p in d.items) items.put(placedToJson(p))
        o.put("items", items)

        val po = JSONObject()
        for ((k, v) in d.priceOverrides) po.put(k, v)
        o.put("priceOverrides", po)
        o.put("worktopPricePerM", d.worktopPricePerM)
        o.put("tva", d.tva)
        o.put("golaBaseFinish", d.golaBaseFinish.name.lowercase())
        o.put("golaWallFinish", d.golaWallFinish.name.lowercase())
        o.put("golaPricePerM", d.golaPricePerM)
        return o
    }

    private fun placedToJson(p: Placed): JSONObject {
        val o = JSONObject()
        o.put("id", p.id); o.put("type", p.type)
        o.put("x", p.x); o.put("z", p.z); o.put("rot", p.rot); o.put("w", p.w)
        p.h?.let { o.put("h", it) }
        p.d?.let { o.put("d", it) }
        o.put("open", p.open)
        p.lockedPos?.let { o.put("lockedPos", it) }
        p.lockedRot?.let { o.put("lockedRot", it) }
        p.lockedY?.let { o.put("lockedY", it) }
        p.sticky?.let { o.put("sticky", it) }
        p.flip?.let { o.put("flip", it) }
        p.customColor?.let { o.put("customColor", it) }
        p.y?.let { o.put("y", it) }
        p.mats?.let { m ->
            val mo = JSONObject()
            for ((k, v) in m) mo.put(k, v)
            o.put("mats", mo)
        }
        return o
    }

    // ------------------------------------------------------------------ read
    /** Parses project JSON of any known version. Never throws for missing optional fields. */
    fun parse(text: String): Design {
        val raw = JSONObject(text)
        return fromJson(migrate(raw))
    }

    /**
     * Migration hook. v0 = the original web app's JSON (no `version`, `w` possibly missing on
     * items). Each step upgrades one version so old files always load.
     */
    fun migrate(o: JSONObject): JSONObject {
        var v = if (o.has("version")) o.optInt("version", 0) else 0
        if (v < 1) {
            val items = o.optJSONArray("items")
            if (items != null) {
                for (i in 0 until items.length()) {
                    val it = items.optJSONObject(i) ?: continue
                    if (!it.has("w") || it.isNull("w")) it.put("w", catalogOf(it.optString("type", "base-01")).w)
                    if (!it.has("id") || it.isNull("id")) it.put("id", IdGen.next())
                }
            }
            v = 1
        }
        o.put("version", v)
        return o
    }

    private fun JSONObject.dbl(k: String, def: Double) = if (has(k) && !isNull(k)) optDouble(k, def) else def
    private fun JSONObject.int(k: String, def: Int) = if (has(k) && !isNull(k)) optInt(k, def) else def
    private fun JSONObject.bool(k: String, def: Boolean) = if (has(k) && !isNull(k)) optBoolean(k, def) else def
    private fun JSONObject.str(k: String, def: String) = if (has(k) && !isNull(k)) optString(k, def) else def
    private fun JSONObject.dblOrNull(k: String): Double? = if (has(k) && !isNull(k)) optDouble(k) else null
    private fun JSONObject.boolOrNull(k: String): Boolean? = if (has(k) && !isNull(k)) optBoolean(k) else null
    private fun JSONObject.strOrNull(k: String): String? = if (has(k) && !isNull(k)) optString(k) else null

    private inline fun <reified T : Enum<T>> JSONObject.enm(k: String, def: T): T {
        val s = optString(k, "")
        return enumValues<T>().firstOrNull { it.name.equals(s, ignoreCase = true) } ?: def
    }

    private val hexRe = Regex("^#[0-9a-fA-F]{6}$")
    private fun hex(s: String, def: String) = if (hexRe.matches(s)) s else def

    fun fromJson(o: JSONObject): Design {
        val def = Design()
        val matAdj = LinkedHashMap<String, MatAdj>()
        o.optJSONObject("matAdj")?.let { m ->
            for (k in m.keys()) {
                val a = m.optJSONObject(k) ?: continue
                matAdj[k] = MatAdj(
                    scale = a.dbl("scale", 2.0).coerceIn(0.25, 6.0),
                    rotation = a.dbl("rotation", 0.0).coerceIn(-360.0, 360.0),
                    offsetX = a.dbl("offsetX", 0.0).coerceIn(-100.0, 100.0),
                    offsetY = a.dbl("offsetY", 0.0).coerceIn(-100.0, 100.0),
                    tint = hex(a.str("tint", "#ffffff"), "#ffffff")
                )
            }
        }
        val tex = LinkedHashMap<String, CustomTexture>()
        o.optJSONObject("customTextures")?.let { m ->
            for (k in m.keys()) {
                val t = m.optJSONObject(k) ?: continue
                val url = t.str("dataUrl", "")
                if (!url.startsWith("data:image/")) continue      // reject anything that is not an image
                tex[k] = CustomTexture(
                    dataUrl = url,
                    scale = t.dbl("scale", 1.0).coerceIn(0.25, 4.0),
                    offsetX = t.dbl("offsetX", 0.0).coerceIn(-100.0, 100.0),
                    offsetY = t.dbl("offsetY", 0.0).coerceIn(-100.0, 100.0),
                    opacity = t.dbl("opacity", 1.0).coerceIn(0.1, 1.0)
                )
            }
        }
        val cam = o.optJSONObject("camera")?.let {
            CameraState(it.dbl("x", 0.0), it.dbl("y", 0.0), it.dbl("z", 0.0),
                it.dbl("tx", 0.0), it.dbl("ty", 0.0), it.dbl("tz", 0.0))
        }
        val items = ArrayList<Placed>()
        o.optJSONArray("items")?.let { arr ->
            for (i in 0 until arr.length()) {
                val p = arr.optJSONObject(i) ?: continue
                items += placedFromJson(p)
            }
        }
        val overrides = LinkedHashMap<String, Int>()
        o.optJSONObject("priceOverrides")?.let { m ->
            for (k in m.keys()) overrides[k] = m.optInt(k, 0).coerceAtLeast(0)
        }
        return Design(
            roomW = o.dbl("roomW", def.roomW).coerceIn(100.0, 2000.0),
            roomD = o.dbl("roomD", def.roomD).coerceIn(100.0, 2000.0),
            roomH = o.dbl("roomH", def.roomH).coerceIn(200.0, 600.0),
            frontColor = hex(o.str("frontColor", def.frontColor), def.frontColor),
            topDoorColor = hex(o.str("topDoorColor", def.topDoorColor), def.topDoorColor),
            cabinetColor = hex(o.str("cabinetColor", def.cabinetColor), def.cabinetColor),
            glassColor = hex(o.str("glassColor", def.glassColor), def.glassColor),
            frontStyle = o.enm("frontStyle", def.frontStyle),
            handleStyle = o.enm("handleStyle", def.handleStyle),
            handleColor = hex(o.str("handleColor", def.handleColor), def.handleColor),
            handleAlt = o.bool("handleAlt", def.handleAlt),
            plinthColor = hex(o.str("plinthColor", def.plinthColor), def.plinthColor),
            legsColor = hex(o.str("legsColor", def.legsColor), def.legsColor),
            gridDoorColor = hex(o.str("gridDoorColor", def.gridDoorColor), def.gridDoorColor),
            glassDoorColor = hex(o.str("glassDoorColor", def.glassDoorColor), def.glassDoorColor),
            worktopThickness = o.dbl("worktopThickness", def.worktopThickness).coerceIn(1.0, 12.0),
            plinthHeight = o.dbl("plinthHeight", def.plinthHeight).coerceIn(0.0, 30.0),
            showPlinth = o.bool("showPlinth", def.showPlinth),
            showLegs = o.bool("showLegs", def.showLegs),
            topUnit = o.bool("topUnit", def.topUnit),
            topUnitHeight = o.dbl("topUnitHeight", def.topUnitHeight).coerceIn(10.0, 120.0),
            ledEnabled = o.bool("ledEnabled", def.ledEnabled),
            ledColor = hex(o.str("ledColor", def.ledColor), def.ledColor),
            ledBrightness = o.int("ledBrightness", def.ledBrightness).coerceIn(0, 100),
            sinkStyle = o.enm("sinkStyle", def.sinkStyle),
            unit = o.enm("unit", def.unit),
            skybox = o.enm("skybox", def.skybox),
            showDims = o.bool("showDims", def.showDims),
            dimFont = o.int("dimFont", def.dimFont).coerceIn(10, 30),
            rotateOpacity = o.int("rotateOpacity", def.rotateOpacity).coerceIn(0, 100),
            dragMode = o.enm("dragMode", def.dragMode),
            matAdj = matAdj,
            customTextures = tex,
            camera = cam,
            worktop = o.str("worktop", def.worktop),
            floor = o.str("floor", def.floor),
            wallColor = hex(o.str("wallColor", def.wallColor), def.wallColor),
            wallpaper = o.str("wallpaper", def.wallpaper),
            backsplash = o.str("backsplash", def.backsplash),
            items = items,
            priceOverrides = overrides,
            worktopPricePerM = o.int("worktopPricePerM", def.worktopPricePerM).coerceAtLeast(0),
            tva = o.bool("tva", def.tva),
            golaBaseFinish = o.enm("golaBaseFinish", def.golaBaseFinish),
            golaWallFinish = o.enm("golaWallFinish", def.golaWallFinish),
            golaPricePerM = o.int("golaPricePerM", def.golaPricePerM).coerceAtLeast(0)
        )
    }

    private fun placedFromJson(p: JSONObject): Placed {
        val type = p.str("type", "base-01")
        val mats = p.optJSONObject("mats")?.let { m ->
            val r = LinkedHashMap<String, String>()
            for (k in m.keys()) r[k] = m.optString(k)
            r
        }
        return Placed(
            id = p.str("id", IdGen.next()),
            type = type,
            x = p.dbl("x", 0.0),
            z = p.dbl("z", 0.0),
            rot = p.dbl("rot", 0.0),
            w = p.dbl("w", catalogOf(type).w).coerceIn(1.0, 1000.0),
            h = p.dblOrNull("h")?.coerceIn(1.0, 600.0),
            d = p.dblOrNull("d")?.coerceIn(1.0, 400.0),
            open = p.dbl("open", 0.0).coerceIn(0.0, 1.0),
            lockedPos = p.boolOrNull("lockedPos"),
            lockedRot = p.boolOrNull("lockedRot"),
            lockedY = p.boolOrNull("lockedY"),
            sticky = p.boolOrNull("sticky"),
            flip = p.boolOrNull("flip"),
            customColor = p.strOrNull("customColor"),
            y = p.dblOrNull("y"),
            mats = mats
        )
    }
}
