package ro.klooseduard.streetsofsibiu.logic.world

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import ro.klooseduard.streetsofsibiu.logic.runtime.GameRandom

class LevelMapTest {
    private fun level(number: Int, seed: Long) = LevelGenerator(GameRandom(seed)).generate(number)

    @Test
    fun everyRoomAndDoorFitsInsideTheMapWithoutOverlapping() {
        for (number in 1..8) for (seed in 0L until 50L) {
            val map = LevelMap(level(number, seed), 378f, 248f)
            val boxes = map.rooms.map(map::box)
            for (b in boxes) {
                assertTrue("level $number seed $seed", b.x >= -0.01f && b.y >= -0.01f && b.right <= 378.01f && b.bottom <= 248.01f)
                assertTrue("level $number seed $seed too small: $b", b.width >= 8f && b.height >= 8f)
            }
            for (d in map.doors) assertTrue(d.x in 0f..378f && d.y in 0f..248f)
            assertNotNull(map.exitRoom)
        }
    }

    @Test
    fun enteringARoomMarksItVisitedAndPlacesThePlayerInItsBox() {
        val lvl = level(3, 7)
        val map = LevelMap(lvl, 378f, 248f)
        val next = lvl.spawnRoom.doors.firstNotNullOf { it.connection }.room
        map.enter(lvl.spawnRoom)
        assertTrue(map.isVisited(lvl.spawnRoom))
        assertFalse(map.isVisited(next))
        map.enter(next)
        assertTrue(map.isVisited(lvl.spawnRoom))
        assertTrue(map.isVisited(next))
        assertEquals(next, map.current)
        val at = map.playerAt(next.center)
        val box = map.box(next)
        assertEquals(box.x + box.width / 2, at.x, 0.01f)
        assertEquals(box.y + box.height / 2, at.y, 0.01f)
    }
}
