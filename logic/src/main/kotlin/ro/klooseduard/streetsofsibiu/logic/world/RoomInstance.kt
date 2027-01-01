package ro.klooseduard.streetsofsibiu.logic.world

import ro.klooseduard.streetsofsibiu.logic.data.EnemyType
import ro.klooseduard.streetsofsibiu.logic.data.LevelRules
import ro.klooseduard.streetsofsibiu.logic.math.Rect
import ro.klooseduard.streetsofsibiu.logic.math.Vec2
import ro.klooseduard.streetsofsibiu.logic.nav.RoomNav
import ro.klooseduard.streetsofsibiu.logic.physics.DVec
import ro.klooseduard.streetsofsibiu.logic.physics.StaticWorld
import ro.klooseduard.streetsofsibiu.logic.runtime.GameRuntime

enum class FixtureKind(val texture: String) {
    EXIT("background/background_assets/manhole_portal.png"),
    GARBAGE_BIN("background/finishers/garbagebin.png"),
}

class Fixture(val kind: FixtureKind, val position: Vec2, val interactable: Interactable) {
    var alpha = 1.0
}

class RoomInstance(val room: LevelRoom, private val runtime: GameRuntime, player: Player, val level: Int) {
    val world = StaticWorld(RoomCollision.solids(room.def) + room.barricadeRects)
    val enemies = EnemySystem(runtime, player)
    val items = mutableListOf<GameItem>()
    val fixtures = mutableListOf<Fixture>()
    private val insideDoor = HashSet<LevelDoor>()
    var warpsEnabled = true
        private set
    var onCleared: (RoomInstance) -> Unit = {}

    init {
        enemies.attach(world, RoomNav.mesh(room.def))
        enemies.onEnemyCountChanged = { count ->
            if (count == 0) onCleared(this) else disableWarps()
        }
        for (node in room.def.spawnNodes) enemies.spawnFromNode(node.position, node.spawnRadius, level)
    }

    fun spawnFinisherContent(onConsumable: () -> Unit, onBoss: () -> Unit) {
        when (room.finisher) {
            FinisherKind.EXIT -> if (level == LevelRules.MINI_BOSS_LEVEL) {
                enemies.spawn(EnemyType.PIGEON_KING, level, room.center)
            } else if (level != LevelRules.BOSS_LEVEL) {
                repeat(LevelRules.EXIT_SPAWN_NODES) { enemies.spawnFromNode(room.center, SPAWN_RADIUS, level) }
            } else {
                onBoss()
            }
            FinisherKind.CONSUMABLE -> {
                val area = Interactable(room.center.x, room.center.y - 1f, "Choose a consumable", halfWidth = 66.0, halfHeight = 108.5)
                area.interact = {
                    area.isEnabled = false
                    onConsumable()
                }
                fixtures += Fixture(FixtureKind.GARBAGE_BIN, room.center, area)
            }
            null -> Unit
        }
    }

    fun addExit(onExit: () -> Unit) {
        val area = Interactable(room.center.x, room.center.y, "Exit Level", halfWidth = EXIT_HALF_WIDTH, halfHeight = EXIT_HALF_HEIGHT)
        val fixture = Fixture(FixtureKind.EXIT, room.center, area).apply { alpha = 0.0 }
        area.interact = {
            area.isEnabled = false
            onExit()
        }
        fixtures += fixture
        for (item in items) {
            if (kotlin.math.abs(item.x - room.center.x) <= EXIT_HALF_WIDTH && kotlin.math.abs(item.y - room.center.y) <= EXIT_HALF_HEIGHT) {
                freeSpotBesideExit(Vec2(item.x, item.y))?.let(item::moveTo)
            }
        }
        runtime.createTween(enemies.root).tweenProperty({ fixture.alpha }, { fixture.alpha = it }, 1.0, 0.5)
    }

    private fun freeSpotBesideExit(from: Vec2): Vec2? {
        val c = room.center
        val dx = (EXIT_HALF_WIDTH + ITEM_CLEARANCE).toFloat()
        val dy = (EXIT_HALF_HEIGHT + ITEM_CLEARANCE).toFloat()
        val candidates = listOf(Vec2(from.x, c.y + dy), Vec2(from.x, c.y - dy), Vec2(c.x + dx, from.y), Vec2(c.x - dx, from.y))
        return candidates.firstOrNull { isFreeSpot(it) }
    }

    private fun isFreeSpot(p: Vec2): Boolean {
        if (!room.def.moduleBox.contains(p)) return false
        val m = ITEM_CLEARANCE / 2
        if (world.queryStatic(p.x - m, p.y - m, p.x + m, p.y + m).isNotEmpty()) return false
        val end = enemies.query.path(DVec(room.center.x.toDouble(), room.center.y.toDouble()), DVec(p.x.toDouble(), p.y.toDouble())).lastOrNull() ?: return false
        return kotlin.math.hypot(end.x - p.x, end.y - p.y) <= 5.0
    }

    fun enableWarps() {
        warpsEnabled = true
    }

    fun disableWarps() {
        warpsEnabled = false
        insideDoor.clear()
    }

    fun setActive(active: Boolean) {
        enemies.root.setAttached(active)
        if (!active) insideDoor.clear()
    }

    fun doorEntered(position: Vec2, radius: Double, halfSegment: Double): LevelDoor? {
        if (!warpsEnabled) return null
        var entered: LevelDoor? = null
        for (door in room.doors) {
            val inside = capsuleOverlapsRect(position, radius, halfSegment, door.def.teleporter)
            if (inside && door !in insideDoor) {
                insideDoor += door
                if (entered == null && door.connection != null) entered = door
            } else if (!inside) {
                insideDoor -= door
            }
        }
        return entered
    }

    fun markInside(position: Vec2, radius: Double, halfSegment: Double) {
        insideDoor.clear()
        for (door in room.doors) if (capsuleOverlapsRect(position, radius, halfSegment, door.def.teleporter)) insideDoor += door
    }

    companion object {
        const val SPAWN_RADIUS = 100
        const val EXIT_HALF_WIDTH = 109.5
        const val EXIT_HALF_HEIGHT = 155.25
        const val ITEM_CLEARANCE = 60.0

        fun capsuleOverlapsRect(p: Vec2, radius: Double, halfSegment: Double, r: Rect): Boolean {
            val cx = p.x.toDouble().coerceIn(r.x.toDouble(), r.right.toDouble())
            val top = p.y - halfSegment
            val bottom = p.y + halfSegment
            val cy = when {
                bottom < r.y -> r.y.toDouble()
                top > r.bottom -> r.bottom.toDouble()
                else -> null
            }
            val dx = p.x - cx
            if (cy == null) return kotlin.math.abs(dx) <= radius
            val sy = if (cy < top) top else if (cy > bottom) bottom else cy
            val dy = sy - cy
            return dx * dx + dy * dy <= radius * radius
        }
    }
}
