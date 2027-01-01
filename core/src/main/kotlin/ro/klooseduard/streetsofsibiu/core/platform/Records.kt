package ro.klooseduard.streetsofsibiu.core.platform

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Preferences

class Records(private val prefs: Preferences = Gdx.app.getPreferences("streets-of-sibiu-records")) {
    val bestScore: Int get() = prefs.getInteger(SCORE, 0)
    val bestLevel: Int get() = prefs.getInteger(LEVEL, 0)

    var nickname: String
        get() = prefs.getString(NICKNAME, "")
        set(value) {
            prefs.putString(NICKNAME, value)
            prefs.flush()
        }

    fun submit(score: Int, level: Int): Boolean {
        if (score <= bestScore) return false
        prefs.putInteger(SCORE, score)
        prefs.putInteger(LEVEL, level)
        prefs.flush()
        return true
    }

    private companion object {
        const val SCORE = "best_score"
        const val LEVEL = "best_level"
        const val NICKNAME = "nickname"
    }
}
