package ro.klooseduard.streetsofsibiu.core.render

import com.badlogic.gdx.graphics.g2d.SpriteBatch
import ro.klooseduard.streetsofsibiu.logic.data.rooms.RoomDef
import ro.klooseduard.streetsofsibiu.logic.data.rooms.RoomTileSet
import ro.klooseduard.streetsofsibiu.logic.math.Vec2
import kotlin.math.ceil
import kotlin.math.floor

class RoomRenderer(private val atlas: PaddedTileAtlas) {
    private val size = RoomTileSet.TILE_SIZE

    fun drawSurroundings(batch: SpriteBatch, room: RoomDef, viewTopLeft: Vec2, viewWidth: Float, viewHeight: Float) {
        batch.setColor(SURROUNDINGS_SHADE, SURROUNDINGS_SHADE, SURROUNDINGS_SHADE, 1f)
        for (y in floor(viewTopLeft.y / size).toInt()..floor((viewTopLeft.y + viewHeight) / size).toInt()) {
            for (x in floor(viewTopLeft.x / size).toInt()..floor((viewTopLeft.x + viewWidth) / size).toInt()) {
                val tile = room.surroundingAt(x, y) ?: continue
                batch.draw(atlas.region(tile.x, tile.y), (x * size).toFloat(), (y * size).toFloat(), size.toFloat(), size.toFloat())
            }
        }
        batch.setColor(1f, 1f, 1f, 1f)
    }

    fun draw(batch: SpriteBatch, room: RoomDef, origin: Vec2, viewTopLeft: Vec2, viewWidth: Float, viewHeight: Float, skipVoid: Boolean = false) {
        val tiles = room.tiles
        val x0 = maxOf(tiles.minX, floor((viewTopLeft.x - origin.x) / size).toInt() - 1)
        val y0 = maxOf(tiles.minY, floor((viewTopLeft.y - origin.y) / size).toInt() - 1)
        val x1 = minOf(tiles.minX + tiles.width - 1, ceil((viewTopLeft.x + viewWidth - origin.x) / size).toInt())
        val y1 = minOf(tiles.minY + tiles.height - 1, ceil((viewTopLeft.y + viewHeight - origin.y) / size).toInt())
        for (y in y0..y1) for (x in x0..x1) {
            val atlas = tiles.atlasAt(x, y) ?: continue
            if (skipVoid && RoomTileSet.isVoid(atlas)) continue
            batch.draw(this.atlas.region(atlas.x, atlas.y), origin.x + x * size, origin.y + y * size, size.toFloat(), size.toFloat())
        }
    }

    private companion object {
        const val SURROUNDINGS_SHADE = 0.5f
    }
}
