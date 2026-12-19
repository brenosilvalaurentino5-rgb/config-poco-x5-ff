package com.example.configpocox5ff

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        webView = WebView(this)
        setContentView(webView)

        val s = webView.settings
        s.javaScriptEnabled = true
        s.domStorageEnabled = true
        s.allowFileAccess = true
        s.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW

        webView.webViewClient = WebViewClient()
        webView.webChromeClient = WebChromeClient()
        webView.addJavascriptInterface(AndroidBridge(), "AndroidBridge")
        webView.loadUrl("file:///android_asset/index.html")
    }

    inner class AndroidBridge {
        @JavascriptInterface
        fun openSetting(action: String, key: String) {
            runOnUiThread {
                val intent = when (action) {
                    "settings:display" -> Intent(Settings.ACTION_DISPLAY_SETTINGS)
                    "settings:input" -> Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)
                    "settings:accessibility" -> Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                    "settings:dev" -> Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)
                    "settings:battery" -> Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS)
                    "app:freefire_battery" -> Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                        data = Uri.parse("package:com.dts.freefireth")
                    }
                    "app:freefire" -> packageManager.getLaunchIntentForPackage("com.dts.freefireth")
                        ?: packageManager.getLaunchIntentForPackage("com.dts.freefiremax")
                    "app:gameturbo" -> packageManager.getLaunchIntentForPackage("com.miui.securitycenter")
                        ?: Intent(Settings.ACTION_SETTINGS)
                    else -> Intent(Settings.ACTION_SETTINGS)
                }

                try {
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(intent)
                } catch (_: Exception) {
                    try {
                        val fallback = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.parse("package:com.dts.freefireth")
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        startActivity(fallback)
                    } catch (_: Exception) {
                        Toast.makeText(this@MainActivity, "Sem rota para: $key", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }
}
