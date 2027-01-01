package ro.klooseduard.streetsofsibiu.core.platform

import java.net.URLEncoder

interface PlatformInfo {
    val version: String
    val device: String
    val os: String
    fun lastCrash(): String? = null
    fun clearCrash() {}
    fun crashUploaded(): Boolean = true
    fun markCrashUploaded() {}
}

class StaticPlatformInfo(override val version: String, override val device: String, override val os: String) : PlatformInfo

object Feedback {
    const val CRASH_MAX = 1500
    const val MAX_FRAMES = 6

    fun link(base: String, info: PlatformInfo, crash: String?): String {
        val params = linkedMapOf("versiune" to info.version, "telefon" to info.device, "android" to info.os)
        if (!crash.isNullOrBlank()) params["eroare"] = crash.take(CRASH_MAX)
        val separator = if ('?' in base) '&' else '?'
        return base + separator + encodeForm(params)
    }

    fun crashEndpoint(feedbackUrl: String): String? = siblingUrl(feedbackUrl, "crash.php")

    fun siblingUrl(feedbackUrl: String, file: String): String? {
        val path = feedbackUrl.substringBefore('?')
        if (!path.startsWith("https://") && !path.startsWith("http://")) return null
        val slash = path.lastIndexOf('/')
        return if (slash < path.indexOf("//") + 2) null else path.substring(0, slash + 1) + file
    }

    fun crashForm(info: PlatformInfo, crash: String): String =
        encodeForm(linkedMapOf("versiune" to info.version, "telefon" to info.device, "android" to info.os, "eroare" to crash.take(CRASH_MAX)))

    fun encodeForm(fields: Map<String, String>): String = fields.entries.joinToString("&") { (k, v) -> "$k=${encode(v)}" }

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
