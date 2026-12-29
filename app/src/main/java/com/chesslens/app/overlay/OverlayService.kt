package com.chesslens.app.overlay

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import androidx.core.app.NotificationCompat

class OverlayService : Service() {
    private lateinit var windowManager: WindowManager
    private var overlayView: OverlayView? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        startForeground(1001, buildNotification())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_SHOW -> showOverlay()
            ACTION_HIDE -> { hideOverlay(); stopSelf() }
        }
        return START_STICKY
    }

    private fun showOverlay() {
        if (overlayView != null) return
        val view = OverlayView(this)
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 100
            y = 300
        }
        windowManager.addView(view, params)
        overlayView = view
        OverlayState.update { it.copy(overlayAttached = true) }
    }

    private fun hideOverlay() {
        overlayView?.let { windowManager.removeView(it) }
        overlayView = null
        OverlayState.update { it.copy(overlayAttached = false) }
    }

    override fun onDestroy() {
        hideOverlay()
        super.onDestroy()
    }

    private fun buildNotification(): Notification {
        val cm = getSystemService(NotificationManager::class.java)
        val channelId = "chesslens_overlay"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (cm.getNotificationChannel(channelId) == null) {
                cm.createNotificationChannel(
                    NotificationChannel(channelId, "ChessLens", NotificationManager.IMPORTANCE_LOW)
                )
            }
        }
        return NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .setContentTitle("ChessLens")
            .setContentText("Overlay aktif")
            .setOngoing(true)
            .build()
    }

    companion object {
        const val ACTION_SHOW = "com.chesslens.app.overlay.SHOW"
        const val ACTION_HIDE = "com.chesslens.app.overlay.HIDE"

        fun show(context: Context) {
            val i = Intent(context, OverlayService::class.java).setAction(ACTION_SHOW)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(i)
            } else {
                context.startService(i)
            }
        }
        fun hide(context: Context) {
            val i = Intent(context, OverlayService::class.java).setAction(ACTION_HIDE)
            context.startService(i)
        }
    }
}
