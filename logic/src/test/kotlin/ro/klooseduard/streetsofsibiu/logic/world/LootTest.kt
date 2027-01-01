package ro.klooseduard.streetsofsibiu.logic.world

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import ro.klooseduard.streetsofsibiu.logic.data.Consumables
import ro.klooseduard.streetsofsibiu.logic.data.EnemyType
import ro.klooseduard.streetsofsibiu.logic.data.Loot
import ro.klooseduard.streetsofsibiu.logic.math.Vec2
import ro.klooseduard.streetsofsibiu.logic.runtime.GameRandom
import ro.klooseduard.streetsofsibiu.logic.runtime.GameRuntime

class LootTest {
    @Test
    fun dropsFollowTheChancesAndCoverAllPotions() {
        val loot = Loot(GameRandom(5))
        val rolls = List(40_000) {
            loot.startLevel()
            loot.roll(EnemyType.THIEF, summoned = false)
        }
        val drops = rolls.filterNotNull()
        assertEquals(Loot.chance(EnemyType.THIEF), drops.size / 40_000.0, 0.01)
        assertEquals(Consumables.all.toSet(), drops.toSet())
        assertEquals(0.3, drops.count { it == Consumables.HEALTH } / drops.size.toDouble(), 0.05)
    }

    @Test
    fun summonedEnemiesAndTheBossDropNothing() {
        val loot = Loot(GameRandom(5))
        repeat(2000) {
            assertNull(loot.roll(EnemyType.MARSHMALLOW, summoned = true))
            assertNull(loot.roll(EnemyType.KING_ROTTA, summoned = false))
        }
    }

    @Test
    fun aLevelDropsAtMostTwoPotions() {
        val loot = Loot(GameRandom(5))
        assertEquals(Loot.MAX_PER_LEVEL, (1..5000).count { loot.roll(EnemyType.MARSHMALLOW, summoned = false) != null })
        loot.startLevel()
        assertEquals(Loot.MAX_PER_LEVEL, (1..5000).count { loot.roll(EnemyType.MARSHMALLOW, summoned = false) != null })
    }

    @Test
    fun clearingEveryRoomGivesAboutOnePotionPerLevel() {
        val runs = 200
        val perLevel = (1..7).map { level ->
            (1..runs).sumOf { seed ->
                val runtime = GameRuntime(GameRandom(seed * 31L + level))
                val player = Player(Vec2(0f, 0f), runtime)
                val loot = Loot(runtime.random)
                LevelGenerator(runtime.random).generate(level).rooms.sumOf { room ->
                    val inst = RoomInstance(room, runtime, player, level)
                    inst.spawnFinisherContent({}, {})
                    runtime.flushDeferred()
                    inst.enemies.enemies.count { (if (it.elite?.dropsPotion == true) loot.takePotion() else loot.roll(it.type, it.summoned)) != null }
                }
            } / runs.toDouble()
        }
        println("potions per level: $perLevel total ${perLevel.sum()}")
        assertTrue("$perLevel", perLevel.sum() in 6.0..12.0)
    }
}
