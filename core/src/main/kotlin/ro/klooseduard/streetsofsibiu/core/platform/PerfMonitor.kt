package ro.klooseduard.streetsofsibiu.core.platform

import java.util.Locale

class PerfMonitor(private val nativeHeapBytes: () -> Long, private val uiStyles: () -> Int, private val sink: (String) -> Unit) {
    private val frameMs = FloatArray(MAX_SAMPLES)
    private var count = 0
    private var elapsed = 0f
    private var loopSum = 0.0
    private var loopMax = 0.0
    private var drawSum = 0.0
    private var drawMax = 0.0
    private var enemiesMax = 0
    private var reports = 0

    fun frame(delta: Float, loopNanos: Long, drawNanos: Long, enemies: Int) {
        if (count < MAX_SAMPLES) frameMs[count] = delta * 1000f
        count++
        elapsed += delta
        val loop = loopNanos / 1e6
        val draw = drawNanos / 1e6
        loopSum += loop
        drawSum += draw
        if (loop > loopMax) loopMax = loop
        if (draw > drawMax) drawMax = draw
        if (enemies > enemiesMax) enemiesMax = enemies
        if (elapsed >= REPORT_SECONDS) report()
    }

    private fun report() {
        val n = minOf(count, MAX_SAMPLES)
        val sorted = frameMs.copyOf(n).apply { sort() }
        val runtime = Runtime.getRuntime()
        val javaHeap = (runtime.totalMemory() - runtime.freeMemory()) / MB
        val slow = sorted.count { it > SLOW_FRAME_MS }
        reports++
        sink(
            String.format(
                Locale.ROOT,
                "t=%ds fps=%.1f frame avg=%.1f p95=%.1f max=%.1f slow=%d | loop avg=%.2f max=%.2f | draw avg=%.2f max=%.2f | enemies=%d | heap java=%dMB native=%dMB | ui styles=%d",
                (reports * REPORT_SECONDS).toInt(), count / elapsed, sorted.average(), sorted[(n * 0.95).toInt().coerceAtMost(n - 1)], sorted[n - 1], slow,
                loopSum / count, loopMax, drawSum / count, drawMax, enemiesMax, javaHeap, nativeHeapBytes() / MB, uiStyles(),
            ),
        )
        count = 0
        elapsed = 0f
        loopSum = 0.0
        loopMax = 0.0
        drawSum = 0.0
        drawMax = 0.0
        enemiesMax = 0
    }

    companion object {
        const val TAG = "SosPerf"
        const val REPORT_SECONDS = 5f
        const val MAX_SAMPLES = 2048
        const val SLOW_FRAME_MS = 25f
        const val MB = 1024 * 1024
    }
}
