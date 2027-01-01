package ro.klooseduard.streetsofsibiu.logic.world

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import ro.klooseduard.streetsofsibiu.logic.data.EnemyType
import ro.klooseduard.streetsofsibiu.logic.data.LevelRules
import ro.klooseduard.streetsofsibiu.logic.data.RewardPool
import ro.klooseduard.streetsofsibiu.logic.data.rooms.RoomCatalog
import ro.klooseduard.streetsofsibiu.logic.math.Vec2
import ro.klooseduard.streetsofsibiu.logic.nav.RoomNav
import ro.klooseduard.streetsofsibiu.logic.runtime.ActionInput
import ro.klooseduard.streetsofsibiu.logic.runtime.FrameHooks
import ro.klooseduard.streetsofsibiu.logic.runtime.GameLoop
import ro.klooseduard.streetsofsibiu.logic.runtime.GameRandom
import ro.klooseduard.streetsofsibiu.logic.runtime.GameRuntime
import kotlin.math.hypot
import kotlin.math.abs
import kotlin.math.atan2

class BossAndLevelFlowTest {
    private class Rig(seed: Long, playerPos: Vec2 = Vec2(300f, 545f)) {
        val runtime = GameRuntime(GameRandom(seed))
        val input = ActionInput<Action>(runtime)
        val player = Player(playerPos, runtime)
        val system = EnemySystem(runtime, player)
        val room = RoomCatalog.room("SpawnRoom")
        val world = RoomCollision.world(room)
        private val loop = GameLoop(runtime, object : FrameHooks {
            override fun flushPhysicsQueries() = system.flushPhysicsQueries()
            override fun physicsProcess(delta: Double) = system.physicsProcess(delta)
            override fun process(delta: Double) = system.process(delta)
        })

        init {
            system.attach(world, RoomNav.mesh(room))
        }

        fun tick(n: Int = 1) = repeat(n) { loop.advance(1.0 / 60) }
        fun seconds(s: Double) = tick(Math.round(s * 60).toInt())
    }

    @Test
    fun kingRottaFiresThreeOrbVolleysOrChargesInPhaseOne() {
        var volleys = 0
        var charges = 0
        repeat(40) { seed ->
            val rig = Rig(seed.toLong())
            val king = rig.system.spawn(EnemyType.KING_ROTTA, 8, Vec2(1400f, 545f))
            rig.tick(1)
            val start = king.position
            rig.seconds(1.05)
            val orbs = rig.system.projectiles.size
            if (orbs == 3) volleys++ else if (orbs == 0 && king.position != start) charges++
            assertEquals(1, king.phase)
        }
        assertEquals(40, volleys + charges)
        assertTrue(volleys > charges)
    }

    @Test
    fun kingRottaEntersSecondPhaseAtOrBelowThousandHpAndSummonsSixRats() {
        val rig = Rig(3)
        val king = rig.system.spawn(EnemyType.KING_ROTTA, 8, Vec2(1400f, 545f))
        rig.tick(1)
        assertEquals(2000.0, king.hp, 0.0)
        assertEquals(1.5, king.sizeModifier, 0.0)
        king.takeDamage(1000.0)
        rig.seconds(1.05)
        assertEquals(2, king.phase)
        assertEquals(6, rig.system.enemies.count { it.type == EnemyType.RAT })
        assertEquals(7, rig.system.enemyCount)
    }

    private fun rigWithVolley(playerPos: Vec2, hp: Double = 0.0): Pair<Rig, Enemy> = (0L..50L).firstNotNullOf { seed ->
        val rig = Rig(seed, playerPos)
        val king = rig.system.spawn(EnemyType.KING_ROTTA, 8, Vec2(1400f, 545f))
        rig.tick(1)
        if (hp > 0) king.takeDamage(hp)
        rig.seconds(1.05)
        (rig to king).takeIf { rig.system.projectiles.isNotEmpty() }
    }

    private fun ringDistance(king: Enemy, p: EnemyProjectile) = hypot(p.x - king.position.x, p.y - king.position.y)

    @Test
    fun kingRottaOrbsWaitOnARingBeforeTheyFly() {
        val (rig, king) = rigWithVolley(Vec2(600f, 545f))
        val orbs = rig.system.projectiles.toList()
        assertEquals(3, orbs.size)
        for (orb in orbs) {
            assertTrue(orb.isHeld)
            assertEquals(320.0, ringDistance(king, orb), 1e-3)
        }
        val gap = hypot(orbs[0].x - orbs[1].x, orbs[0].y - orbs[1].y)
        assertTrue("$gap", gap > 160.0)
        rig.seconds(0.6)
        assertTrue(orbs.all { it.isHeld })
        assertEquals(100.0, rig.player.hp, 0.0)
        rig.seconds(0.4)
        assertTrue(orbs.none { it.isHeld } && orbs.all { ringDistance(king, it) > 400.0 })
    }

