package com.zeninkill.overlay

import android.app.*
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView

class OverlayService : Service() {
    private lateinit var wm: WindowManager
    private val handler = Handler(Looper.getMainLooper())
    private var pill: TextView? = null
    private var panel: LinearLayout? = null
    private var panelParams: WindowManager.LayoutParams? = null
    private var opacity = 220
    private var showing = false
    private val gamePackage = "com.axlebolt.standoff2"

    private val watcher = object : Runnable {
        override fun run() {
            val inGame = isGameForeground()
            if (inGame && !showing) showPill()
            if (!inGame && showing) hideOverlay()
            handler.postDelayed(this, 900)
        }
    }

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        startAsForeground()
        handler.post(watcher)
    }

    private fun startAsForeground() {
        val channelId = "zenin_overlay"
        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(NotificationChannel(channelId, "ZENIN KILL", NotificationManager.IMPORTANCE_LOW))
        }
        val notification = Notification.Builder(this, channelId)
            .setContentTitle("ZENIN KILL включён")
            .setContentText("Кнопка показывается только в Standoff 2")
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .build()
        startForeground(7, notification)
    }

    private fun isGameForeground(): Boolean {
        val usm = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val end = System.currentTimeMillis()
        val events = usm.queryEvents(end - 5000, end)
        val event = UsageEvents.Event()
        var foreground: String? = null
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            if (event.eventType == UsageEvents.Event.ACTIVITY_RESUMED ||
                event.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND) {
                foreground = event.packageName
            }
        }
        return foreground == gamePackage
    }

    private fun baseParams(x: Int, y: Int): WindowManager.LayoutParams =
        WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.START; this.x = x; this.y = y }

    private fun showPill() {
        if (pill != null) return
        showing = true
        val button = TextView(this).apply {
            text = "ZENIN  ▰"
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            setPadding(22, 12, 22, 12)
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(Color.argb(opacity, 18, 18, 18))
                setStroke(1, Color.GRAY)
                cornerRadius = 24f
            }
            setOnClickListener { togglePanel() }
        }
        val params = baseParams(14, 35)
        var sx = 0f; var sy = 0f; var ox = 0; var oy = 0
        button.setOnTouchListener { v, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> { sx = e.rawX; sy = e.rawY; ox = params.x; oy = params.y; false }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (e.rawX - sx).toInt(); val dy = (e.rawY - sy).toInt()
                    if (kotlin.math.abs(dx) + kotlin.math.abs(dy) > 12) {
                        params.x = ox + dx; params.y = oy + dy
                        wm.updateViewLayout(v, params); true
                    } else false
                }
                else -> false
            }
        }
        pill = button
        wm.addView(button, params)
    }

    private fun togglePanel() {
        if (panel != null) { removePanel(); return }
        val p = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 14, 18, 14)
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(Color.argb(opacity, 10, 10, 10))
                setStroke(1, Color.GRAY); cornerRadius = 18f
            }
        }
        val heading = label("ZENIN KILL", 20f, true)
        p.addView(heading)
        p.addView(label("UTILITY OVERLAY · TEST MODE", 9f, false))
        listOf("BOX (DEMO)", "HEALTH (DEMO)", "DISTANCE (DEMO)", "SKELETON (DEMO)").forEach {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(12, 10, 12, 10)
                background = android.graphics.drawable.GradientDrawable().apply {
                    setColor(Color.argb(35, 255, 255, 255)); setStroke(1, Color.DKGRAY); cornerRadius = 10f
                }
            }
            row.addView(label(it, 13f, false))
            val check = android.widget.Switch(this).apply { text = ""; isChecked = false }
            row.addView(check)
            p.addView(row, LinearLayout.LayoutParams(250, LinearLayout.LayoutParams.WRAP_CONTENT).apply { topMargin = 7 })
        }
        p.addView(label("ПРОЗРАЧНОСТЬ", 11f, true))
        val seek = SeekBar(this).apply {
            max = 255; progress = opacity
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, value: Int, user: Boolean) {
                    opacity = value.coerceIn(80, 255)
                    (p.background as? android.graphics.drawable.GradientDrawable)?.setColor(Color.argb(opacity, 10, 10, 10))
                    (pill?.background as? android.graphics.drawable.GradientDrawable)?.setColor(Color.argb(opacity, 18, 18, 18))
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }
        p.addView(seek)
        val close = label("ЗАКРЫТЬ", 13f, true).apply {
            gravity = Gravity.CENTER; setPadding(8, 12, 8, 4)
            setOnClickListener { removePanel() }
        }
        p.addView(close)
        val params = baseParams(14, 90).apply { flags = WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL }
        panel = p; panelParams = params
        wm.addView(p, params)
    }

    private fun label(textValue: String, size: Float, bold: Boolean): TextView =
        TextView(this).apply {
            text = textValue; textSize = size; setTextColor(Color.WHITE)
            if (bold) typeface = Typeface.DEFAULT_BOLD
            setPadding(4, 5, 4, 5)
        }

    private fun removePanel() {
        panel?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        panel = null; panelParams = null
    }

    private fun hideOverlay() {
        removePanel()
        pill?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        pill = null; showing = false
    }

    override fun onDestroy() {
        handler.removeCallbacks(watcher)
        hideOverlay()
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
}
