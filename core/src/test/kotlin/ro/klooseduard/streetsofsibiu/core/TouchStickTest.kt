package ro.klooseduard.streetsofsibiu.core

import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.utils.viewport.Viewport
import org.junit.Assert.assertEquals
import org.junit.Test
import ro.klooseduard.streetsofsibiu.core.input.TouchStick
import ro.klooseduard.streetsofsibiu.logic.runtime.ActionInput
import ro.klooseduard.streetsofsibiu.logic.runtime.GameRuntime
import ro.klooseduard.streetsofsibiu.logic.world.Action

class TouchStickTest {
    private val viewport = object : Viewport() {
        override fun unproject(touchCoords: Vector2): Vector2 = touchCoords
    }
    private val actions = ActionInput<Action>(GameRuntime())
    private val stick = TouchStick(actions, viewport)

    private fun pressed() = Action.entries.filter(actions::isPressed).toSet()

    @Test
    fun smallMovesCountAfterTheDeadZone() {
        stick.touchDown(400, 400, 0, 0)
        stick.touchDragged(417, 400, 0)
        assertEquals(emptySet<Action>(), pressed())
        stick.touchDragged(420, 400, 0)
        assertEquals(setOf(Action.MOVE_RIGHTWARD), pressed())
    }

    @Test
    fun theCentreFollowsTheThumbSoTurningBackIsQuick() {
        stick.touchDown(300, 400, 0, 0)
        stick.touchDragged(700, 400, 0)
        assertEquals(setOf(Action.MOVE_RIGHTWARD), pressed())
        stick.touchDragged(590, 400, 0)
        assertEquals(setOf(Action.MOVE_LEFTWARD), pressed())
        stick.touchUp(590, 400, 0, 0)
        assertEquals(emptySet<Action>(), pressed())
    }

    @Test
    fun aTouchLeftOfTheOldFrameStartsTheStick() {
        stick.touchDown(-200, 300, 0, 0)
        stick.touchDragged(-200, 360, 0)
        assertEquals(setOf(Action.MOVE_FORWARD), pressed())
    }
}
