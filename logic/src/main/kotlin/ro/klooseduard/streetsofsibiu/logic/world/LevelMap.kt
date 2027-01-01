package ro.klooseduard.streetsofsibiu.logic.world

import ro.klooseduard.streetsofsibiu.logic.math.Rect
import ro.klooseduard.streetsofsibiu.logic.math.Vec2

class LevelMap(private val level: Level, private val width: Float, private val height: Float) {
    private val visited = HashSet<LevelRoom>()
    private val left = level.rooms.minOf { it.worldBox.x }
    private val top = level.rooms.minOf { it.worldBox.y }
    private val worldWidth = level.rooms.maxOf { it.worldBox.right } - left
    private val worldHeight = level.rooms.maxOf { it.worldBox.bottom } - top
    private val scale = minOf(width / worldWidth, height / worldHeight)
    private val marginX = (width - worldWidth * scale) / 2
    private val marginY = (height - worldHeight * scale) / 2

    val rooms: List<LevelRoom> get() = level.rooms
    val exitRoom: LevelRoom? get() = level.exitRoom
    val doors: List<Vec2> = level.rooms.flatMap { it.doors }.filter { it.connection != null }.map { toMap(it.worldPosition) }.distinct()
    var current: LevelRoom = level.spawnRoom
        private set

    fun enter(room: LevelRoom) {
        current = room
        visited += room
    }

    fun isVisited(room: LevelRoom): Boolean = room in visited

    fun toMap(world: Vec2): Vec2 = Vec2(marginX + (world.x - left) * scale, marginY + (world.y - top) * scale)

    fun box(room: LevelRoom): Rect {
        val b = room.worldBox
        val p = toMap(Vec2(b.x, b.y))
        return Rect(p.x, p.y, b.width * scale, b.height * scale)
    }

    fun playerAt(roomPosition: Vec2): Vec2 = toMap(current.offset + roomPosition)
}
