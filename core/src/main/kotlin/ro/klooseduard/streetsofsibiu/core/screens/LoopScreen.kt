package ro.klooseduard.streetsofsibiu.core.screens

import com.badlogic.gdx.ScreenAdapter
import ro.klooseduard.streetsofsibiu.logic.runtime.FrameHooks
import ro.klooseduard.streetsofsibiu.logic.runtime.GameLoop
import ro.klooseduard.streetsofsibiu.logic.runtime.GameRuntime

abstract class LoopScreen : ScreenAdapter(), FrameHooks {
    protected val runtime = GameRuntime()
    private val loop = GameLoop(runtime, this)

    var lastLoopNanos = 0L; private set
    var lastDrawNanos = 0L; private set

    final override fun render(delta: Float) {
        val start = System.nanoTime()
        loop.advance(delta.toDouble())
        val mid = System.nanoTime()
        draw()
        lastLoopNanos = mid - start
        lastDrawNanos = System.nanoTime() - mid
    }

    protected abstract fun draw()
}
