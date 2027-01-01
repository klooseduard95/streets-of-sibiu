package ro.klooseduard.streetsofsibiu.logic.world

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import ro.klooseduard.streetsofsibiu.logic.data.rooms.RoomCatalog
import ro.klooseduard.streetsofsibiu.logic.data.rooms.RoomTileSet
import ro.klooseduard.streetsofsibiu.logic.math.Vec2

class SurroundingsTest {
    @Test
    fun noCellAroundOrInsideARoomIsLeftBlack() {
        for (room in RoomCatalog.all) {
            val t = room.tiles
            for (y in t.minY - 20..t.minY + t.height + 20) for (x in t.minX - 20..t.minX + t.width + 20) {
                val own = t.atlasAt(x, y)
                if (own == null || RoomTileSet.isVoid(own)) assertNotNull("${room.id} $x,$y", room.surroundingAt(x, y))
            }
        }
    }

    @Test
    fun streetsContinuePastTheEdge() {
        val spawn = RoomCatalog.room(RoomCatalog.SPAWN_ROOM)
        assertEquals(RoomTileSet.ROAD, spawn.surroundingAt(-3, 5))
        assertEquals(RoomTileSet.ROAD, spawn.surroundingAt(9, 14))
        assertEquals(RoomTileSet.PAVEMENT, spawn.surroundingAt(-3, 1))
        assertEquals(null, spawn.surroundingAt(9, 5))
    }

    @Test
    fun thePlayerStaysAwayFromTheThumbsInEveryRoomAndOnEveryScreen() {
        for ((w, h) in listOf(1920f to 1080f, 2400f to 1080f, 2340f to 1080f, 1920f to 1440f)) for (room in RoomCatalog.all) {
            val rig = CameraRig(w, h)
            rig.overscrollSide = 480f + (w - 1920f) / 2
            rig.overscrollTop = (h - 1080f) / 2
            rig.overscrollBottom = 300f + (h - 1080f) / 2
            rig.setLimitsFromModuleBox(room.moduleBox)
            rig.enterTree()
            for (x in listOf(rig.limitLeft + 40f, rig.limitRight - 40f)) for (y in listOf(rig.limitTop + 40f, rig.limitBottom - 40f)) {
                rig.update(Vec2(x, y), 1f / 60)
                rig.resetSmoothing(Vec2(x, y), 1f / 60)
                rig.update(Vec2(x, y), 1f / 60)
                val onScreenX = x - rig.screenTopLeft.x
                val onScreenY = y - rig.screenTopLeft.y
                assertTrue("${room.id} $w x $h: $onScreenX", onScreenX in 500f..w - 500f)
                assertTrue("${room.id} $w x $h: $onScreenY", onScreenY in 30f..h - 300f)
            }
        }
    }
}
