package ro.klooseduard.streetsofsibiu.core.ui

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g2d.Batch
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.Touchable
import ro.klooseduard.streetsofsibiu.logic.math.Vec2
import ro.klooseduard.streetsofsibiu.logic.world.LevelMap

class MiniMapView(private val ui: UiKit) : Actor() {
    var map: LevelMap? = null
    var playerPosition = Vec2.ZERO
    private val panel = ui.flat(Color(0f, 0f, 0f, 0.8f), corner = 6)

    init {
        touchable = Touchable.disabled
        setSize(WIDTH, HEIGHT)
    }

    override fun draw(batch: Batch, parentAlpha: Float) {
        val m = map ?: return
        panel.draw(batch, x, y, width, height)
        for (room in m.rooms) {
            val b = m.box(room)
            val color = when {
                room === m.current -> CURRENT
                m.isVisited(room) -> VISITED
                else -> UNVISITED
            }
            fill(batch, color, b.x + GAP, b.y + GAP, b.width - 2 * GAP, b.height - 2 * GAP)
        }
        for (d in m.doors) square(batch, DOOR, d, DOOR_SIZE)
        m.exitRoom?.let { room ->
            val b = m.box(room)
            val center = Vec2(b.x + b.width / 2, b.y + b.height / 2)
            square(batch, Color.BLACK, center, EXIT_SIZE + 4f)
            square(batch, EXIT, center, EXIT_SIZE)
        }
        val player = m.playerAt(playerPosition)
        square(batch, Color.BLACK, player, PLAYER_SIZE + 4f)
        square(batch, PLAYER, player, PLAYER_SIZE)
        batch.setColor(1f, 1f, 1f, 1f)
    }

    private fun square(batch: Batch, color: Color, at: Vec2, size: Float) = fill(batch, color, at.x - size / 2, at.y - size / 2, size, size)

    private fun fill(batch: Batch, color: Color, mapX: Float, mapY: Float, w: Float, h: Float) {
        batch.color = color
        batch.draw(ui.white, x + PADDING + mapX, y + height - PADDING - mapY - h, w, h)
    }

    companion object {
        const val WIDTH = 410f
        const val HEIGHT = 280f
        const val PADDING = 16f
        const val MAP_W = WIDTH - 2 * PADDING
        const val MAP_H = HEIGHT - 2 * PADDING
        private const val GAP = 1.5f
        private const val DOOR_SIZE = 8f
        private const val EXIT_SIZE = 14f
        private const val PLAYER_SIZE = 12f
        private val CURRENT = Color(0.95f, 0.95f, 1f, 1f)
        private val VISITED = Color(0.45f, 0.62f, 0.85f, 1f)
        private val UNVISITED = Color(0.36f, 0.34f, 0.44f, 1f)
        private val DOOR = Color(0.8f, 0.8f, 0.85f, 1f)
        private val EXIT = Color(0.25f, 0.85f, 0.35f, 1f)
        private val PLAYER = Color(1f, 0.75f, 0f, 1f)
    }
}
