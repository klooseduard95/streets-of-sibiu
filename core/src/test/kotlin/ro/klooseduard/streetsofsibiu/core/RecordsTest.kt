package ro.klooseduard.streetsofsibiu.core

import com.badlogic.gdx.Preferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import ro.klooseduard.streetsofsibiu.core.platform.Records
import java.lang.reflect.Proxy

class RecordsTest {
    private val stored = HashMap<String, Any?>()
    private var flushes = 0
    private val prefs = Proxy.newProxyInstance(javaClass.classLoader, arrayOf(Preferences::class.java)) { proxy, method, args ->
        when (method.name) {
            "getInteger" -> stored[args[0]] ?: args.getOrNull(1) ?: 0
            "putInteger" -> proxy.also { stored[args[0] as String] = args[1] }
            "flush" -> flushes++.let { null }
            else -> error(method.name)
        }
    } as Preferences

    @Test
    fun onlyAHigherScoreReplacesTheRecordAndItIsSaved() {
        assertFalse(Records(prefs).submit(0, 1))
        assertTrue(Records(prefs).submit(350, 3))
        assertFalse(Records(prefs).submit(350, 8))
        assertFalse(Records(prefs).submit(100, 8))
        assertEquals(1, flushes)
        assertEquals(350, Records(prefs).bestScore)
        assertEquals(3, Records(prefs).bestLevel)
    }
}
