package ro.klooseduard.streetsofsibiu.logic.world

import ro.klooseduard.streetsofsibiu.logic.GodotProjectSettings
import ro.klooseduard.streetsofsibiu.logic.math.Rect
import ro.klooseduard.streetsofsibiu.logic.math.Vec2

class CameraRig(
    var screenWidth: Float = GodotProjectSettings.VIEWPORT_WIDTH.toFloat(),
    var screenHeight: Float = GodotProjectSettings.VIEWPORT_HEIGHT.toFloat(),
) {
    var smoothingEnabled = true
    var smoothingSpeed = 5f
    var limitSmoothed = true

    var limitLeft = -10_000_000
    var limitTop = -10_000_000
    var limitRight = 10_000_000
    var limitBottom = 10_000_000

    var overscrollSide = 0f
    var overscrollTop = 0f
    var overscrollBottom = 0f

    private var first = true
    private var cameraPos = Vec2.ZERO
    private var smoothedPos = Vec2.ZERO

    var screenCenter = Vec2.ZERO
        private set

    val screenTopLeft: Vec2 get() = Vec2(screenCenter.x - screenWidth * 0.5f, screenCenter.y - screenHeight * 0.5f)

    fun enterTree() {
        first = true
    }

    fun setLimitsFromModuleBox(box: Rect) {
        val c = box.center
        limitTop = (c.y - box.height / 2).toInt()
        limitBottom = (c.y + box.height / 2).toInt()
        limitRight = (c.x + box.width / 2).toInt()
        limitLeft = (c.x - box.width / 2).toInt()
    }

    fun resetSmoothing(target: Vec2, delta: Float) {
        update(target, delta)
        smoothedPos = cameraPos
    }

    fun update(target: Vec2, delta: Float) {
        val w = screenWidth
        val h = screenHeight
        val minX = limitLeft - overscrollSide
        val maxX = limitRight + overscrollSide
        val minY = limitTop - overscrollTop
        val maxY = limitBottom + overscrollBottom
        val ret: Vec2
        if (!first) {
            var cx = target.x
            var cy = target.y
            if (limitSmoothed && smoothingEnabled) {
                val sx = cx - w * 0.5f
                val sy = cy - h * 0.5f
                if (minX > maxX - w) {
                    cx -= sx + (w - maxX - minX) / 2
                } else if (sx < minX) {
                    cx -= sx - minX
                } else if (sx + w > maxX) {
                    cx -= sx + w - maxX
                }
                if (minY > maxY - h) {
                    cy -= sy + (h - maxY - minY) / 2
                } else if (sy < minY) {
                    cy -= sy - minY
                } else if (sy + h > maxY) {
                    cy -= sy + h - maxY
                }
            }
            cameraPos = Vec2(cx, cy)
            if (smoothingEnabled) {
                val c = smoothingSpeed * delta
                smoothedPos = Vec2((cameraPos.x - smoothedPos.x) * c + smoothedPos.x, (cameraPos.y - smoothedPos.y) * c + smoothedPos.y)
                ret = smoothedPos
            } else {
                smoothedPos = cameraPos
                ret = cameraPos
            }
        } else {
            cameraPos = target
            smoothedPos = target
            ret = target
            first = false
        }

        var left = ret.x - w * 0.5f
        var top = ret.y - h * 0.5f
        if (!smoothingEnabled || !limitSmoothed) {
            if (minX > maxX - w) {
                left = (minX + maxX - w) / 2
            } else if (left < minX) {
                left = minX
            } else if (left + w > maxX) {
                left = maxX - w
            }
            if (minY > maxY - h) {
                top = (minY + maxY - h) / 2
            } else if (top < minY) {
                top = minY
            } else if (top + h > maxY) {
                top = maxY - h
            }
        }
        screenCenter = Vec2(left + w * 0.5f, top + h * 0.5f)
    }
}
