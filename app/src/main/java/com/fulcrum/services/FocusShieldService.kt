package com.fulcrum.services

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import com.fulcrum.MainActivity
import java.time.LocalDate

class FocusShieldService : Service() {
    private var overlayView: LinearLayout? = null
    private lateinit var windowManager: WindowManager
    private var pausedUntilMillis: Long = 0L
    private var pauseUsedEpochDay: Long = -1

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        startForeground(NOTIFICATION_ID, buildNotification())
        showOverlay()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        showOverlay()
        return START_STICKY
    }

    override fun onDestroy() {
        hideOverlay()
        super.onDestroy()
    }

    private fun showOverlay() {
        if (System.currentTimeMillis() < pausedUntilMillis || overlayView != null) return
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xEE07090C.toInt())
            gravity = Gravity.CENTER
            setPadding(40, 40, 40, 40)
        }

        val title = TextView(this).apply {
            text = "Focus Shield Active"
            setTextColor(0xFFDDE4EE.toInt())
            textSize = 26f
        }

        val subtitle = TextView(this).apply {
            text = "Complete today's Fulcrum tasks to unlock apps."
            setTextColor(0xFF8E98A6.toInt())
            textSize = 16f
        }

        val openButton = Button(this).apply {
            text = "Open Fulcrum"
            setOnClickListener {
                startActivity(Intent(this@FocusShieldService, MainActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                })
            }
        }

        val pauseButton = Button(this).apply {
            text = "Emergency pause (60s)"
            setOnClickListener { activateEmergencyPause() }
        }

        layout.addView(title)
        layout.addView(subtitle)
        layout.addView(openButton)
        layout.addView(pauseButton)

        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )
        windowManager.addView(layout, params)
        overlayView = layout
    }

    private fun hideOverlay() {
        overlayView?.let {
            windowManager.removeView(it)
            overlayView = null
        }
    }

    private fun activateEmergencyPause() {
        val today = LocalDate.now().toEpochDay()
        if (pauseUsedEpochDay == today) return
        pauseUsedEpochDay = today
        pausedUntilMillis = System.currentTimeMillis() + 60_000
        hideOverlay()
    }

    private fun buildNotification(): Notification {
        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "Focus Shield", NotificationManager.IMPORTANCE_LOW)
            manager.createNotificationChannel(channel)
        }

        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this,
            100,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return Notification.Builder(this, CHANNEL_ID)
            .setContentTitle("Fulcrum Shield Running")
            .setContentText("Shield remains active until you pass today's threshold.")
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setContentIntent(pendingIntent)
            .build()
    }

    companion object {
        private const val CHANNEL_ID = "fulcrum_shield"
        private const val NOTIFICATION_ID = 42
    }
}
