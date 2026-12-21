package com.zeninkill.overlay

import android.app.Activity
import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.graphics.Color

class MainActivity : Activity() {
    private val requestOverlay = 101

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 36, 28, 28)
            setBackgroundColor(Color.rgb(13, 13, 13))
        }
        val title = TextView(this).apply {
            text = "ZENIN KILL"
            textSize = 25f
            setTextColor(Color.WHITE)
            setPadding(0, 0, 0, 18)
        }
        val info = TextView(this).apply {
            text = "Плавающая кнопка будет видна только при открытой Standoff 2. Это меню-инструмент; оно не показывает противников и не меняет игру."
            textSize = 15f
            setTextColor(Color.LTGRAY)
            setPadding(0, 0, 0, 22)
        }
        val overlayBtn = Button(this).apply { text = "1. Разрешить показ поверх окон" }
        val usageBtn = Button(this).apply { text = "2. Разрешить доступ к статистике использования" }
        val startBtn = Button(this).apply { text = "3. Запустить ZENIN KILL" }
        val stopBtn = Button(this).apply { text = "Остановить" }

        overlayBtn.setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                startActivityForResult(
                    Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")),
                    requestOverlay
                )
            }
        }
        usageBtn.setOnClickListener {
            startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
        }
        startBtn.setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                overlayBtn.performClick()
                return@setOnClickListener
            }
            if (!hasUsageAccess()) {
                usageBtn.performClick()
                return@setOnClickListener
            }
            startForegroundService(Intent(this, OverlayService::class.java))
            info.text = "ZENIN KILL запущен. Открой Standoff 2 — кнопка появится там. Чтобы остановить, вернись сюда."
        }
        stopBtn.setOnClickListener { stopService(Intent(this, OverlayService::class.java)) }

        box.addView(title); box.addView(info)
        box.addView(overlayBtn); box.addView(usageBtn)
        box.addView(startBtn); box.addView(stopBtn)
        setContentView(box)
    }

    private fun hasUsageAccess(): Boolean {
        val appOps = getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        @Suppress("DEPRECATION")
        val mode = appOps.checkOpNoThrow("android:get_usage_stats", android.os.Process.myUid(), packageName)
        return mode == AppOpsManager.MODE_ALLOWED
    }
}
