package ro.klooseduard.streetsofsibiu.logic.world

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import ro.klooseduard.streetsofsibiu.logic.data.EnemyType
import ro.klooseduard.streetsofsibiu.logic.math.Vec2
import ro.klooseduard.streetsofsibiu.logic.runtime.GameRandom
import ro.klooseduard.streetsofsibiu.logic.runtime.GameRuntime

class RunScoreTest {
    @Test
    fun killsAndLevelsGivePoints() {
        val score = RunScore()
        score.enemyKilled(EnemyType.RAT, summoned = false)
        score.enemyKilled(EnemyType.CRIMINAL, summoned = false)
        score.levelCleared(3)
        assertEquals(350, score.points)
        assertEquals(2, score.kills)
        assertEquals(1, score.levelsCleared)
    }

    @Test
    fun summonedEnemiesCountAsKillsButGiveNoPoints() {
        val score = RunScore()
        score.enemyKilled(EnemyType.RAT, summoned = true)
        assertEquals(0, score.points)
        assertEquals(1, score.kills)
    }

    @Test
    fun fasterWinsScoreMoreAndSlowWinsLoseNothing() {
        val fast = RunScore().apply { tick(600.0); gameWon() }
        val slow = RunScore().apply { tick(5000.0); gameWon() }
        assertEquals(2200, fast.points)
        assertEquals(1000, slow.points)
        assertEquals("10:00", fast.timeText)
    }

    @Test
    fun enemyReportsItsDeathOnceAndManholeMinionsAreSummoned() {
        val runtime = GameRuntime(GameRandom(1))
        val system = EnemySystem(runtime, Player(Vec2(300f, 545f), runtime))
        val killed = mutableListOf<Enemy>()
        val spawned = mutableListOf<Enemy>()
        system.onEnemyKilled = { killed += it }
        val manhole = system.spawn(EnemyType.MARSHMALLOW, 7, Vec2(900f, 545f))
        runtime.flushDeferred()
        spawned += system.enemies
        assertTrue(spawned.any { it !== manhole })
        assertTrue(spawned.filter { it !== manhole }.all { it.summoned })
        manhole.takeDamage(1e9)
        manhole.takeDamage(1e9)
        assertEquals(listOf(manhole), killed)
    }
}
