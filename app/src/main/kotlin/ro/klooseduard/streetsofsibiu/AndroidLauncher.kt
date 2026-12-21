package ro.klooseduard.streetsofsibiu

import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import com.badlogic.gdx.backends.android.AndroidApplication
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration
import ro.klooseduard.streetsofsibiu.core.StreetsOfSibiuGame
import ro.klooseduard.streetsofsibiu.core.platform.Feedback
import ro.klooseduard.streetsofsibiu.core.platform.PlatformInfo
import ro.klooseduard.streetsofsibiu.core.platform.SafeArea
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AndroidLauncher : AndroidApplication() {
    private val crashes by lazy { getSharedPreferences(CRASH_PREFS, MODE_PRIVATE) }

    private val platform = object : PlatformInfo {
        override val version = BuildConfig.VERSION_NAME
        override val device = "${Build.MANUFACTURER} ${Build.MODEL}"
        override val os = "Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})"
        override fun lastCrash(): String? = crashes.getString(CRASH_KEY, null)
        override fun clearCrash() {
            crashes.edit().remove(CRASH_KEY).apply()
        }
        override fun crashUploaded(): Boolean = crashes.getBoolean(UPLOADED_KEY, false)
        override fun markCrashUploaded() {
            crashes.edit().putBoolean(UPLOADED_KEY, true).apply()
        }
    }

    private fun recordCrashes() {
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            runCatching {
                val at = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.ROOT).format(Date())
                crashes.edit().putString(CRASH_KEY, Feedback.crashSummary(error, BuildConfig.VERSION_NAME, at)).putBoolean(UPLOADED_KEY, false).commit()
            }
            previous?.uncaughtException(thread, error)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        recordCrashes()
        val config = AndroidApplicationConfiguration().apply {
            useImmersiveMode = true
            renderUnderCutout = true
            useAccelerometer = false
            useCompass = false
        }
        initialize(StreetsOfSibiuGame(intent.getStringExtra("screen") ?: "menu", intent.getStringExtra("room"), intent.getStringExtra("dash"), intent.getStringExtra("parry"), intent.getStringExtra("items"), intent.getStringExtra("ground"), intent.getStringExtra("enemies"), intent.getStringExtra("level"), intent.getStringExtra("reward"), intent.getStringExtra("perf"), platform, BuildConfig.FEEDBACK_URL), config)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                } else {
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                }
            }
        }
        window.decorView.setOnApplyWindowInsetsListener { view, insets ->
            recordInsets(insets)
            view.onApplyWindowInsets(insets)
        }
        hideSystemBars()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    private fun hideSystemBars() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false)
            window.insetsController?.let {
                it.hide(WindowInsets.Type.systemBars())
                it.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        }
        window.decorView.requestApplyInsets()
    }

    private fun recordInsets(insets: WindowInsets) {
        var l = 0
        var t = 0
        var r = 0
        var b = 0
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val i = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
            l = i.left; t = i.top; r = i.right; b = i.bottom
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            insets.displayCutout?.let { l = it.safeInsetLeft; t = it.safeInsetTop; r = it.safeInsetRight; b = it.safeInsetBottom }
        }
        val content: View? = findViewById(android.R.id.content)
        val loc = IntArray(2)
        content?.getLocationOnScreen(loc)
        val screenW = window.decorView.width
        val contentW = content?.width ?: screenW
        val contentH = content?.height ?: window.decorView.height
        val screenH = window.decorView.height
        SafeArea.left = (l - loc[0]).coerceAtLeast(0)
        SafeArea.top = (t - loc[1]).coerceAtLeast(0)
        SafeArea.right = (r - (screenW - loc[0] - contentW)).coerceAtLeast(0)
        SafeArea.bottom = (b - (screenH - loc[1] - contentH)).coerceAtLeast(0)
    }

    companion object {
        const val CRASH_PREFS = "sos_beta"
        const val CRASH_KEY = "last_crash"
        const val UPLOADED_KEY = "last_crash_uploaded"
    }
}
