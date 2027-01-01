package ro.klooseduard.streetsofsibiu.core.platform

import com.badlogic.gdx.utils.viewport.Viewport

object SafeArea {
    @Volatile var left = 0
    @Volatile var top = 0
    @Volatile var right = 0
    @Volatile var bottom = 0

    data class Rect(val left: Float, val top: Float, val right: Float, val bottom: Float)

    fun inView(viewport: Viewport, screenWidth: Int, screenHeight: Int, viewW: Float, viewH: Float): Rect {
        val scaleX = viewport.screenWidth / viewport.worldWidth
        val scaleY = viewport.screenHeight / viewport.worldHeight
        if (scaleX <= 0f || scaleY <= 0f) return Rect(0f, 0f, viewW, viewH)
        val viewTopOnScreen = screenHeight - viewport.screenY - viewport.screenHeight
        val extraX = (viewport.worldWidth - viewW) / 2
        val extraY = (viewport.worldHeight - viewH) / 2
        val l = (left - viewport.screenX) / scaleX - extraX
        val r = (screenWidth - right - viewport.screenX) / scaleX - extraX
        val t = (top - viewTopOnScreen) / scaleY - extraY
        val b = (screenHeight - bottom - viewTopOnScreen) / scaleY - extraY
        return Rect(
            l.coerceIn(-extraX, viewW + extraX), t.coerceIn(-extraY, viewH + extraY),
            r.coerceIn(-extraX, viewW + extraX), b.coerceIn(-extraY, viewH + extraY),
        )
    }
}