    @Test
    fun theRingIsSmallerForAClosePlayerSoHuggingTheBossIsNotSafe() {
        val (rig, king) = rigWithVolley(Vec2(1200f, 545f))
        assertTrue(rig.system.projectiles.all { ringDistance(king, it) < 201.0 })
        assertEquals(100.0, rig.player.hp, 0.0)
        rig.seconds(1.0)
        assertTrue(rig.player.hp < 100.0)
    }

    @Test
    fun theSecondWaveOfPhaseTwoLeavesAGapWhereThePlayerStands() {
        val (rig, king) = rigWithVolley(Vec2(600f, 545f), hp = 1000.0)
        assertEquals(5, rig.system.projectiles.size)
        rig.seconds(0.85)
        val second = rig.system.projectiles.filter { it.isHeld }.map { Math.toDegrees(it.angle) }
        assertEquals(4, second.size)
        for (i in 1..3) assertEquals(45.0, second[i] - second[i - 1], 1e-6)
        val toPlayer = Math.toDegrees(atan2(rig.player.position.y - king.position.y.toDouble(), rig.player.position.x - king.position.x.toDouble()))
        for (a in second) assertTrue("$a $toPlayer", abs(Math.IEEEremainder(a - toPlayer, 360.0)) > 18.0)
    }

    @Test
    fun waitingOrbsDisappearWhenTheKingDies() {
        val (rig, king) = rigWithVolley(Vec2(600f, 545f))
        king.takeDamage(1e9)
        rig.tick(2)
        assertEquals(0, rig.system.projectiles.size)
    }

    @Test
    fun manholeSpawnsOneToThreeMinionsImmediatelyAndEveryTenSeconds() {
        val counts = IntArray(4)
        repeat(300) { seed ->
            val rig = Rig(seed.toLong())
            rig.system.spawn(EnemyType.MARSHMALLOW, 7, Vec2(1400f, 545f))
            rig.tick(1)
            val first = rig.system.enemies.count { it.type == EnemyType.RAT || it.type == EnemyType.PIGEON }
            assertTrue(first in 1..3)
            counts[first]++
            if (seed < 5) {
                rig.seconds(10.05)
                val second = rig.system.enemies.count { it.type == EnemyType.RAT || it.type == EnemyType.PIGEON }
                assertTrue(second - first in 1..3)
            }
        }
        assertTrue("two minions ~50% (${counts.toList()})", counts[2] in 120..180)
        assertTrue("one minion ~30% (${counts.toList()})", counts[1] in 65..115)
        assertTrue("three minions ~20% (${counts.toList()})", counts[3] in 35..85)
    }

    @Test
    fun ghostOrbsMakeBasicEnemiesHitHarderWithoutHurtingThePlayer() {
        val rig = Rig(5, playerPos = Vec2(1000f, 545f))
        rig.system.spawn(EnemyType.GHOST, 6, Vec2(1500f, 545f))
        val rat = rig.system.spawn(EnemyType.RAT, 6, Vec2(1700f, 545f))
        rig.tick(1)
        rig.seconds(1.05)
        assertTrue(rig.system.projectiles.any { it.params.isSupport })
        rig.seconds(1.0)
        assertEquals(1.3, rat.dmgMult, 1e-9)
        assertEquals(100.0, rig.player.hp, 0.0)
    }

    @Test
    fun aGhostNextToThePlayerSendsNoOrbsAtThePlayer() {
        val rig = Rig(5, playerPos = Vec2(1300f, 545f))
        rig.system.spawn(EnemyType.GHOST, 6, Vec2(1500f, 545f))
        repeat(180) {
            rig.tick(1)
            assertEquals(0, rig.system.projectiles.size)
        }
        val rat = rig.system.spawn(EnemyType.RAT, 6, Vec2(1700f, 545f))
        var most = 0
        repeat(180) {
            rig.tick(1)
            most = maxOf(most, rig.system.projectiles.count { p -> p.params.isSupport })
        }
        assertEquals(1, most)
        assertEquals(1.3, rat.dmgMult, 1e-9)
    }

