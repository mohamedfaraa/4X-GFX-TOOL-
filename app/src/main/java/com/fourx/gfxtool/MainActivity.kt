package com.fourx.gfxtool
import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import android.view.Display
import android.view.WindowManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : Activity() {
    private lateinit var web: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(3, 8, 19)
        window.navigationBarColor = android.graphics.Color.rgb(3, 8, 19)
        web = WebView(this)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.allowFileAccess = true
        web.settings.allowContentAccess = false
        web.settings.javaScriptCanOpenWindowsAutomatically = false
        web.settings.setSupportMultipleWindows(false)
        web.webChromeClient = WebChromeClient()
        web.webViewClient = WebViewClient()
        web.addJavascriptInterface(AndroidBridge(this), "AndroidBridge")
        setContentView(web)
        if (savedInstanceState != null) web.restoreState(savedInstanceState)
        else web.loadUrl("file:///android_asset/index.html")
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        if (::web.isInitialized) web.saveState(outState)
    }

    @Deprecated("Deprecated in Android API")
    override fun onBackPressed() {
        if (::web.isInitialized && web.canGoBack()) web.goBack() else super.onBackPressed()
    }

    class AndroidBridge(private val context: Context) {
        private val prefs = context.getSharedPreferences("4x_tool_settings", Context.MODE_PRIVATE)

        @JavascriptInterface
        fun deviceInfo(): String {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val mem = ActivityManager.MemoryInfo().also { am.getMemoryInfo(it) }
            val stat = StatFs(Environment.getDataDirectory().path)
            val display = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                context.display
            } else {
                @Suppress("DEPRECATION")
                (context.getSystemService(Context.WINDOW_SERVICE) as WindowManager).defaultDisplay
            }
            val refresh = display?.refreshRate ?: 0f
            val density = context.resources.displayMetrics.densityDpi
            val battery = try {
                val intent = context.registerReceiver(null, android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED))
                val level = intent?.getIntExtra("level", -1) ?: -1
                val scale = intent?.getIntExtra("scale", -1) ?: -1
                if (level >= 0 && scale > 0) (level * 100 / scale) else -1
            } catch (_: Exception) { -1 }
            return JSONObject().apply {
                put("manufacturer", Build.MANUFACTURER)
                put("brand", Build.BRAND)
                put("model", Build.MODEL)
                put("device", Build.DEVICE)
                put("android", Build.VERSION.RELEASE)
                put("sdk", Build.VERSION.SDK_INT)
                put("ramTotalGB", bytesToGb(mem.totalMem))
                put("ramAvailableGB", bytesToGb(mem.availMem))
                put("storageFreeGB", bytesToGb(stat.availableBytes))
                put("storageTotalGB", bytesToGb(stat.totalBytes))
                put("refreshRateHz", String.format(java.util.Locale.US, "%.1f", refresh).toDouble())
                put("densityDpi", density)
                put("batteryPercent", battery)
                put("supported", Build.VERSION.SDK_INT >= 24)
            }.toString()
        }

        @JavascriptInterface
        fun launchGame(game: String): Boolean {
            val pkg = if (game.contains("MAX", true)) "com.dts.freefiremax" else "com.dts.freefireth"
            return try {
                val intent = context.packageManager.getLaunchIntentForPackage(pkg) ?: return false
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                true
            } catch (_: Exception) { false }
        }

        @JavascriptInterface
        fun isGameInstalled(game: String): Boolean {
            val pkg = if (game.contains("MAX", true)) "com.dts.freefiremax" else "com.dts.freefireth"
            return try { context.packageManager.getApplicationInfo(pkg, 0); true }
            catch (_: PackageManager.NameNotFoundException) { false }
        }

        @JavascriptInterface
        fun saveSetting(key: String, value: String): Boolean {
            if (key !in setOf("sensitivity", "dpi_target", "boost_checklist")) return false
            return try { prefs.edit().putString(key, value.take(2000)).apply(); true }
            catch (_: Exception) { false }
        }

        @JavascriptInterface
        fun readSetting(key: String): String =
            if (key in setOf("sensitivity", "dpi_target", "boost_checklist"))
                prefs.getString(key, "") ?: ""
            else ""

        @JavascriptInterface
        fun openDisplaySettings(): Boolean =
            openSettings(Intent(Settings.ACTION_DISPLAY_SETTINGS))

        @JavascriptInterface
        fun openAppSettings(): Boolean =
            openSettings(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = android.net.Uri.parse("package:${context.packageName}")
            })

        private fun openSettings(intent: Intent): Boolean = try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        } catch (_: Exception) { false }

        private fun bytesToGb(bytes: Long): Double =
            String.format(java.util.Locale.US, "%.2f",
                bytes.toDouble() / (1024.0 * 1024.0 * 1024.0)).toDouble()
    }
}
