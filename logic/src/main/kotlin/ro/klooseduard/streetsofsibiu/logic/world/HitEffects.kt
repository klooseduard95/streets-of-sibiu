package ro.klooseduard.streetsofsibiu.logic.world

import ro.klooseduard.streetsofsibiu.logic.math.Vec2
import java.util.Locale
import java.util.Random
import kotlin.math.abs
import kotlin.math.max

enum class DamageKind { NORMAL, CRITICAL, PLAYER }

class DamageNumber(val text: String, val kind: DamageKind, val x: Float, private val startY: Float) {
    var age = 0.0; internal set
    val y: Float get() = startY - (HitEffects.NUMBER_RISE * (age / HitEffects.NUMBER_SECONDS)).toFloat()
    val alpha: Float get() = (2.0 * (1.0 - age / HitEffects.NUMBER_SECONDS)).coerceIn(0.0, 1.0).toFloat()
}

class HitEffects(private val random: Random = Random()) {
    val numbers = ArrayDeque<DamageNumber>()
    var shake = 0.0; private set
    var shakeOffset = Vec2.ZERO; private set

    fun enemyHit(at: Vec2, damage: Double, isCritical: Boolean) {
        add(damage, if (isCritical) DamageKind.CRITICAL else DamageKind.NORMAL, at, "")
        if (isCritical) shakeAtLeast(CRITICAL_SHAKE)
    }

    fun enemyKilled(isBoss: Boolean) = shakeAtLeast(if (isBoss) 1.0 else KILL_SHAKE)

    fun playerHit(at: Vec2, damage: Double) {
        add(kotlin.math.ceil(damage), DamageKind.PLAYER, at, "-")
        shakeAtLeast((PLAYER_MIN_SHAKE + damage / 60.0).coerceAtMost(1.0))
    }

    fun update(delta: Double) {
        numbers.forEach { it.age += delta }
        numbers.removeAll { it.age >= NUMBER_SECONDS }
        shake = max(0.0, shake - delta * SHAKE_DECAY)
        val reach = MAX_SHAKE * shake * shake
        shakeOffset = if (reach == 0.0) Vec2.ZERO else Vec2((reach * spread()).toFloat(), (reach * spread()).toFloat())
    }

    fun clear() {
        numbers.clear()
        shake = 0.0
        shakeOffset = Vec2.ZERO
    }

    private fun add(damage: Double, kind: DamageKind, at: Vec2, prefix: String) {
        if (damage <= 0.0) return
        if (numbers.size >= MAX_NUMBERS) numbers.removeFirst()
        numbers.addLast(DamageNumber(prefix + format(damage), kind, at.x + (spread() * NUMBER_SPREAD).toFloat(), at.y - NUMBER_START))
    }

    private fun shakeAtLeast(amount: Double) {
        shake = max(shake, amount)
    }

    private fun spread() = random.nextDouble() * 2.0 - 1.0

    companion object {
        const val NUMBER_SECONDS = 0.7
        const val NUMBER_RISE = 70.0
        const val NUMBER_START = 45f
        const val NUMBER_SPREAD = 25.0
        const val MAX_NUMBERS = 40
        const val MAX_SHAKE = 22.0
        const val SHAKE_DECAY = 2.5
        const val CRITICAL_SHAKE = 0.5
        const val KILL_SHAKE = 0.45
        const val PLAYER_MIN_SHAKE = 0.5

        fun format(damage: Double): String {
            val rounded = Math.round(damage * 10) / 10.0
            return if (abs(rounded - Math.rint(rounded)) < 0.05) "%.0f".format(Locale.ROOT, rounded) else "%.1f".format(Locale.ROOT, rounded)
        }
    }
}
