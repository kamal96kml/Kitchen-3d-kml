package com.kamal.kitchen3d.kml

import com.kamal.kitchen3d.kml.data.CameraState
import com.kamal.kitchen3d.kml.data.CustomTexture
import com.kamal.kitchen3d.kml.data.Design
import com.kamal.kitchen3d.kml.data.DesignJson
import com.kamal.kitchen3d.kml.data.FrontStyle
import com.kamal.kitchen3d.kml.data.HandleStyle
import com.kamal.kitchen3d.kml.data.History
import com.kamal.kitchen3d.kml.data.MatAdj
import com.kamal.kitchen3d.kml.data.Placed
import com.kamal.kitchen3d.kml.data.Templates
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DesignJsonTest {

    @Test fun emptyProjectDefaults() {
        val d = Design()
        assertEquals(440.0, d.roomW, 0.0); assertEquals(320.0, d.roomD, 0.0); assertEquals(260.0, d.roomH, 0.0)
        assertEquals("#0a7182", d.frontColor)
        assertEquals(0, d.items.size)
        assertEquals(950, d.worktopPricePerM); assertTrue(d.tva)
        assertEquals(4.0, d.worktopThickness, 0.0); assertEquals(10.0, d.plinthHeight, 0.0)
    }

    @Test fun roundTripIsIdentityForARichDesign() {
        val d = Templates.examples[1].build().copy(
            frontStyle = FrontStyle.SHAKER,
            handleStyle = HandleStyle.GOLA,
            camera = CameraState(1.5, 2.5, 3.5, 4.0, 5.0, 6.0),
            matAdj = mapOf("floor" to MatAdj(3.0, 45.0, 10.0, -20.0, "#ff8800")),
            customTextures = mapOf("wall" to CustomTexture("data:image/jpeg;base64,AAAA", 2.0, 5.0, -5.0, 0.5)),
            priceOverrides = mapOf("base-04@60" to 2000),
            items = listOf(
                Placed("it-1", "base-04", 30.0, 30.0, 12.5, 60.0, h = 90.0, d = 58.0, open = 0.5,
                    lockedPos = true, lockedRot = false, lockedY = true, sticky = false, flip = true,
                    customColor = "#b98a5e", y = 3.0, mats = mapOf("door" to "front-012", "handle" to "#c9a24b"))
            ) + Templates.examples[0].build().items
        )
        val back = DesignJson.parse(DesignJson.serialize(d))
        assertEquals(d, back)
        // and a second generation is byte-identical
        assertEquals(DesignJson.serialize(back), DesignJson.serialize(DesignJson.parse(DesignJson.serialize(back))))
    }

    @Test fun everyTemplateRoundTrips() {
        for (t in Templates.all) {
            val d = t.build()
            assertEquals(t.id, d, DesignJson.parse(DesignJson.serialize(d, pretty = true)))
        }
    }

    @Test fun migrationFromUnversionedJsonFillsMissingWidth() {
        val d = DesignJson.parse("""{"roomW":500,"items":[{"type":"base-04","x":30,"z":30}]}""")
        assertEquals(500.0, d.roomW, 0.0)
        assertEquals(60.0, d.items[0].w, 0.0)      // from the catalog
        assertTrue(d.items[0].id.startsWith("it-"))
    }

    @Test fun parsingClampsAndRejectsBadValues() {
        val d = DesignJson.parse(
            """{"version":1,"dimFont":99,"ledBrightness":-5,"frontColor":"red",
               "matAdj":{"x":{"scale":99,"rotation":999,"offsetX":-500,"offsetY":500}},
               "customTextures":{"ok":{"dataUrl":"data:image/jpeg;base64,AA","opacity":0},
                                 "bad":{"dataUrl":"http://evil/x.png"}},
               "items":[{"type":"nope","x":1,"z":1,"w":5000,"open":3}]}"""
        )
        assertEquals(30, d.dimFont); assertEquals(0, d.ledBrightness)
        assertEquals("#0a7182", d.frontColor)
        val a = d.matAdj.getValue("x")
        assertEquals(6.0, a.scale, 0.0); assertEquals(360.0, a.rotation, 0.0)
        assertEquals(-100.0, a.offsetX, 0.0); assertEquals(100.0, a.offsetY, 0.0)
        assertEquals(setOf("ok"), d.customTextures.keys)
        assertEquals(0.1, d.customTextures.getValue("ok").opacity, 0.0)
        assertEquals(1000.0, d.items[0].w, 0.0); assertEquals(1.0, d.items[0].open, 0.0)
    }

    @Test fun historyKeeps50AndSupportsUndoRedo() {
        val h = History<Int>(50)
        for (i in 1..60) h.push(i)
        assertEquals(50, h.pastSize)
        assertEquals(60, h.undo(61))
        assertTrue(h.canRedo)
        assertEquals(61, h.redo(60))
        h.push(100)
        assertFalse(h.canRedo)
        assertNull(History<Int>().undo(1))
    }
}
