package ro.klooseduard.streetsofsibiu.core

import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.utils.viewport.Viewport
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import ro.klooseduard.streetsofsibiu.core.input.AimInput
import ro.klooseduard.streetsofsibiu.logic.data.Weapons
import ro.klooseduard.streetsofsibiu.logic.runtime.ActionInput
import ro.klooseduard.streetsofsibiu.logic.runtime.GameRuntime
import ro.klooseduard.streetsofsibiu.logic.world.Action
import kotlin.math.abs

class AimStickTest {
    private val viewport = object : Viewport() {
        override fun unproject(touchCoords: Vector2): Vector2 = touchCoords
    }
    private val actions = ActionInput<Action>(GameRuntime())
    private val aim = AimInput(actions, viewport, { 0L }, usesStick = true)
    private val frame = 1f / 60f

    @Test
    fun theFirstPushAimsAtOnceAndATurnIsFinishedQuickly() {
        aim.touchDown(1400, 500, 0, 0)
        aim.touchDragged(1500, 500, 0)
        assertEquals(1f, aim.direction.x, 1e-4f)
        aim.touchDragged(1300, 500, 0)
        repeat(12) { aim.update(frame) }
        assertTrue("${aim.direction}", aim.direction.x < -0.98f)
        assertEquals(1f, aim.direction.len(), 1e-3f)
    }

    @Test
    fun aTremblingThumbBarelyMovesTheAim() {
        aim.touchDown(1400, 500, 0, 0)
        aim.touchDragged(1480, 500, 0)
        var widest = 0f
        repeat(60) { step ->
            aim.touchDragged(1480, if (step % 2 == 0) 506 else 494, 0)
            aim.update(frame)
            widest = maxOf(widest, abs(aim.direction.angleDeg().let { if (it > 180f) it - 360f else it }))
        }
        assertTrue("$widest", widest < 2f)
    }

    @Test
    fun firingDoesNotFlickerAtTheEdgeOfTheDeadZone() {
        aim.touchDown(1400, 500, 0, 0)
        aim.touchDragged(1437, 500, 0)
        assertTrue(actions.isPressed(Action.SHOOT))
        aim.touchDragged(1432, 500, 0)
        assertTrue(actions.isPressed(Action.SHOOT))
        aim.touchDragged(1420, 500, 0)
        assertFalse(actions.isPressed(Action.SHOOT))
    }

    @Test
    fun theCrosshairMovesLittleWithTheTravelOfTheStick() {
        val range = Weapons.NEGEV.maxRange
        assertEquals(390f, AimInput.distanceFor(0f, range), 0.01f)
        assertEquals(150f, AimInput.distanceFor(0f, Weapons.KNIFE.maxRange), 0.01f)
    }

    @Test
    fun theCrosshairStaysOnTheScreenInTheSameDirection() {
        val shown = AimInput.keepInView(Vector2(900f, 540f), Vector2(1000f, 1190f), 0f, 0f, 1920f, 1040f)
        assertEquals(1040f, shown.y, 0.01f)
        assertEquals(900f + 100f * 500f / 650f, shown.x, 0.01f)
        val inside = AimInput.keepInView(Vector2(900f, 540f), Vector2(1000f, 600f), 0f, 0f, 1920f, 1040f)
        assertEquals(1000f, inside.x, 0.01f)
        assertEquals(600f, inside.y, 0.01f)
    }
}
