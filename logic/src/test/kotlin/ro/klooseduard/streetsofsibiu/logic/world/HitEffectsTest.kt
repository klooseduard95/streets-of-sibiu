package ro.klooseduard.streetsofsibiu.logic.world

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import ro.klooseduard.streetsofsibiu.logic.data.EnemyType
import ro.klooseduard.streetsofsibiu.logic.math.Vec2
import ro.klooseduard.streetsofsibiu.logic.runtime.GameRandom
import ro.klooseduard.streetsofsibiu.logic.runtime.GameRuntime
import java.util.Random
import kotlin.math.abs

class HitEffectsTest {
    private val effects = HitEffects(Random(1))

    @Test
    fun numbersRiseAndDisappear() {
        effects.enemyHit(Vec2(100f, 200f), 2.5, isCritical = false)
        effects.enemyHit(Vec2(100f, 200f), 50.0, isCritical = true)
        effects.enemyHit(Vec2(100f, 200f), 0.0, isCritical = false)
        assertEquals(listOf("2.5", "50"), effects.numbers.map { it.text })
        assertEquals(listOf(DamageKind.NORMAL, DamageKind.CRITICAL), effects.numbers.map { it.kind })
        val before = effects.numbers.first().y
        effects.update(0.3)
        assertTrue(effects.numbers.first().y < before)
        effects.update(0.5)
        assertTrue(effects.numbers.isEmpty())
    }

    @Test
    fun ordinaryHitsDoNotShakeAndShakeIsBoundedAndStops() {
        effects.enemyHit(Vec2.ZERO, 5.0, isCritical = false)
        assertEquals(0.0, effects.shake, 0.0)
        effects.playerHit(Vec2.ZERO, 13.9)
        assertEquals("-14", effects.numbers.last().text)
        effects.playerHit(Vec2.ZERO, 1000.0)
        repeat(60) {
            effects.update(1.0 / 60)
            assertTrue(abs(effects.shakeOffset.x) <= HitEffects.MAX_SHAKE && abs(effects.shakeOffset.y) <= HitEffects.MAX_SHAKE)
        }
        assertEquals(Vec2.ZERO, effects.shakeOffset)
    }

    @Test
    fun enemyAndPlayerReportDamage() {
        val runtime = GameRuntime(GameRandom(1))
        val player = Player(Vec2(300f, 545f), runtime)
        val system = EnemySystem(runtime, player)
        val hits = mutableListOf<Pair<Double, Boolean>>()
        system.onEnemyHit = { _, damage, isCritical -> hits += damage to isCritical }
        val rat = system.spawn(EnemyType.RAT, 1, Vec2(900f, 545f))
        rat.takeDamage(4.0, isCritical = true)
        rat.takeDamage(1000.0)
        rat.takeDamage(1.0)
        assertEquals(listOf(4.0 to true, 1000.0 to false), hits)

        val felt = mutableListOf<Pair<Double, Boolean>>()
        player.onDamaged = { damage, isFatal -> felt += damage to isFatal }
        player.shield = 10.0
        player.takeDmg(30.0)
        player.takeDmg(500.0)
        player.takeDmg(5.0)
        assertEquals(listOf(30.0 to false, 500.0 to true), felt)
    }
}
