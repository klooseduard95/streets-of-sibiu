package ro.klooseduard.streetsofsibiu.core

import com.badlogic.gdx.Game
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.Net
import com.badlogic.gdx.net.HttpRequestBuilder
import com.badlogic.gdx.Screen
import com.badlogic.gdx.audio.Sound
import com.badlogic.gdx.graphics.Texture
import ro.klooseduard.streetsofsibiu.core.audio.AudioBuses
import ro.klooseduard.streetsofsibiu.core.audio.MusicDirector
import ro.klooseduard.streetsofsibiu.core.platform.EffectSettings
import ro.klooseduard.streetsofsibiu.core.platform.Feedback
import ro.klooseduard.streetsofsibiu.core.platform.Leaderboard
import ro.klooseduard.streetsofsibiu.core.platform.PerfMonitor
import ro.klooseduard.streetsofsibiu.core.platform.PlatformInfo
import ro.klooseduard.streetsofsibiu.core.platform.Records
import ro.klooseduard.streetsofsibiu.core.platform.RunStore
import ro.klooseduard.streetsofsibiu.core.platform.StaticPlatformInfo
import ro.klooseduard.streetsofsibiu.core.screens.LoopScreen
import ro.klooseduard.streetsofsibiu.core.screens.GameScreen
import ro.klooseduard.streetsofsibiu.core.screens.MainMenuScreen
import ro.klooseduard.streetsofsibiu.core.screens.OptionsScreen
import ro.klooseduard.streetsofsibiu.core.screens.RoomViewerScreen
import ro.klooseduard.streetsofsibiu.core.ui.Fonts
import ro.klooseduard.streetsofsibiu.core.ui.UiKit
import ro.klooseduard.streetsofsibiu.logic.runtime.GameRandom

class StreetsOfSibiuGame(
    private val startScreen: String = "menu",
    val startRoom: String? = null,
    val devDash: String? = null,
    val devParry: String? = null,
    val devItems: String? = null,
    val devGround: String? = null,
    val devEnemies: String? = null,
    val devLevel: String? = null,
    val devReward: String? = null,
    devPerf: String? = null,
    val platform: PlatformInfo = StaticPlatformInfo("dev", System.getProperty("os.name") ?: "desktop", "Java " + System.getProperty("java.version")),
    private val feedbackUrl: String? = null,
) : Game() {
    private val perf = devPerf?.let { PerfMonitor({ Gdx.app.nativeHeap }, { if (::ui.isInitialized) ui.styleBoxCount else 0 }) { line -> Gdx.app.log(PerfMonitor.TAG, line) } }
    lateinit var fonts: Fonts; private set
    lateinit var ui: UiKit; private set
    val records by lazy { Records() }
    val runs by lazy { RunStore() }
    val effects by lazy { EffectSettings() }
    val leaderboard: Leaderboard? = feedbackUrl?.let(Leaderboard::endpoint)?.let { Leaderboard(it, platform.version) }
    val isDevRun: Boolean get() = listOf(startRoom, devDash, devParry, devItems, devGround, devEnemies, devLevel, devReward).any { it != null }
    val buses by lazy { AudioBuses() }
    lateinit var music: MusicDirector; private set
    private val random = GameRandom()
    private val textures = HashMap<String, Texture>()
    private val sounds = HashMap<String, Sound>()

    fun texture(path: String): Texture = textures.getOrPut(path) {
        Texture(Gdx.files.internal(path)).apply { setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest) }
    }

    fun playSfx(path: String) {
        sounds.getOrPut(path) { Gdx.audio.newSound(Gdx.files.internal(path)) }.play(buses.sfxLinear.toFloat())
    }

    override fun create() {
        Gdx.input.setCatchKey(Input.Keys.BACK, true)
        fonts = Fonts()
        ui = UiKit(fonts)
        music = MusicDirector(buses) { random.randiRange(1, 250) }
        music.start()
        uploadPendingCrash()
        when (startScreen) {
            "rooms" -> switchTo(if (startRoom != null) RoomViewerScreen(startRoom) else RoomViewerScreen())
            "game" -> showGame()
            "options" -> showOptions()
            "tutorial" -> switchTo(MainMenuScreen(this).apply { showTutorial() })
            "paused" -> switchTo(GameScreen(this).apply { pauseWhenReady() })
            else -> showMainMenu()
        }
    }

    private fun switchTo(next: Screen) {
        val old = screen
        setScreen(next)
        old?.dispose()
    }

    val feedbackEnabled: Boolean get() = !feedbackUrl.isNullOrBlank()

    fun openFeedback() {
        val url = feedbackUrl?.takeIf { it.isNotBlank() } ?: return
        if (Gdx.net.openURI(Feedback.link(url, platform, platform.lastCrash()))) platform.clearCrash()
    }

    private fun uploadPendingCrash() {
        val endpoint = feedbackUrl?.let(Feedback::crashEndpoint) ?: return
        val crash = platform.lastCrash() ?: return
        if (platform.crashUploaded()) return
        val request = HttpRequestBuilder().newRequest()
            .method(Net.HttpMethods.POST)
            .url(endpoint)
            .header("Content-Type", "application/x-www-form-urlencoded; charset=utf-8")
            .content(Feedback.crashForm(platform, crash))
            .timeout(CRASH_UPLOAD_TIMEOUT_MS)
            .build()
        Gdx.net.sendHttpRequest(request, object : Net.HttpResponseListener {
            override fun handleHttpResponse(response: Net.HttpResponse) {
                val status = response.status.statusCode
                val body = response.resultAsString.trim()
                if (status == 200 && body == "ok") platform.markCrashUploaded()
                Gdx.app.log(CRASH_LOG_TAG, "crash report sent to $endpoint: HTTP $status $body")
            }

            override fun failed(t: Throwable?) {
                Gdx.app.error(CRASH_LOG_TAG, "crash report not sent to $endpoint: $t")
            }

            override fun cancelled() {
                Gdx.app.error(CRASH_LOG_TAG, "crash report cancelled")
            }
        })
    }

    fun showMainMenu() = switchTo(MainMenuScreen(this))
    fun showOptions() = switchTo(OptionsScreen(this))
    fun showGame() {
        if (!isDevRun) runs.clear()
        switchTo(GameScreen(this))
    }

    fun continueGame() = switchTo(GameScreen(this, runs.load()))

    override fun render() {
        super.render()
        perf?.let { monitor ->
            val loopScreen = screen as? LoopScreen
            monitor.frame(Gdx.graphics.deltaTime, loopScreen?.lastLoopNanos ?: 0L, loopScreen?.lastDrawNanos ?: 0L, (screen as? GameScreen)?.enemyCount ?: 0)
        }
        music.treePaused = (screen as? GameScreen)?.isTreePaused ?: false
        music.update(Gdx.graphics.deltaTime)
    }

    override fun pause() {
        super.pause()
        if (::music.isInitialized) music.pause()
    }

    override fun resume() {
        super.resume()
        if (::music.isInitialized) music.resume()
    }

    override fun dispose() {
        screen?.dispose()
        textures.values.forEach { it.dispose() }
        sounds.values.forEach { it.dispose() }
        if (::ui.isInitialized) ui.dispose()
        if (::fonts.isInitialized) fonts.dispose()
        if (::music.isInitialized) music.dispose()
    }

    companion object {
        const val CRASH_UPLOAD_TIMEOUT_MS = 10_000
        const val CRASH_LOG_TAG = "SosCrash"
    }
}
