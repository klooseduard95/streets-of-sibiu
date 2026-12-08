package ro.klooseduard.streetsofsibiu.logic.world

import ro.klooseduard.streetsofsibiu.logic.data.LevelRules
import ro.klooseduard.streetsofsibiu.logic.data.RoomType
import ro.klooseduard.streetsofsibiu.logic.data.rooms.DoorDef
import ro.klooseduard.streetsofsibiu.logic.data.rooms.DoorOrientation
import ro.klooseduard.streetsofsibiu.logic.data.rooms.RoomCatalog
import ro.klooseduard.streetsofsibiu.logic.data.rooms.RoomDef
import ro.klooseduard.streetsofsibiu.logic.data.rooms.RoomTileSet
import ro.klooseduard.streetsofsibiu.logic.math.Rect
import ro.klooseduard.streetsofsibiu.logic.math.Vec2
import ro.klooseduard.streetsofsibiu.logic.runtime.GameRandom

enum class FinisherKind { EXIT, CONSUMABLE }

class LevelDoor(val room: LevelRoom, val def: DoorDef) {
    var orientation: DoorOrientation? = def.orientation
    var connection: LevelDoor? = null
    var barricade: DoorOrientation? = null
        internal set

    val worldPosition: Vec2 get() = room.offset + def.transform.position
}

class LevelRoom(val def: RoomDef, val offset: Vec2) {
    val doors: List<LevelDoor> = def.doors.map { LevelDoor(this, it) }
    var type: RoomType? = null
    var finisher: FinisherKind? = null
    val isExitRoom: Boolean get() = finisher == FinisherKind.EXIT
    val worldBox: Rect get() = def.moduleBox.translated(offset)
    val center: Vec2 get() = def.moduleBox.center

    val barricadeRects: List<Rect>
        get() = doors.flatMap { door ->
            val o = door.barricade ?: return@flatMap emptyList()
            val p = door.def.transform.position
            val size = RoomTileSet.TILE_SIZE.toFloat()
            LevelRules.barricadeCells(o).map { (cx, cy) -> Rect(p.x + cx * size, p.y + cy * size, size, size) }
        }
}

class Level(val number: Int, val rooms: List<LevelRoom>) {
    val spawnRoom: LevelRoom get() = rooms.first()
    val exitRoom: LevelRoom? get() = rooms.firstOrNull { it.isExitRoom }
}

class LevelGenerator(private val random: GameRandom, private val catalog: (String) -> RoomDef = RoomCatalog::room) {
    private val rooms = mutableListOf<LevelRoom>()
    private var hasExit = false

    fun generate(level: Int): Level {
        rooms.clear()
        hasExit = false
        val spawn = LevelRoom(catalog(RoomCatalog.SPAWN_ROOM), Vec2.ZERO)
        rooms += spawn
        generateAll(spawn, LevelRules.generationDepth(level))
        return Level(level, rooms.toList())
    }

    private fun generateAll(room: LevelRoom, depth: Int) {
        val order = room.doors.toMutableList()
        random.shuffle(order)
        for (door in order) generateFromNode(door, depth)
    }

    private fun generateFromNode(n: LevelDoor, depth: Int) {
        val pools = LevelRules.poolsForDepth(depth).toMutableList()
        while (pools.isNotEmpty()) {
            val pool = pools.removeAt(random.randiRange(0, pools.size - 1))
            val candidates = pool.rooms.toMutableList()
            while (candidates.isNotEmpty()) {
                val id = candidates.removeAt(random.randiRange(0, candidates.size - 1))
                val def = catalog(id)
                val wanted = n.orientation?.opposite
                val connectingDef = def.doors.firstOrNull { it.orientation == wanted } ?: continue
                val offset = n.worldPosition - connectingDef.transform.position
                val box = def.moduleBox.translated(offset)
                if (rooms.any { it.worldBox.overlaps(box) }) continue
                val newRoom = LevelRoom(def, offset)
                val connecting = newRoom.doors.first { it.def === connectingDef }
                connecting.orientation = null
                connecting.connection = n
                n.connection = connecting
                n.orientation = null
                rooms += newRoom
                newRoom.type = pool.type
                if (depth == 1) createFinisher(newRoom)
                if (depth >= 2) generateAll(newRoom, depth - 1)
                return
            }
        }
        n.orientation?.let { n.barricade = it }
    }

    private fun createFinisher(room: LevelRoom) {
        if (!hasExit) {
            hasExit = true
            room.finisher = FinisherKind.EXIT
        } else {
            random.randiRange(1, 100)
            room.finisher = FinisherKind.CONSUMABLE
        }
    }
}
