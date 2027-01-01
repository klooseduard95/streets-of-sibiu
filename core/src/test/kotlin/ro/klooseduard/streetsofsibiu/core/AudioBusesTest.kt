package ro.klooseduard.streetsofsibiu.core

import com.badlogic.gdx.Preferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import ro.klooseduard.streetsofsibiu.core.audio.AudioBuses
import java.lang.reflect.Proxy

class AudioBusesTest {
    private val stored = HashMap<String, Any?>()
    private var flushes = 0
    private val prefs = Proxy.newProxyInstance(javaClass.classLoader, arrayOf(Preferences::class.java)) { proxy, method, args ->
        when (method.name) {
            "getFloat" -> stored[args[0]] ?: args[1]
            "putFloat" -> proxy.also { stored[args[0] as String] = args[1] }
            "flush" -> null.also { flushes++ }
            else -> error(method.name)
        }
    } as Preferences

    @Test
    fun withoutSavedValuesTheOriginalVolumesAreUsed() {
        val buses = AudioBuses(prefs)
        assertEquals(-5.9307528, buses.masterDb, 0.0)
        assertEquals(-5.9307528, buses.musicDb, 0.0)
        assertEquals(-10.24935, buses.sfxDb, 0.0)
        assertTrue(stored.isEmpty())
    }

    @Test
    fun volumesComeBackAfterARestartIncludingSilence() {
        AudioBuses(prefs).apply {
            masterDb = AudioBuses.linearToDb(0.8)
            musicDb = AudioBuses.linearToDb(0.0)
            sfxDb = AudioBuses.linearToDb(1.0)
        }
        assertEquals(3, flushes)
        val again = AudioBuses(prefs)
        assertEquals(0.8, again.masterLinear, 1e-6)
        assertEquals(0.0, again.musicLinear, 0.0)
        assertEquals(0.8, again.sfxLinear, 1e-6)
    }
}
