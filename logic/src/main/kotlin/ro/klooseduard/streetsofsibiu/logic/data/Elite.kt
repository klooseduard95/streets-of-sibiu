package ro.klooseduard.streetsofsibiu.logic.data

enum class Elite(val hpFactor: Double, val speedFactor: Double, val dropsPotion: Boolean) {
    SWIFT(1.5, 1.35, false),
    GOLDEN(2.0, 1.0, true);

    companion object {
        const val FIRST_LEVEL = 2
        const val EXTRA_POINTS = 10

        fun of(type: EnemyType): Elite? = when (type) {
            EnemyType.RAT, EnemyType.PIGEON, EnemyType.CRIMINAL -> SWIFT
            EnemyType.THIEF -> GOLDEN
            else -> null
        }

        fun chance(elite: Elite, level: Int): Double = when {
            level < FIRST_LEVEL -> 0.0
            elite == GOLDEN -> 0.02
            else -> minOf(0.35, 0.04 + 0.01 * level)
        }
    }
}
