package ro.klooseduard.streetsofsibiu.core

import com.badlogic.gdx.utils.viewport.Viewport
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import ro.klooseduard.streetsofsibiu.core.platform.SafeArea

class SafeAreaTest {
    private fun area(width: Int, height: Int, worldW: Float, worldH: Float): SafeArea.Rect {
        val viewport = object : Viewport() {}
        viewport.setWorldSize(worldW, worldH)
        viewport.setScreenBounds(0, 0, width, height)
        return SafeArea.inView(viewport, width, height, 1920f, 1080f)
    }

    @After
    fun reset() {
        SafeArea.left = 0
    }

    @Test
    fun theEdgesReachTheWholeScreen() {
        assertEquals(SafeArea.Rect(0f, 0f, 1920f, 1080f), area(1920, 1080, 1920f, 1080f))
        assertEquals(SafeArea.Rect(-240f, 0f, 2160f, 1080f), area(2400, 1080, 2400f, 1080f))
        assertEquals(SafeArea.Rect(-210f, 0f, 2130f, 1080f), area(2340, 1080, 2340f, 1080f))
        assertEquals(SafeArea.Rect(0f, -180f, 1920f, 1260f), area(1600, 1200, 1920f, 1440f))
    }

    @Test
    fun aCameraCutoutMovesOnlyItsSide() {
        SafeArea.left = 100
        assertEquals(SafeArea.Rect(-140f, 0f, 2160f, 1080f), area(2400, 1080, 2400f, 1080f))
    }
}
