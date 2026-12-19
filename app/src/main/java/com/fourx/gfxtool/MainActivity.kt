package com.fourx.gfxtool

import android.app.Activity
import android.os.Bundle
import android.os.Build
import android.webkit.*
import android.content.Intent
import android.content.Context
import android.app.ActivityManager
import android.os.StatFs
import android.os.Environment
import org.json.JSONObject

class MainActivity : Activity() {
    private lateinit var web: WebView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        web = WebView(this)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.allowFileAccess = true
        web.webChromeClient = WebChromeClient()
        web.webViewClient = WebViewClient()
        web.addJavascriptInterface(AndroidBridge(this), "AndroidBridge")
        setContentView(web)
        web.loadUrl("file:///android_asset/index.html")
    }
    @Deprecated("Deprecated in Android API")
    override fun onBackPressed() {
        if (::web.isInitialized && web.canGoBack()) web.goBack() else super.onBackPressed()
    }
    class AndroidBridge(private val context: Context) {
        @JavascriptInterface fun deviceInfo(): String {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val mem = ActivityManager.MemoryInfo()
            am.getMemoryInfo(mem)
            val stat = StatFs(Environment.getDataDirectory().path)
            return JSONObject().apply {
                put("manufacturer", Build.MANUFACTURER)
                put("model", Build.MODEL)
                put("android", Build.VERSION.RELEASE)
                put("sdk", Build.VERSION.SDK_INT)
                put("ramTotalGB", mem.totalMem / (1024L*1024L*1024L))
                put("ramAvailableGB", mem.availMem / (1024L*1024L*1024L))
                put("storageFreeGB", stat.availableBytes / (1024L*1024L*1024L))
                put("storageTotalGB", stat.totalBytes / (1024L*1024L*1024L))
            }.toString()
        }
        @JavascriptInterface fun launchGame(game: String): Boolean {
            val pkg = if (game.contains("MAX", true)) "com.dts.freefiremax" else "com.dts.freefireth"
            val intent = context.packageManager.getLaunchIntentForPackage(pkg) ?: return false
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            return true
        }
    }
}
