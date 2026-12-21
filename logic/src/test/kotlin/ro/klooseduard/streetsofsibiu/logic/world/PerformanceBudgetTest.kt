package ro.klooseduard.streetsofsibiu.logic.world

import org.junit.Assert.assertTrue
import org.junit.Test
import ro.klooseduard.streetsofsibiu.logic.data.EnemyType
import ro.klooseduard.streetsofsibiu.logic.data.SpawnTables
import ro.klooseduard.streetsofsibiu.logic.data.rooms.RoomCatalog
import ro.klooseduard.streetsofsibiu.logic.data.rooms.RoomDef
import ro.klooseduard.streetsofsibiu.logic.math.Vec2
import ro.klooseduard.streetsofsibiu.logic.nav.RoomNav
import ro.klooseduard.streetsofsibiu.logic.runtime.FrameHooks
import ro.klooseduard.streetsofsibiu.logic.runtime.GameLoop
import ro.klooseduard.streetsofsibiu.logic.runtime.GameRandom
import ro.klooseduard.streetsofsibiu.logic.runtime.GameRuntime
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

class PerformanceBudgetTest {
    private class Result(val room: String, val enemies: Int, val moving: Int, val avgMs: Double, val p99Ms: Double, val maxMs: Double)

    private val mix = listOf(EnemyType.THIEF, EnemyType.CRIMINAL, EnemyType.RAT, EnemyType.PIGEON, EnemyType.THIEF, EnemyType.GHOST)

    private fun measure(room: RoomDef, count: Int): Result {
        val runtime = GameRuntime(GameRandom(7))
        val stops = room.spawnNodes.map { it.position }.ifEmpty { listOf(room.moduleBox.center) }
        val centre = stops.first()
        val player = Player(centre, runtime)
        player.canTakeDmg = false
        val system = EnemySystem(runtime, player)
        system.attach(RoomCollision.world(room), RoomNav.mesh(room))
        repeat(count) { i ->
            val angle = i * 2.399
            val r = 120f + 160f * (i % 7) / 6f
            system.spawn(mix[i % mix.size], 8, Vec2(centre.x + r * cos(angle).toFloat(), centre.y + r * sin(angle).toFloat()))
        }
        val loop = GameLoop(runtime, object : FrameHooks {
            override fun flushPhysicsQueries() = system.flushPhysicsQueries()
            override fun physicsProcess(delta: Double) = system.physicsProcess(delta)
            override fun process(delta: Double) = system.process(delta)
        })
        var frame = 0
        var movingFrames = 0L
        fun step(): Long {
            if (frame % RELOCATE_EVERY == 0) player.body.position = stops[(frame / RELOCATE_EVERY) % stops.size]
            frame++
            val before = system.enemies.map { it.position }
            val start = System.nanoTime()
            loop.advance(1.0 / 60)
            val took = System.nanoTime() - start
            movingFrames += system.enemies.zip(before).count { (e, p) -> e.position != p }
            return took
        }
        repeat(WARM_UP) { step() }
        movingFrames = 0
        val samples = LongArray(MEASURED) { step() }
        val moving = (movingFrames / MEASURED).toInt()
        samples.sort()
        return Result(room.id, system.enemies.size, moving, samples.average() / 1e6, samples[(MEASURED * 0.99).toInt()] / 1e6, samples.last() / 1e6)
    }

    @Test
    fun worstCaseRoomsStayWellInsideTheFrameBudget() {
        val byNodes = RoomCatalog.all.maxBy { it.spawnNodes.size }
        val byArea = RoomCatalog.all.maxBy { it.moduleBox.width * it.moduleBox.height }
        val results = mutableListOf<Result>()
        for (room in listOf(byNodes, byArea).distinct()) {
            val realistic = maxOf(1, room.spawnNodes.size) * SpawnTables.forLevel(8).maxCount
            results += measure(room, realistic)
            results += measure(room, realistic * 3)
        }
        results.forEach {
            println(String.format(Locale.ROOT, "PERF room=%s enemies=%d moving=%d avg=%.3fms p99=%.3fms max=%.3fms", it.room, it.enemies, it.moving, it.avgMs, it.p99Ms, it.maxMs))
        }
        results.forEach { assertTrue("${it.room} x${it.enemies}: ${it.avgMs} ms per frame", it.avgMs < BUDGET_MS) }
    }

    companion object {
        const val WARM_UP = 300
        const val MEASURED = 1800
        const val BUDGET_MS = 4.0
        const val RELOCATE_EVERY = 120
    }
}
