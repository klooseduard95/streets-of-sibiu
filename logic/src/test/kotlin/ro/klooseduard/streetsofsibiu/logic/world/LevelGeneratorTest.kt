package ro.klooseduard.streetsofsibiu.logic.world

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import ro.klooseduard.streetsofsibiu.logic.data.LevelRules
import ro.klooseduard.streetsofsibiu.logic.data.RoomType
import ro.klooseduard.streetsofsibiu.logic.data.rooms.RoomCatalog
import ro.klooseduard.streetsofsibiu.logic.runtime.GameRandom

class LevelGeneratorTest {
    private fun check(level: Int, seeds: Int): Map<String, Int> {
        val stats = HashMap<String, Int>()
        for (seed in 0 until seeds) {
            val lvl = LevelGenerator(GameRandom(seed.toLong())).generate(level)
            val rooms = lvl.rooms
            for (i in rooms.indices) for (j in i + 1 until rooms.size) {
                assertFalse("seed $seed rooms $i/$j overlap", rooms[i].worldBox.overlaps(rooms[j].worldBox))
            }
            val exits = rooms.count { it.isExitRoom }
            stats.merge("exits=$exits", 1, Int::plus)
            assertEquals("seed $seed exits", 1, exits)
            for (room in rooms) for (door in room.doors) {
                val linked = door.connection
                if (linked != null) {
                    assertEquals(door, linked.connection)
                    assertEquals(door.worldPosition.x, linked.worldPosition.x, 0.01f)
                    assertEquals(door.worldPosition.y, linked.worldPosition.y, 0.01f)
                    assertEquals(door.def.orientation.opposite, linked.def.orientation)
                } else {
                    assertNotNull("seed $seed: door ${door.def.name} of ${room.def.id} neither linked nor barricaded", door.barricade)
                }
            }
            assertEquals(RoomCatalog.SPAWN_ROOM, rooms[0].def.id)
            for (room in rooms.drop(1)) {
                val finisher = room.def.id in RoomCatalog.finishers
                assertEquals(finisher, room.finisher != null)
                assertEquals(finisher, room.type == RoomType.FINISHER)
                if (!finisher) assertTrue(room.type == RoomType.SMALL || room.type == RoomType.BIG)
                when (room.type) {
                    RoomType.SMALL -> assertTrue(room.def.id in RoomCatalog.smallTwoWays + RoomCatalog.threeWays + RoomCatalog.fourWays)
                    RoomType.BIG -> assertTrue(room.def.id in RoomCatalog.bigTwoWays)
                    else -> Unit
                }
            }
            stats.merge("rooms", rooms.size, Int::plus)
        }
        return stats
    }

    @Test
    fun depthTwoLevelsAreConsistent() {
        val stats = check(1, 10_000)
        println("depth 2: $stats")
        assertTrue((stats["exits=1"] ?: 0) > 9_000)
    }

    @Test
    fun depthThreeLevelsAreConsistent() {
        val stats = check(6, 10_000)
        println("depth 3: $stats")
        assertTrue((stats["exits=1"] ?: 0) > 9_000)
    }

    @Test
    fun barricadeCellsFollowTheOrientation() {
        val lvl = LevelGenerator(GameRandom(3)).generate(1)
        val door = lvl.rooms.flatMap { it.doors }.first { it.barricade != null }
        val rects = door.room.barricadeRects
        assertTrue(rects.size >= LevelRules.barricadeCells(door.barricade!!).size)
    }
}
