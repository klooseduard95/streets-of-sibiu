package ro.klooseduard.streetsofsibiu.logic.world

import ro.klooseduard.streetsofsibiu.logic.data.LevelRules
import ro.klooseduard.streetsofsibiu.logic.math.Rect
import ro.klooseduard.streetsofsibiu.logic.math.Vec2
import ro.klooseduard.streetsofsibiu.logic.nav.RoomNav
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
            FinisherKind.EXIT -> if (level != LevelRules.BOSS_LEVEL) {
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
        val area = Interactable(room.center.x, room.center.y, "Exit Level", halfWidth = 109.5, halfHeight = 155.25)
        val fixture = Fixture(FixtureKind.EXIT, room.center, area).apply { alpha = 0.0 }
        area.interact = {
            area.isEnabled = false
            onExit()
        }
        fixtures += fixture
        runtime.createTween(enemies.root).tweenProperty({ fixture.alpha }, { fixture.alpha = it }, 1.0, 0.5)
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
