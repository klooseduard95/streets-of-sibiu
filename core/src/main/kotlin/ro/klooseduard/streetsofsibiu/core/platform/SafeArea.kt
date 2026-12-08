package ro.klooseduard.streetsofsibiu.core.platform

import com.badlogic.gdx.utils.viewport.Viewport

object SafeArea {
    @Volatile var left = 0
    @Volatile var top = 0
    @Volatile var right = 0
    @Volatile var bottom = 0

    data class Rect(val left: Float, val top: Float, val right: Float, val bottom: Float)

    fun inView(viewport: Viewport, screenWidth: Int, screenHeight: Int, viewW: Float, viewH: Float): Rect {
        val scaleX = viewport.screenWidth / viewW
        val scaleY = viewport.screenHeight / viewH
        if (scaleX <= 0f || scaleY <= 0f) return Rect(0f, 0f, viewW, viewH)
        val viewTopOnScreen = screenHeight - viewport.screenY - viewport.screenHeight
        val l = (left - viewport.screenX) / scaleX
        val r = (screenWidth - right - viewport.screenX) / scaleX
        val t = (top - viewTopOnScreen) / scaleY
        val b = (screenHeight - bottom - viewTopOnScreen) / scaleY
        return Rect(l.coerceIn(0f, viewW), t.coerceIn(0f, viewH), r.coerceIn(0f, viewW), b.coerceIn(0f, viewH))
    }
}
