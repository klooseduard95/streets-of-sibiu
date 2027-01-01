package ro.klooseduard.streetsofsibiu.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import ro.klooseduard.streetsofsibiu.core.platform.Leaderboard
import ro.klooseduard.streetsofsibiu.core.platform.LeaderboardResult
import ro.klooseduard.streetsofsibiu.core.platform.ScoreEntry
import ro.klooseduard.streetsofsibiu.core.platform.ScoreSubmission

class LeaderboardTest {
    @Test
    fun endpointIsNextToTheFeedbackForm() {
        assertEquals("https://x.ro/beta/scores.php", Leaderboard.endpoint("https://x.ro/beta/feedback.php"))
        assertEquals(null, Leaderboard.endpoint(""))
    }

    @Test
    fun formCarriesTheRunAndEncodesTheNickname() {
        val form = Leaderboard.form("Ana & Ion", ScoreSubmission(120, 2, 3, 61, won = false, runId = "id"), "1.0")
        assertEquals("porecla=Ana%20%26%20Ion&partida=id&puncte=120&nivel=2&ucisi=3&secunde=61&castigat=0&victorie=61&versiune=1.0", form)
    }

    @Test
    fun answerIsParsedAndBrokenAnswersBecomeMessages() {
        val body = """{"ok":true,"rank":2,"top":[{"name":"Ștefan","points":6900,"level":8,"seconds":600,"won":true}]}"""
        assertEquals(LeaderboardResult.Loaded(2, listOf(ScoreEntry("Ștefan", 6900, 8, 600, true))), Leaderboard.parse(body))
        for (bad in listOf(null, "", "<html>500</html>", "{}", "[]", """{"ok":false,"error":"nickname"}""")) {
            assertTrue("$bad", Leaderboard.parse(bad) is LeaderboardResult.Failed)
        }
    }

    @Test
    fun tableLinesHaveEqualWidth() {
        val table = Leaderboard.table(listOf(ScoreEntry("a".repeat(16), 12345, 8, 3600, true), ScoreEntry("Bo", 10, 1, 5, false)))
        assertEquals(1, table.lines().map { it.length }.distinct().size)
    }
}
