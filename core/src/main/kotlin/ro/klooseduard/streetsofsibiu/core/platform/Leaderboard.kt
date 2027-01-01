package ro.klooseduard.streetsofsibiu.core.platform

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Net
import com.badlogic.gdx.net.HttpRequestBuilder
import com.badlogic.gdx.utils.JsonReader
import ro.klooseduard.streetsofsibiu.logic.data.LevelRules
import ro.klooseduard.streetsofsibiu.logic.world.RunScore
import java.util.UUID

data class ScoreEntry(val name: String, val points: Int, val level: Int, val seconds: Int, val won: Boolean)

data class ScoreSubmission(val points: Int, val level: Int, val kills: Int, val seconds: Int, val won: Boolean, val winSeconds: Int = seconds, val runId: String = UUID.randomUUID().toString())

sealed class LeaderboardResult {
    data class Loaded(val rank: Int, val top: List<ScoreEntry>) : LeaderboardResult()
    data class Failed(val message: String) : LeaderboardResult()
}

class Leaderboard(private val endpoint: String, private val version: String) {
    fun load(onResult: (LeaderboardResult) -> Unit) = send(Net.HttpMethods.GET, null, onResult)

    fun submit(nickname: String, run: ScoreSubmission, onResult: (LeaderboardResult) -> Unit) =
        send(Net.HttpMethods.POST, form(nickname, run, version), onResult)

    private fun send(method: String, content: String?, onResult: (LeaderboardResult) -> Unit) {
        val builder = HttpRequestBuilder().newRequest().method(method).url(endpoint).timeout(TIMEOUT_MS)
        if (content != null) builder.header("Content-Type", "application/x-www-form-urlencoded; charset=utf-8").content(content)
        fun deliver(result: LeaderboardResult) = Gdx.app.postRunnable { onResult(result) }
        Gdx.net.sendHttpRequest(builder.build(), object : Net.HttpResponseListener {
            override fun handleHttpResponse(response: Net.HttpResponse) = deliver(parse(response.getResultAsString()))
            override fun failed(t: Throwable?) = deliver(LeaderboardResult.Failed(NO_CONNECTION))
            override fun cancelled() = deliver(LeaderboardResult.Failed(NO_CONNECTION))
        })
    }

    companion object {
        const val TIMEOUT_MS = 10_000
        const val NO_CONNECTION = "No connection. Try again later."
        private const val UNAVAILABLE = "The leaderboard is not available now. Try again later."

        fun endpoint(feedbackUrl: String): String? = Feedback.siblingUrl(feedbackUrl, "scores.php")

        fun form(nickname: String, run: ScoreSubmission, version: String): String = Feedback.encodeForm(
            linkedMapOf(
                "porecla" to nickname, "partida" to run.runId, "puncte" to "${run.points}", "nivel" to "${run.level}",
                "ucisi" to "${run.kills}", "secunde" to "${run.seconds}", "castigat" to if (run.won) "1" else "0", "victorie" to "${run.winSeconds}", "versiune" to version,
            ),
        )

        fun parse(body: String?): LeaderboardResult = try {
            val json = JsonReader().parse(body)
            if (json.getBoolean("ok")) {
                LeaderboardResult.Loaded(
                    json.getInt("rank"),
                    json.get("top").map { ScoreEntry(it.getString("name"), it.getInt("points"), it.getInt("level"), it.getInt("seconds"), it.getBoolean("won")) },
                )
            } else {
                LeaderboardResult.Failed(
                    when (json.getString("error")) {
                        "nickname" -> "Choose another nickname: 2-16 letters, digits, spaces, _ . -"
                        "limit" -> "Too many tries. Wait a few minutes."
                        "score" -> "The server did not accept this score."
                        else -> UNAVAILABLE
                    },
                )
            }
        } catch (e: RuntimeException) {
            LeaderboardResult.Failed(UNAVAILABLE)
        }

        fun table(top: List<ScoreEntry>): String = if (top.isEmpty()) "No scores yet. Be the first!" else
            top.mapIndexed { i, e ->
                "${"${i + 1}.".padEnd(4)}${e.name.padEnd(17)}${"${e.points}".padStart(6)}  ${(if (e.won && e.level <= LevelRules.LEVEL_COUNT) "WIN" else "Lv ${e.level}").padEnd(5)}  ${RunScore.formatTime(e.seconds).padStart(6)}"
            }.joinToString("\n")
    }
}
