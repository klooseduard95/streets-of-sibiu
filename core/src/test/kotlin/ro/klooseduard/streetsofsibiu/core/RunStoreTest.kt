package ro.klooseduard.streetsofsibiu.core

import com.badlogic.gdx.Preferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import ro.klooseduard.streetsofsibiu.core.platform.RunStore
import ro.klooseduard.streetsofsibiu.logic.math.Vec2
import ro.klooseduard.streetsofsibiu.logic.runtime.GameRuntime
import ro.klooseduard.streetsofsibiu.logic.world.Player
import ro.klooseduard.streetsofsibiu.logic.world.RunSave
import ro.klooseduard.streetsofsibiu.logic.world.RunScore
import java.lang.reflect.Proxy

class RunStoreTest {
    private val stored = HashMap<String, Any?>()
    private val prefs = Proxy.newProxyInstance(javaClass.classLoader, arrayOf(Preferences::class.java)) { proxy, method, args ->
        when (method.name) {
            "getString" -> stored[args[0]] ?: args[1]
            "putString" -> proxy.also { stored[args[0] as String] = args[1] }
            "remove" -> stored.remove(args[0]).let { null }
            "flush" -> null
            else -> error(method.name)
        }
    } as Preferences
    private val run = RunSave.capture("run-a", 3, Player(Vec2(0f, 0f), GameRuntime()), RunScore().apply { tick(100.0) })

    @Test
    fun onlyThePlayedTimeChangesInsideALevel() {
        RunStore(prefs).save(run)
        RunStore(prefs).addPlayedTime("run-a", 140.0)
        assertEquals(run.copy(seconds = 140.0), RunStore(prefs).load())
        RunStore(prefs).addPlayedTime("run-a", 120.0)
        RunStore(prefs).addPlayedTime("run-b", 500.0)
        assertEquals(140.0, RunStore(prefs).load()!!.seconds, 0.0)
    }

    @Test
    fun aFinishedRunDoesNotComeBack() {
        RunStore(prefs).save(run)
        RunStore(prefs).clear()
        RunStore(prefs).addPlayedTime("run-a", 200.0)
        assertNull(RunStore(prefs).load())
    }
}
