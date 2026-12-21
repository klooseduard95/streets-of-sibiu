package ro.klooseduard.streetsofsibiu.core.render

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.glutils.FrameBuffer
import com.badlogic.gdx.graphics.glutils.ShaderProgram
import com.badlogic.gdx.utils.Disposable
import com.badlogic.gdx.utils.ScreenUtils
import com.badlogic.gdx.utils.viewport.Viewport
import kotlin.math.roundToInt

class CrtOverlay : Disposable {
    private val shader = ShaderProgram(Gdx.files.internal("shaders/crt.vert"), Gdx.files.internal("shaders/crt.frag"))
    private val batch: SpriteBatch
    private var frameBuffer: FrameBuffer? = null
    private var x = 0
    private var y = 0
    private var width = 0
    private var height = 0
    private var time = 0f

    init {
        check(shader.isCompiled) { "CRT shader: ${shader.log}" }
        batch = SpriteBatch(1, shader)
        batch.disableBlending()
    }

    fun update(delta: Float) {
        time = (time + delta) % TIME_ROLLOVER
    }

    fun capture(viewport: Viewport, draw: () -> Unit) {
        val scaleX = Gdx.graphics.backBufferWidth.toFloat() / Gdx.graphics.width
        val scaleY = Gdx.graphics.backBufferHeight.toFloat() / Gdx.graphics.height
        x = (viewport.screenX * scaleX).roundToInt()
        y = (viewport.screenY * scaleY).roundToInt()
        width = maxOf(1, (viewport.screenWidth * scaleX).roundToInt())
        height = maxOf(1, (viewport.screenHeight * scaleY).roundToInt())
        val buffer = frameBuffer?.takeIf { it.width == width && it.height == height } ?: run {
            frameBuffer?.dispose()
            FrameBuffer(Pixmap.Format.RGBA8888, width, height, false).also {
                it.colorBufferTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest)
                it.colorBufferTexture.setWrap(Texture.TextureWrap.ClampToEdge, Texture.TextureWrap.ClampToEdge)
                frameBuffer = it
            }
        }
        viewport.apply()
        buffer.begin()
        ScreenUtils.clear(0f, 0f, 0f, 1f)
        draw()
        buffer.end()
    }

    fun draw() {
        val buffer = frameBuffer ?: return
        val backWidth = Gdx.graphics.backBufferWidth
        val backHeight = Gdx.graphics.backBufferHeight
        Gdx.gl.glViewport(0, 0, backWidth, backHeight)
        batch.projectionMatrix.setToOrtho2D(0f, 0f, backWidth.toFloat(), backHeight.toFloat())
        batch.begin()
        shader.setUniformf("u_origin", x.toFloat(), y.toFloat())
        shader.setUniformf("u_resolution", width.toFloat(), height.toFloat())
        shader.setUniformf("u_time", time)
        batch.draw(buffer.colorBufferTexture, x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat())
        batch.end()
    }

    override fun dispose() {
        frameBuffer?.dispose()
        batch.dispose()
        shader.dispose()
    }

    companion object {
        const val TIME_ROLLOVER = 3600f
    }
}
