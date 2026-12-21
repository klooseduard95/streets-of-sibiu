package ro.klooseduard.streetsofsibiu.core.platform

import java.net.URLEncoder

interface PlatformInfo {
    val version: String
    val device: String
    val os: String
    fun lastCrash(): String? = null
    fun clearCrash() {}
}

class StaticPlatformInfo(override val version: String, override val device: String, override val os: String) : PlatformInfo

object Feedback {
    const val CRASH_MAX = 1500
    const val MAX_FRAMES = 6

    fun link(base: String, info: PlatformInfo, crash: String?): String {
        val params = linkedMapOf("versiune" to info.version, "telefon" to info.device, "android" to info.os)
        if (!crash.isNullOrBlank()) params["eroare"] = crash.take(CRASH_MAX)
        val separator = if ('?' in base) '&' else '?'
        return base + separator + params.entries.joinToString("&") { (k, v) -> "$k=${encode(v)}" }
    }

    fun crashSummary(error: Throwable, version: String, at: String): String {
        val lines = mutableListOf("$version · $at", describe(error))
        error.stackTrace.take(MAX_FRAMES).forEach { lines += "  at $it" }
        val root = generateSequence(error.cause) { it.cause }.lastOrNull()
        if (root != null) {
            lines += "cauza: ${describe(root)}"
            root.stackTrace.firstOrNull()?.let { lines += "  at $it" }
        }
        return lines.joinToString("\n").take(CRASH_MAX)
    }

    private fun describe(t: Throwable) = t.javaClass.name + (t.message?.let { ": $it" } ?: "")

    private fun encode(value: String) = URLEncoder.encode(value, "UTF-8").replace("+", "%20")
}
