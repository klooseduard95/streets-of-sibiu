package ro.klooseduard.streetsofsibiu.logic.world

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import ro.klooseduard.streetsofsibiu.logic.data.EnemyType
import ro.klooseduard.streetsofsibiu.logic.data.LevelRules
import ro.klooseduard.streetsofsibiu.logic.data.RewardPool
import ro.klooseduard.streetsofsibiu.logic.data.SpawnTables
import ro.klooseduard.streetsofsibiu.logic.math.Vec2
import ro.klooseduard.streetsofsibiu.logic.runtime.GameRandom
import ro.klooseduard.streetsofsibiu.logic.runtime.GameRuntime

class EndlessModeTest {
    @Test
    fun levelsAfterTheEighthCanBeBuiltAndGetABossEveryFourth() {
        for (number in 9..24) {
            val runtime = GameRuntime(GameRandom(number.toLong()))
            val level = LevelGenerator(runtime.random).generate(number)
            val inst = RoomInstance(level.exitRoom!!, runtime, Player(Vec2(0f, 0f), runtime), number)
            var kings = 0
            inst.spawnFinisherContent({}, { kings++ })
            runtime.flushDeferred()
            val pigeonKings = inst.enemies.enemies.count { it.type == EnemyType.PIGEON_KING }
            assertEquals("level $number", if (number % 8 == 0) 1 else 0, kings)
            assertEquals("level $number", if (number % 8 == 4) 1 else 0, pigeonKings)
            assertEquals(listOf(RewardPool.BIG_UPGRADES), LevelRules.exitRewards(number))
        }
    }

    @Test
    fun enemiesKeepGettingStrongerButTheirNumberIsLimited() {
        fun king(level: Int): Enemy {
            val runtime = GameRuntime(GameRandom(1))
            return EnemySystem(runtime, Player(Vec2(0f, 0f), runtime)).spawn(EnemyType.KING_ROTTA, level, Vec2(900f, 500f))
        }
        assertEquals(2000.0, king(8).maxHp, 0.0)
        assertEquals(40.0, king(8).dmg, 0.0)
        assertEquals(3920.0, king(16).maxHp, 1e-6)
        assertEquals(59.2, king(16).dmg, 1e-6)
        assertEquals(SpawnTables.forLevel(8), SpawnTables.forLevel(9))
        assertEquals(7, SpawnTables.forLevel(100).maxCount)
    }

    @Test
    fun theWinIsCountedOnceAndKeepsItsTime() {
        val score = RunScore()
        score.tick(600.0)
        score.gameWon()
        val points = score.points
        score.tick(300.0)
        score.gameWon()
        assertEquals(points, score.points)
        assertEquals(600, score.winSeconds)
        assertTrue(score.isWon)
        score.levelCleared(9)
        assertEquals(points + 900, score.points)
    }
}