    @Test
    fun theGhostBuffEndsSoonAfterTheGhostDies() {
        val rig = Rig(5, playerPos = Vec2(1000f, 545f))
        val ghost = rig.system.spawn(EnemyType.GHOST, 6, Vec2(1500f, 545f))
        val rat = rig.system.spawn(EnemyType.RAT, 6, Vec2(1700f, 545f))
        rig.tick(1)
        rig.seconds(2.0)
        assertEquals(1.3, rat.dmgMult, 1e-9)
        ghost.takeDamage(1e9)
        rig.seconds(5.5)
        assertEquals(1.0, rat.dmgMult, 0.0)
        assertEquals(0.0, rat.buffSeconds, 0.0)
    }

    @Test
    fun aBuffedRatTakesThirtyPercentMoreHealth() {
        fun damageTaken(buffed: Boolean): Double {
            val rig = Rig(5, playerPos = Vec2(1000f, 545f))
            val rat = rig.system.spawn(EnemyType.RAT, 6, Vec2(1040f, 545f))
            if (buffed) rat.buff(1.3)
            repeat(120) { if (rig.player.hp == 100.0) rig.tick(1) }
            return 100.0 - rig.player.hp
        }
        assertTrue(damageTaken(false) > 0)
        assertEquals(damageTaken(false) * 1.3, damageTaken(true), 1e-6)
    }

    @Test
    fun roomLocksWarpsUntilEnemiesDieThenReportsCleared() {
        val runtime = GameRuntime(GameRandom(11))
        val player = Player(Vec2(0f, 0f), runtime)
        val level = LevelGenerator(GameRandom(11)).generate(1)
        val fight = level.rooms.first { it.def.spawnNodes.isNotEmpty() }
        val inst = RoomInstance(fight, runtime, player, 1)
        var cleared = 0
        inst.onCleared = { cleared++ }
        assertTrue(inst.enemies.enemyCount > 0)
        assertFalse(inst.warpsEnabled)
        runtime.flushDeferred()
        inst.enemies.enemies.toList().forEach { it.takeDamage(1e9) }
        assertEquals(0, inst.enemies.enemyCount)
        assertEquals(1, cleared)
    }

    @Test
    fun rewardItemsDroppedOnTheManholeAreMovedBesideItAndTheExitIsOfferedFromItsCentre() {
        var moved = 0
        for (seed in 0 until 200) {
            val runtime = GameRuntime(GameRandom(seed.toLong()))
            val player = Player(Vec2(0f, 0f), runtime)
            val level = LevelGenerator(runtime.random).generate(1 + seed % 7)
            val exitRoom = level.exitRoom!!
            val inst = RoomInstance(exitRoom, runtime, player, level.number)
            player.interaction.items = inst.items
            val c = exitRoom.center
            val knife = player.interaction.spawn(GameItem(c, ro.klooseduard.streetsofsibiu.logic.data.Weapons.KNIFE))
            var exited = 0
            inst.addExit { exited++ }
            player.interaction.fixtures = inst.fixtures.map { it.interactable }
            val inside = kotlin.math.abs(knife.x - c.x) <= RoomInstance.EXIT_HALF_WIDTH && kotlin.math.abs(knife.y - c.y) <= RoomInstance.EXIT_HALF_HEIGHT
            if (!inside) moved++
            player.body.position = c
            player.interaction.flushPhysicsQueries()
            player.interaction.process()
            assertEquals("seed $seed", "Exit Level", player.interaction.labelText)
            player.interaction.interactPressed()
            assertEquals("seed $seed", 1, exited)
        }
        assertEquals(200, moved)
    }

    @Test
    fun exitRoomRewardSequencePerLevelMatchesTheOriginal() {
        val expected = mapOf(
            1 to listOf(RewardPool.KNIFE, RewardPool.BIG_UPGRADES),
            2 to listOf(RewardPool.FIRST_WEAPONS, RewardPool.SMALL_DASH, RewardPool.BIG_UPGRADES),
            3 to listOf(RewardPool.BASIC_GUN, RewardPool.BIG_UPGRADES),
            4 to listOf(RewardPool.DASH, RewardPool.BIG_UPGRADES),
            5 to listOf(RewardPool.SECOND_WEAPONS, RewardPool.BASIC_PARRY, RewardPool.BIG_UPGRADES),
            6 to listOf(RewardPool.PARRY, RewardPool.BIG_UPGRADES),
            7 to listOf(RewardPool.BIG_UPGRADES, RewardPool.BIG_UPGRADES),
            8 to listOf(RewardPool.BIG_UPGRADES),
        )
        for ((lvl, pools) in expected) assertEquals("level $lvl", pools, LevelRules.exitRewards(lvl))
    }
}
