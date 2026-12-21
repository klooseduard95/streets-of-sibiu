package ro.klooseduard.streetsofsibiu.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import ro.klooseduard.streetsofsibiu.core.platform.Feedback
import ro.klooseduard.streetsofsibiu.core.platform.StaticPlatformInfo

class FeedbackTest {
    private val info = StaticPlatformInfo("1.0-beta1", "motorola moto g15", "Android 15 (SDK 35)")

    @Test
    fun linkCarriesEncodedDeviceDetails() {
        val url = Feedback.link("https://example.org/beta/feedback.php", info, null)
        assertEquals(
            "https://example.org/beta/feedback.php?versiune=1.0-beta1&telefon=motorola%20moto%20g15&android=Android%2015%20%28SDK%2035%29",
            url,
        )
    }

    @Test
    fun crashIsAddedOnlyWhenPresentAndCapped() {
        assertFalse("eroare=" in Feedback.link("https://x/f.php", info, " "))
        val url = Feedback.link("https://x/f.php?src=app", info, "a&b=c\n".repeat(1000))
        assertTrue(url.startsWith("https://x/f.php?src=app&versiune="))
        val crash = java.net.URLDecoder.decode(url.substringAfter("eroare="), "UTF-8")
        assertEquals(Feedback.CRASH_MAX, crash.length)
    }

    @Test
    fun crashSummaryNamesTheErrorTopFramesAndRootCause() {
        val error = IllegalStateException("outer", IllegalArgumentException("root"))
        val text = Feedback.crashSummary(error, "1.0-beta1", "2026-12-21 12:00")
        val lines = text.lines()
        assertEquals("1.0-beta1 · 2026-12-21 12:00", lines[0])
        assertEquals("java.lang.IllegalStateException: outer", lines[1])
        assertEquals(Feedback.MAX_FRAMES, lines.count { it.startsWith("  at ") } - 1)
        assertTrue(lines.any { it == "cauza: java.lang.IllegalArgumentException: root" })
    }

    @Test
    fun crashEndpointSitsNextToTheFeedbackForm() {
        assertEquals("https://example.org/beta/crash.php", Feedback.crashEndpoint("https://example.org/beta/feedback.php?x=1"))
        assertEquals("https://example.org/crash.php", Feedback.crashEndpoint("https://example.org/feedback.php"))
        assertEquals(null, Feedback.crashEndpoint("https://example.org"))
        assertEquals(null, Feedback.crashEndpoint(""))
    }

    @Test
    fun crashFormIsUrlEncodedAndCapped() {
        val body = Feedback.crashForm(info, "boom & bust\n".repeat(500))
        assertTrue(body.startsWith("versiune=1.0-beta1&telefon=motorola%20moto%20g15&android="))
        val crash = java.net.URLDecoder.decode(body.substringAfter("eroare="), "UTF-8")
        assertEquals(Feedback.CRASH_MAX, crash.length)
        assertFalse(body.substringAfter("eroare=").contains("&"))
    }
}
