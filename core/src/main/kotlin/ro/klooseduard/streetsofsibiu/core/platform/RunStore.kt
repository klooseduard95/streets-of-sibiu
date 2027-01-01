package ro.klooseduard.streetsofsibiu.core.platform

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Preferences
import ro.klooseduard.streetsofsibiu.logic.world.RunSave

class RunStore(private val prefs: Preferences = Gdx.app.getPreferences("streets-of-sibiu-run")) {
    fun load(): RunSave? = prefs.getString(RUN, "").ifEmpty { null }?.let(RunSave::decode)

    fun save(run: RunSave) {
        prefs.putString(RUN, run.encode())
        prefs.flush()
    }

    fun addPlayedTime(runId: String, seconds: Double) {
        val run = load() ?: return
        if (run.runId == runId && seconds > run.seconds) save(run.copy(seconds = seconds))
    }

    fun clear() {
        prefs.remove(RUN)
        prefs.flush()
    }

    private companion object {
        const val RUN = "run"
    }
}
