package com.kamal.kitchen3d.kml.materials

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.util.LruCache
import androidx.core.graphics.ColorUtils
import java.util.Random

/**
 * Lazily renders a procedural material to a Bitmap and caches it (LRU, ~24 MB).
 * Nothing is generated at startup: the library grid and the 3D engine ask for bitmaps on demand.
 */
object MaterialTextures {
    private val cache = object : LruCache<String, Bitmap>(24 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }

    fun bitmap(def: MaterialDef, size: Int = 256): Bitmap {
        val key = def.id + "@" + size
        cache.get(key)?.let { return it }
        val bmp = render(def, size)
        cache.put(key, bmp)
        return bmp
    }

    private fun hsl(h: Float, s: Float, l: Float): Int =
        ColorUtils.HSLToColor(floatArrayOf(h, s.coerceIn(0f, 1f), l.coerceIn(0f, 1f)))

    fun baseColor(def: MaterialDef): Int = hsl(def.hue, def.sat, def.light)

    private fun render(def: MaterialDef, n: Int): Bitmap {
        val bmp = Bitmap.createBitmap(n, n, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val rnd = Random(def.seed)
        val base = baseColor(def)
        val dark = hsl(def.hue, def.sat, def.light * 0.72f)
        val light = hsl(def.hue, def.sat * 0.9f, (def.light * 1.18f).coerceAtMost(0.97f))
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        c.drawColor(base)
        val f = n.toFloat()
        when (def.pattern) {
            MatPattern.PLAIN -> Unit
            MatPattern.NOISE -> {
                repeat(n * 14) {
                    p.color = if (rnd.nextBoolean()) dark else light
                    p.alpha = 20 + rnd.nextInt(50)
                    c.drawCircle(rnd.nextFloat() * f, rnd.nextFloat() * f, 0.6f + rnd.nextFloat() * 1.2f, p)
                }
            }
            MatPattern.GRANITE -> {
                repeat(n * 40) {
                    p.color = when (rnd.nextInt(3)) { 0 -> dark; 1 -> light; else -> 0xFF111111.toInt() }
                    p.alpha = 70 + rnd.nextInt(120)
                    c.drawCircle(rnd.nextFloat() * f, rnd.nextFloat() * f, 0.5f + rnd.nextFloat() * 1.6f, p)
                }
            }
            MatPattern.WOOD -> {
                p.style = Paint.Style.STROKE
                for (i in 0 until n / 3) {
                    p.color = if (i % 2 == 0) dark else light
                    p.alpha = 35 + rnd.nextInt(50)
                    p.strokeWidth = 0.8f + rnd.nextFloat() * 2f
                    val y0 = rnd.nextFloat() * f
                    val amp = rnd.nextFloat() * 6f
                    val path = Path().apply {
                        moveTo(0f, y0)
                        var x = 0f
                        while (x < f) { x += 16f; lineTo(x, y0 + Math.sin(x * 0.05 + i).toFloat() * amp) }
                    }
                    c.drawPath(path, p)
                }
            }
            MatPattern.PLANKS -> {
                val rows = 6
                val ph = f / rows
                p.style = Paint.Style.FILL
                for (r in 0 until rows) {
                    val shade = if (r % 2 == 0) 0.95f else 1.05f
                    p.color = hsl(def.hue, def.sat, def.light * shade); p.alpha = 255
                    c.drawRect(0f, r * ph, f, (r + 1) * ph, p)
                    p.style = Paint.Style.STROKE
                    for (k in 0 until 6) {
                        p.color = dark; p.alpha = 30; p.strokeWidth = 1f
                        val yy = r * ph + rnd.nextFloat() * ph
                        c.drawLine(0f, yy, f, yy, p)
                    }
                    p.style = Paint.Style.FILL
                    p.color = 0xFF000000.toInt(); p.alpha = 90
                    c.drawRect(0f, r * ph, f, r * ph + 1.5f, p)
                    val joint = (rnd.nextFloat() * 0.6f + 0.2f) * f
                    c.drawRect(joint, r * ph, joint + 1.5f, (r + 1) * ph, p)
                }
            }
            MatPattern.MARBLE -> {
                p.style = Paint.Style.STROKE
                repeat(9) {
                    p.color = if (rnd.nextBoolean()) dark else 0xFF777777.toInt()
                    p.alpha = 40 + rnd.nextInt(60)
                    p.strokeWidth = 0.6f + rnd.nextFloat() * 1.8f
                    val path = Path()
                    var x = rnd.nextFloat() * f
                    var y = 0f
                    path.moveTo(x, y)
                    while (y < f) {
                        y += 12f + rnd.nextFloat() * 14f
                        x += (rnd.nextFloat() - 0.5f) * 40f
                        path.lineTo(x, y)
                    }
                    c.drawPath(path, p)
                }
            }
            MatPattern.TILE -> {
                val cells = 4
                val s = f / cells
                p.style = Paint.Style.STROKE
                p.color = dark; p.strokeWidth = 3f; p.alpha = 200
                for (i in 0..cells) {
                    c.drawLine(i * s, 0f, i * s, f, p)
                    c.drawLine(0f, i * s, f, i * s, p)
                }
            }
            MatPattern.CHECKER -> {
                val cells = 6
                val s = f / cells
                p.style = Paint.Style.FILL
                for (i in 0 until cells) for (j in 0 until cells) {
                    p.color = if ((i + j) % 2 == 0) light else dark
                    p.alpha = 255
                    c.drawRect(i * s, j * s, (i + 1) * s, (j + 1) * s, p)
                }
            }
            MatPattern.LEAF -> {
                p.style = Paint.Style.FILL
                p.color = dark; p.alpha = 90
                val step = f / 4
                for (i in 0 until 4) for (j in 0 until 4) {
                    val cx = i * step + step / 2 + if (j % 2 == 0) 0f else step / 2
                    val cy = j * step + step / 2
                    c.save(); c.rotate(35f, cx, cy)
                    c.drawOval(cx - step * 0.18f, cy - step * 0.34f, cx + step * 0.18f, cy + step * 0.34f, p)
                    c.restore()
                }
            }
            MatPattern.STRIPES -> {
                p.style = Paint.Style.FILL
                val w = f / 10
                for (i in 0 until 10 step 2) {
                    p.color = dark; p.alpha = 70
                    c.drawRect(i * w, 0f, (i + 1) * w, f, p)
                }
            }
            MatPattern.DIAMOND -> {
                p.style = Paint.Style.STROKE
                p.color = dark; p.alpha = 120; p.strokeWidth = 2f
                val s = f / 4
                for (i in -4..8) {
                    c.drawLine(i * s, 0f, i * s + f, f, p)
                    c.drawLine(i * s, f, i * s + f, 0f, p)
                }
            }
            MatPattern.SLATTED -> {
                p.style = Paint.Style.FILL
                val w = f / 16
                for (i in 0 until 16) {
                    p.color = 0xFF000000.toInt(); p.alpha = 90
                    c.drawRect(i * w, 0f, i * w + 2f, f, p)
                    p.color = light; p.alpha = 40
                    c.drawRect(i * w + 2f, 0f, i * w + 4f, f, p)
                }
            }
        }
        return bmp
    }
}
