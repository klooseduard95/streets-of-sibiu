package ro.klooseduard.streetsofsibiu.core.platform

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Preferences

class EffectSettings(private val prefs: Preferences = Gdx.app.getPreferences("streets-of-sibiu-settings")) {
    var vibration: Boolean
        get() = prefs.getBoolean(VIBRATION, true)
        set(value) = save(VIBRATION, value)

    var screenShake: Boolean
        get() = prefs.getBoolean(SHAKE, true)
        set(value) = save(SHAKE, value)

    fun vibrate(millis: Int) {
        if (vibration) Gdx.input.vibrate(millis)
    }

    private fun save(key: String, value: Boolean) {
        prefs.putBoolean(key, value)
        prefs.flush()
    }

    private companion object {
        const val VIBRATION = "vibration"
        const val SHAKE = "screen_shake"
    }
}
