package ro.klooseduard.streetsofsibiu.logic.data

import ro.klooseduard.streetsofsibiu.logic.runtime.GameRandom

class Loot(private val random: GameRandom) {
    private var left = MAX_PER_LEVEL

    fun startLevel() {
        left = MAX_PER_LEVEL
    }

    fun roll(type: EnemyType, summoned: Boolean): ConsumableDef? {
        if (summoned || left == 0 || random.randf() >= chance(type)) return null
        return takePotion()
    }

    fun takePotion(): ConsumableDef {
        if (left > 0) left--
        return potions[random.randiRange(0, potions.size - 1)]
    }

    companion object {
        const val MAX_PER_LEVEL = 2
        private const val HEALTH_WEIGHT = 3

        private val potions = Consumables.all.flatMap { potion -> List(if (potion == Consumables.HEALTH) HEALTH_WEIGHT else 1) { potion } }

        fun chance(type: EnemyType): Double = when (type) {
            EnemyType.RAT, EnemyType.PIGEON -> 0.02
            EnemyType.THIEF -> 0.03
            EnemyType.CRIMINAL, EnemyType.GHOST -> 0.05
            EnemyType.MARSHMALLOW -> 0.10
            EnemyType.KING_ROTTA, EnemyType.PIGEON_KING -> 0.0
        }
    }
}
