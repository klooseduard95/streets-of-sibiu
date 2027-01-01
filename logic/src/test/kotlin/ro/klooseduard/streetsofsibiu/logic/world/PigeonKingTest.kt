package ro.klooseduard.streetsofsibiu.logic.world

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import ro.klooseduard.streetsofsibiu.logic.data.EnemyType
import ro.klooseduard.streetsofsibiu.logic.data.rooms.RoomCatalog
import ro.klooseduard.streetsofsibiu.logic.math.Vec2
import ro.klooseduard.streetsofsibiu.logic.nav.RoomNav
import ro.klooseduard.streetsofsibiu.logic.runtime.FrameHooks
import ro.klooseduard.streetsofsibiu.logic.runtime.GameLoop
import ro.klooseduard.streetsofsibiu.logic.runtime.GameRandom
import ro.klooseduard.streetsofsibiu.logic.runtime.GameRuntime

class PigeonKingTest {
    private class Rig(seed: Long) {
        val runtime = GameRuntime(GameRandom(seed))
        val player = Player(Vec2(600f, 545f), runtime)
        val system = EnemySystem(runtime, player)
        val room = RoomCatalog.room("SpawnRoom")
        val damage = mutableListOf<Double>()
        val boss: Enemy
        private val loop = GameLoop(runtime, object : FrameHooks {
            override fun flushPhysicsQueries() = system.flushPhysicsQueries()
            override fun physicsProcess(delta: Double) = system.physicsProcess(delta)
            override fun process(delta: Double) = system.process(delta)
        })

        init {
            system.attach(RoomCollision.world(room), RoomNav.mesh(room))
            player.onDamaged = { amount, _ -> damage += amount }
            boss = system.spawn(EnemyType.PIGEON_KING, 4, Vec2(1000f, 545f))
            loop.advance(1.0 / 60)
        }

        fun tick() = loop.advance(1.0 / 60)
    }

    @Test
    fun itSwoopsAfterAWarningAndSummonsALimitedFlock() {
        var swoopsThatHit = 0
        var flocks = 0
        repeat(20) { seed ->
            val rig = Rig(seed.toLong())
            var warned = 0
            var largestFlock = 0
            repeat(60 * 12) {
                rig.tick()
                rig.player.hp = 100.0
                if (rig.boss.isWindingUp) warned++
                largestFlock = maxOf(largestFlock, rig.system.enemies.count { it.type == EnemyType.PIGEON })
                if (rig.damage.any { it == 15.0 }) assertTrue("damage without warning", warned >= 30)
            }
            if (rig.damage.any { it == 15.0 }) swoopsThatHit++
            if (largestFlock > 0) flocks++
            assertTrue("$largestFlock", largestFlock <= Enemy.PIGEON_KING_MAX_FLOCK)
            assertTrue(rig.system.enemies.filter { it.type == EnemyType.PIGEON }.all { it.summoned })
        }
        assertTrue("$swoopsThatHit", swoopsThatHit >= 15)
        assertTrue("$flocks", flocks >= 10)
    }

    @Test
    fun secondPhaseStartsAtHalfHealth() {
        val rig = Rig(3)
        assertEquals(300.0, rig.boss.maxHp, 0.0)
        rig.boss.takeDamage(150.0)
        repeat(60 * 5) { rig.tick() }
        assertEquals(2, rig.boss.phase)
    }

    @Test
    fun itWaitsAloneInTheExitRoomOfLevelFour() {
        for (levelNumber in 3..5) {
            val runtime = GameRuntime(GameRandom(9))
            val exit = LevelGenerator(runtime.random).generate(levelNumber).exitRoom!!
            val inst = RoomInstance(exit, runtime, Player(Vec2(0f, 0f), runtime), levelNumber)
            inst.spawnFinisherContent({}, {})
            runtime.flushDeferred()
            val kings = inst.enemies.enemies.count { it.type == EnemyType.PIGEON_KING }
            assertEquals(if (levelNumber == 4) 1 else 0, kings)
            if (levelNumber == 4) assertEquals(1, inst.enemies.enemyCount)
        }
    }

    @Test
    fun theLeaderboardLimitHoldsForAQuickRunToLevelFour() {
        val score = RunScore()
        repeat(4) { score.enemyKilled(EnemyType.RAT, summoned = false) }
        score.enemyKilled(EnemyType.PIGEON_KING, summoned = false)
        assertTrue(score.points <= score.kills * 50)
    }
}
