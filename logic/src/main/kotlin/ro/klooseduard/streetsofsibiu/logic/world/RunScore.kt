package ro.klooseduard.streetsofsibiu.logic.world

import ro.klooseduard.streetsofsibiu.logic.data.Elite
import ro.klooseduard.streetsofsibiu.logic.data.EnemyType
import java.util.Locale

class RunScore {
    var points = 0; private set
    var kills = 0; private set
    var levelsCleared = 0; private set
    var seconds = 0.0; private set
    var winSeconds: Int? = null; private set
    val isWon: Boolean get() = winSeconds != null

    fun enemyKilled(type: EnemyType, summoned: Boolean, isElite: Boolean = false) {
        kills++
        if (!summoned) points += pointsFor(type) + if (isElite) Elite.EXTRA_POINTS else 0
    }

    fun levelCleared(level: Int) {
        levelsCleared++
        points += LEVEL_POINTS * level
    }

    fun gameWon() {
        if (isWon) return
        winSeconds = seconds.toInt()
        points += WIN_POINTS + maxOf(0, TIME_BONUS_LIMIT_SECONDS - seconds.toInt())
    }

    fun tick(delta: Double) {
        seconds += delta
    }

    fun restore(points: Int, kills: Int, levelsCleared: Int, seconds: Double, winSeconds: Int?) {
        this.points = points
        this.kills = kills
        this.levelsCleared = levelsCleared
        this.seconds = seconds
        this.winSeconds = winSeconds
    }

    val timeText: String get() = formatTime(seconds.toInt())

    companion object {
        const val LEVEL_POINTS = 100
        const val WIN_POINTS = 1000
        const val TIME_BONUS_LIMIT_SECONDS = 1800

        fun pointsFor(type: EnemyType): Int = when (type) {
            EnemyType.RAT, EnemyType.PIGEON -> 10
            EnemyType.THIEF -> 20
            EnemyType.GHOST -> 30
            EnemyType.CRIMINAL -> 40
            EnemyType.MARSHMALLOW -> 50
            EnemyType.PIGEON_KING -> 200
            EnemyType.KING_ROTTA -> 500
        }

        fun formatTime(seconds: Int): String = "%d:%02d".format(Locale.ROOT, seconds / 60, seconds % 60)
    }
}
