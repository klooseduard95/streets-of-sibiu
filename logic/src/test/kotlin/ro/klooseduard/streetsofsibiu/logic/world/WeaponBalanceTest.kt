package ro.klooseduard.streetsofsibiu.logic.world

import org.junit.Assert.assertTrue
import org.junit.Test
import ro.klooseduard.streetsofsibiu.logic.data.WeaponDef
import ro.klooseduard.streetsofsibiu.logic.data.Weapons
import ro.klooseduard.streetsofsibiu.logic.math.Vec2
import ro.klooseduard.streetsofsibiu.logic.runtime.ActionInput
import ro.klooseduard.streetsofsibiu.logic.runtime.FrameHooks
import ro.klooseduard.streetsofsibiu.logic.runtime.GameLoop
import ro.klooseduard.streetsofsibiu.logic.runtime.GameRandom
import ro.klooseduard.streetsofsibiu.logic.runtime.GameRuntime
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

class WeaponBalanceTest {
    private class Foe(val x: Double, val y: Double, var hp: Double) {
        var damage = 0.0
    }

    private class Part(val foe: Foe, override val kind: TargetKind, val r: Double) : BulletTarget {
        override fun overlapsCapsule(ax: Double, ay: Double, bx: Double, by: Double, radius: Double) = (0..8).any {
            val t = it / 8.0
            hypot(ax + (bx - ax) * t - foe.x, ay + (by - ay) * t - foe.y) <= radius + r
        }

        override fun takeDamage(amount: Double) {
            foe.damage += amount
            foe.hp -= amount
        }
    }

    private class Fight(val damagePerSecond: Double, val seconds: Double)

    private fun fight(weapon: WeaponDef, count: Int, hp: Double, limit: Double, seed: Long): Fight {
        val runtime = GameRuntime(GameRandom(seed))
        var clock = 1000.0
        runtime.clockMs = { clock.toLong() }
        val player = Player(Vec2(500f, 500f), runtime)
        val input = ActionInput<Action>(runtime)
        val foes = List(count) { Foe(500 + 100 * cos(2 * PI * it / count), 500 + 100 * sin(2 * PI * it / count), hp) }
        val parts = foes.flatMap { listOf(Part(it, TargetKind.ENEMY_HITBOX, 33.75), Part(it, TargetKind.ENEMY_BODY, 12.5)) }
        var time = 0.0
        player.bullets.targets = { parts.filter { it.foe.hp > 0 } }
        player.inventory.items[0] = HeldWeapon.of(weapon)
        player.inventory.selected = 0
        player.mousePosition = {
            val target = foes.firstOrNull { it.hp > 0 }
            if (weapon.ammoCapacity == -1 && count > 1) Vec2((500 + 100 * cos(2 * PI * time)).toFloat(), (500 + 100 * sin(2 * PI * time)).toFloat())
            else Vec2((target?.x ?: 900.0).toFloat(), (target?.y ?: 500.0).toFloat())
        }
        val loop = GameLoop(runtime, object : FrameHooks {
            override fun flushPhysicsQueries() = player.bullets.flushPhysicsQueries()
            override fun physicsProcess(delta: Double) {
                player.physicsProcess(input, player.bullets.world, delta)
                player.bullets.physicsProcess(delta)
            }
            override fun process(delta: Double) = player.process(delta)
        })
        input.press(Action.SHOOT)
        while (time < limit && foes.any { it.hp > 0 }) {
            loop.advance(1.0 / 60)
            clock += 1000 / 60.0
            time += 1.0 / 60
        }
        return Fight(foes.sumOf { it.damage } / time, time)
    }

    private fun damagePerSecond(weapon: WeaponDef) = (1L..8L).map { fight(weapon, 1, 1e9, 10.0, it).damagePerSecond }.average()

    private fun secondsToClear(weapon: WeaponDef) = (1L..8L).map { fight(weapon, 4, 42.0, 60.0, it).seconds }.average()

    @Test
    fun noWeaponLeavesTheOthersFarBehind() {
        val results = Weapons.all.associateWith(::damagePerSecond)
        val clear = Weapons.all.associateWith(::secondsToClear)
        val text = results.entries.joinToString { "%s %.1f/s %.1fs".format(java.util.Locale.ROOT, it.key.name, it.value, clear.getValue(it.key)) }
        assertTrue(text, results.getValue(Weapons.CHAINSAW) in 15.0..22.0)
        assertTrue(text, results.getValue(Weapons.MEDIUM_RIFLE) > results.getValue(Weapons.KNIFE))
        assertTrue(text, results.getValue(Weapons.SMG) > results.getValue(Weapons.MEDIUM_RIFLE))
        assertTrue(text, results.getValue(Weapons.NEGEV) > results.getValue(Weapons.SMG))
        assertTrue(text, results.getValue(Weapons.SNIPER) > results.getValue(Weapons.NEGEV))
        assertTrue(text, results.getValue(Weapons.KNIFE) > 1.4 * results.getValue(Weapons.PUNCH))
        assertTrue(text, results.getValue(Weapons.BAT) > results.getValue(Weapons.KNIFE))
        assertTrue(text, clear.getValue(Weapons.KNIFE) < clear.getValue(Weapons.PUNCH))
        assertTrue(text, clear.getValue(Weapons.CHAINSAW) < clear.getValue(Weapons.MEDIUM_RIFLE))
        assertTrue(text, clear.getValue(Weapons.MEDIUM_RIFLE) < 1.5 * clear.getValue(Weapons.CHAINSAW))
    }
}
