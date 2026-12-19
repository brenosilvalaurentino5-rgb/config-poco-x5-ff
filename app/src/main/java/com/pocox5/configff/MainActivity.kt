package com.pocox5.configff

import android.annotation.SuppressLint
import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.widget.Toast

class MainActivity : Activity() {

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.parseColor("#0B0B0E")
        window.navigationBarColor = Color.parseColor("#0B0B0E")

        val webView = WebView(this)
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.addJavascriptInterface(AndroidBridge(), "AndroidBridge")
        webView.loadUrl("file:///android_asset/index.html")
        setContentView(webView)
    }

    inner class AndroidBridge {
        @JavascriptInterface
        fun openSetting(action: String, argKey: String) {
            runOnUiThread {
                try {
                    when (action) {
                        "app:freefire" -> {
                            val ff = packageManager.getLaunchIntentForPackage("com.dts.freefireth")
                                ?: packageManager.getLaunchIntentForPackage("com.dts.freefiremax")
                            if (ff != null) {
                                startActivity(ff)
                            } else {
                                Toast.makeText(this@MainActivity, "Free Fire não encontrado.", Toast.LENGTH_SHORT).show()
                            }
                        }

                        "app:gameturbo" -> {
                            try {
                                val gtIntent = Intent().apply {
                                    component = ComponentName(
                                        "com.miui.securitycenter",
                                        "com.miui.gamebooster.ui.GameBoosterRealMainActivity"
                                    )
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                startActivity(gtIntent)
                            } catch (e: Exception) {
                                val sec = packageManager.getLaunchIntentForPackage("com.miui.securitycenter")
                                if (sec != null) {
                                    startActivity(sec)
                                } else {
                                    startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                }
                            }
                        }

                        "app:freefire_battery" -> {
                            val pkg = when {
                                packageManager.getLaunchIntentForPackage("com.dts.freefireth") != null -> "com.dts.freefireth"
                                packageManager.getLaunchIntentForPackage("com.dts.freefiremax") != null -> "com.dts.freefiremax"
                                else -> null
                            }
                            if (pkg != null) {
                                val detailsIntent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                    data = Uri.parse("package:$pkg")
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                startActivity(detailsIntent)
                            } else {
                                startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                            }
                        }

                        else -> {
                            val intent = Intent(action).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                if (argKey.isNotEmpty()) {
                                    putExtra(":settings:fragment_args_key", argKey)
                                }
                            }
                            startActivity(intent)
                        }
                    }
                } catch (e: Exception) {
                    try {
                        startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    } catch (_: Exception) {
                        Toast.makeText(this@MainActivity, "Não foi possível abrir esta tela.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }
}
