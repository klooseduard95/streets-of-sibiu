package ro.klooseduard.streetsofsibiu.core.input

import com.badlogic.gdx.Application
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.InputAdapter
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.Batch
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.utils.TimeUtils
import com.badlogic.gdx.utils.viewport.Viewport
import ro.klooseduard.streetsofsibiu.logic.runtime.ActionInput
import ro.klooseduard.streetsofsibiu.logic.world.Action
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.exp
import kotlin.math.sqrt

class AimInput(
    private val actions: ActionInput<Action>,
    private val viewport: Viewport,
    private val physicsFrame: () -> Long,
    val usesStick: Boolean = Gdx.app.type == Application.ApplicationType.Android,
) : InputAdapter() {
    val aim = Vector2(VIEW_W * 0.75f, VIEW_H / 2)
    val direction = Vector2(1f, 0f)
    private val targetDirection = Vector2(1f, 0f)
    private var deflection = 0f
    private var targetDeflection = 0f
    var isTouching = false; private set
    private var pointer = -1
    private val origin = Vector2()
    private val knob = Vector2()
    private var firing = false
    private var leftDeadZone = false
    private var downAt = 0L
    private var tapReleaseAfter = -1L

    private fun toView(screenX: Int, screenY: Int): Vector2 =
        viewport.unproject(Vector2(screenX.toFloat(), screenY.toFloat())).let { it.set(it.x, VIEW_H - it.y) }

    private fun toStage(screenX: Int, screenY: Int): Vector2 = viewport.unproject(Vector2(screenX.toFloat(), screenY.toFloat()))

    override fun mouseMoved(screenX: Int, screenY: Int): Boolean {
        aim.set(toView(screenX, screenY))
        return false
    }

    override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
        if (button == Input.Buttons.RIGHT) {
            actions.press(Action.PARRY)
            return true
        }
        if (this.pointer >= 0) return false
        if (!usesStick) {
            this.pointer = pointer
            aim.set(toView(screenX, screenY))
            actions.press(Action.SHOOT)
            return true
        }
        val p = toStage(screenX, screenY)
        if (p.x <= VIEW_W / 2) return false
        this.pointer = pointer
        isTouching = true
        origin.set(p)
        knob.set(p)
        leftDeadZone = false
        downAt = TimeUtils.millis()
        return true
    }

    override fun touchDragged(screenX: Int, screenY: Int, pointer: Int): Boolean {
        if (pointer != this.pointer) return false
        if (!usesStick) {
            aim.set(toView(screenX, screenY))
            return true
        }
        val p = toStage(screenX, screenY)
        val dx = p.x - origin.x
        val dy = p.y - origin.y
        val len = sqrt(dx * dx + dy * dy)
        knob.set(if (len > RADIUS) origin.cpy().add(dx / len * RADIUS, dy / len * RADIUS) else p)
        if (len > DEAD_ZONE) {
            targetDirection.set(dx / len, -dy / len)
            targetDeflection = ((minOf(len, RADIUS) - DEAD_ZONE) / (RADIUS - DEAD_ZONE)).coerceIn(0f, 1f)
            if (!leftDeadZone) {
                direction.set(targetDirection)
                deflection = targetDeflection
            }
            leftDeadZone = true
            if (!firing) {
                actions.press(Action.SHOOT)
                firing = true
            }
        } else if (firing && len < RELEASE_ZONE) {
            actions.release(Action.SHOOT)
            firing = false
        }
        return true
    }

    override fun touchUp(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
        if (button == Input.Buttons.RIGHT) {
            actions.release(Action.PARRY)
            return true
        }
        if (pointer != this.pointer) return false
        this.pointer = -1
        if (!usesStick) {
            actions.release(Action.SHOOT)
            return true
        }
        isTouching = false
        if (firing) {
            actions.release(Action.SHOOT)
            firing = false
        } else if (!leftDeadZone && TimeUtils.timeSinceMillis(downAt) <= TAP_MILLIS) {
            actions.press(Action.SHOOT)
            tapReleaseAfter = physicsFrame()
        }
        return true
    }

    fun distance(weaponRange: Double?): Float = distanceFor(deflection, weaponRange)

    fun update(delta: Float) {
        if (isTouching && leftDeadZone) {
            steady(direction, targetDirection, delta)
            deflection += (targetDeflection - deflection) * (1f - exp(-delta / STEADY_SECONDS))
        }
        if (tapReleaseAfter >= 0 && physicsFrame() > tapReleaseAfter) {
            actions.release(Action.SHOOT)
            tapReleaseAfter = -1
        }
    }

    fun releaseAll() {
        pointer = -1
        isTouching = false
        firing = false
        tapReleaseAfter = -1
        actions.release(Action.PARRY)
        actions.release(Action.SHOOT)
    }

    fun draw(batch: Batch, circle: Texture) {
        if (!isTouching) return
        val old = batch.color.cpy()
        batch.color = Color(1f, 0.55f, 0.35f, 0.25f)
        batch.draw(circle, origin.x - RADIUS, origin.y - RADIUS, RADIUS * 2, RADIUS * 2)
        batch.color = Color(1f, 0.55f, 0.35f, 0.55f)
        batch.draw(circle, knob.x - 50f, knob.y - 50f, 100f, 100f)
        batch.color = old
    }

    companion object {
        private const val VIEW_W = 1920f
        private const val VIEW_H = 1080f
        const val RADIUS = 110f
        const val DEAD_ZONE = 35f
        const val RELEASE_ZONE = 25f
        const val NEAREST_SHARE = 0.6f
        const val STEADY_SECONDS = 0.07f
        const val TURN_SECONDS = 0.02f
        const val TURN_DEGREES = 25f
        const val MIN_DISTANCE = 150f
        const val MAX_DISTANCE = 650f
        const val TAP_MILLIS = 250L

        fun distanceFor(deflection: Float, weaponRange: Double?): Float {
            val max = minOf(weaponRange?.toFloat() ?: MAX_DISTANCE, MAX_DISTANCE)
            val min = minOf(maxOf(MIN_DISTANCE, max * NEAREST_SHARE), max)
            return min + deflection.coerceIn(0f, 1f) * (max - min)
        }

        fun steady(direction: Vector2, target: Vector2, delta: Float) {
            val turn = Math.toDegrees(atan2(direction.crs(target).toDouble(), direction.dot(target).toDouble())).toFloat()
            val quick = (abs(turn) / TURN_DEGREES).coerceIn(0f, 1f)
            val seconds = STEADY_SECONDS + (TURN_SECONDS - STEADY_SECONDS) * quick
            direction.rotateDeg(turn * (1f - exp(-delta / seconds))).nor()
        }

        fun keepInView(from: Vector2, to: Vector2, left: Float, bottom: Float, right: Float, top: Float): Vector2 {
            var share = 1f
            val dx = to.x - from.x
            val dy = to.y - from.y
            if (dx > 0f) share = minOf(share, (right - from.x) / dx) else if (dx < 0f) share = minOf(share, (left - from.x) / dx)
            if (dy > 0f) share = minOf(share, (top - from.y) / dy) else if (dy < 0f) share = minOf(share, (bottom - from.y) / dy)
            share = share.coerceIn(0f, 1f)
            return Vector2(from.x + dx * share, from.y + dy * share)
        }
    }
}
