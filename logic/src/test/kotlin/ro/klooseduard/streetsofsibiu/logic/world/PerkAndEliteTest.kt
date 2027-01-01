package ro.klooseduard.streetsofsibiu.logic.world

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import ro.klooseduard.streetsofsibiu.logic.data.DashType
import ro.klooseduard.streetsofsibiu.logic.data.Elite
import ro.klooseduard.streetsofsibiu.logic.data.EnemyType
import ro.klooseduard.streetsofsibiu.logic.data.Perk
import ro.klooseduard.streetsofsibiu.logic.math.Rect
import ro.klooseduard.streetsofsibiu.logic.math.Vec2
import ro.klooseduard.streetsofsibiu.logic.physics.StaticWorld
import ro.klooseduard.streetsofsibiu.logic.runtime.ActionInput
import ro.klooseduard.streetsofsibiu.logic.runtime.FrameHooks
import ro.klooseduard.streetsofsibiu.logic.runtime.GameLoop
import ro.klooseduard.streetsofsibiu.logic.runtime.GameRandom
import ro.klooseduard.streetsofsibiu.logic.runtime.GameRuntime

class PerkAndEliteTest {
    private val runtime = GameRuntime(GameRandom(1))
    private val player = Player(Vec2(500f, 500f), runtime)
    private val system = EnemySystem(runtime, player)
    private val input = ActionInput<Action>(runtime)
    private val bullets = player.bullets
    private val loop = GameLoop(runtime, object : FrameHooks {
        override fun flushPhysicsQueries() = bullets.flushPhysicsQueries()
        override fun physicsProcess(delta: Double) {
            player.physicsProcess(input, bullets.world, delta)
            bullets.physicsProcess(delta)
            system.physicsProcess(delta)
        }
        override fun process(delta: Double) = player.process(delta)
    })

    private fun tick(n: Int) = repeat(n) { loop.advance(1.0 / 60) }

    private fun bullet(dirX: Double, dirY: Double) =
        Bullet(Vec2(500f, 500f), dirX, dirY, 1200.0, 5.0, 3000.0, isMelee = false)

    @Test
    fun piercingBulletHitsExactlyTwoEnemies() {
        bullets.targets = { system.bulletTargets }
        val ghosts = listOf(700f, 850f, 1000f).map { system.spawn(EnemyType.GHOST, 1, Vec2(it, 500f)) }
        tick(1)
        bullets.spawn(bullet(1.0, 0.0).apply { piercesLeft = 1 })
        tick(60)
        assertEquals(listOf(25.0, 25.0, 30.0), ghosts.map { it.hp })
        assertTrue(bullets.bullets.isEmpty())
    }

    @Test
    fun ricochetBouncesOnceOffTheRightSideOfTiledWalls() {
        val floor = (0..20).map { Rect(it * 100f, 700f, 100f, 100f) }
        val ceiling = (0..20).map { Rect(it * 100f, 200f, 100f, 100f) }
        bullets.world = StaticWorld(floor + ceiling)
        val diagonal = Math.sqrt(0.5)
        for (startX in 300..400 step 7) {
            val b = Bullet(Vec2(startX.toFloat(), 500f), diagonal, diagonal, 1200.0, 5.0, 3000.0, isMelee = false).apply { bouncesLeft = 1 }
            bullets.spawn(b)
            var bounced = false
            repeat(60) {
                tick(1)
                if (!b.isFreed) {
                    assertEquals("x direction from $startX", diagonal, b.dirX, 1e-9)
                    if (b.dirY < 0) bounced = true
                }
            }
            assertTrue("$startX", bounced)
            assertTrue("$startX", b.isFreed)
        }
    }

    @Test
    fun ricochetOffASideWallTurnsBack() {
        bullets.world = StaticWorld((0..9).map { Rect(900f, it * 100f, 100f, 100f) })
        val b = bullet(1.0, 0.0).apply { bouncesLeft = 1 }
        bullets.spawn(b)
        tick(30)
        assertEquals(-1.0, b.dirX, 0.0)
        assertFalse(b.isFreed)
    }

    @Test
    fun lifestealHealsUpToTheMaximumAndIgnoresMinions() {
        player.hp = 97.0
        player.enemyKilled(summoned = false)
        assertEquals(97.0, player.hp, 0.0)
        player.perks += Perk.LIFESTEAL
        player.enemyKilled(summoned = true)
        assertEquals(97.0, player.hp, 0.0)
        repeat(3) { player.enemyKilled(summoned = false) }
        assertEquals(100.0, player.hp, 0.0)
    }

    @Test
    fun dashStrikeHitsEachEnemyOnThePathOncePerDash() {
        player.selectedDash = DashType.SHORT
        player.perks += Perk.DASH_STRIKE
        val near = system.spawn(EnemyType.GHOST, 1, Vec2(600f, 500f))
        val far = system.spawn(EnemyType.GHOST, 1, Vec2(600f, 800f))
        tick(1)
        input.press(Action.MOVE_RIGHTWARD)
        input.press(Action.BLINK)
        tick(20)
        assertEquals(15.0, near.hp, 0.0)
        assertEquals(30.0, far.hp, 0.0)
    }

    @Test
    fun perksAreOfferedOnlyWhenUsefulAndNotOwned() {
        assertEquals(listOf(Perk.LIFESTEAL), Perk.available(emptySet(), hasGun = false, hasDash = false))
        assertEquals(Perk.entries - Perk.PIERCE, Perk.available(setOf(Perk.PIERCE), hasGun = true, hasDash = true))
    }

    @Test
    fun elitesAreStrongerAndStartAtLevelTwo() {
        fun enemies(level: Int): List<Enemy> {
            val rt = GameRuntime(GameRandom(level.toLong()))
            val sys = EnemySystem(rt, Player(Vec2(0f, 0f), rt))
            repeat(400) { sys.spawnFromNode(Vec2(900f, 500f), 100, level) }
            rt.flushDeferred()
            return sys.enemies
        }
        assertTrue(enemies(1).all { it.elite == null })
        for ((type, elite) in listOf(EnemyType.PIGEON to Elite.SWIFT, EnemyType.THIEF to Elite.GOLDEN)) {
            val all = enemies(4).filter { it.type == type }
            assertEquals(Elite.chance(elite, 4), all.count { it.elite == elite } / all.size.toDouble(), 0.03)
        }
        val golden = system.spawn(EnemyType.THIEF, 1, Vec2(900f, 500f), elite = Elite.GOLDEN)
        assertTrue(golden.maxHp >= 60.0)
        assertEquals(30, RunScore().apply { enemyKilled(EnemyType.THIEF, summoned = false, isElite = true) }.points)
    }
}
