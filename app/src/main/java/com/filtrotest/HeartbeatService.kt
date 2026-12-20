package com.filtrotest

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper

class HeartbeatService : Service() {

    private val handler = Handler(Looper.getMainLooper())
    private val beat = object : Runnable {
        override fun run() {
            getSharedPreferences("state", MODE_PRIVATE)
                .edit().putLong("hb_last", System.currentTimeMillis()).apply()
            handler.postDelayed(this, 10_000)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val channelId = "heartbeat"
        if (Build.VERSION.SDK_INT >= 26) {
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(
                NotificationChannel(channelId, "Prueba", NotificationManager.IMPORTANCE_LOW)
            )
        }

        val notification = if (Build.VERSION.SDK_INT >= 26) {
            Notification.Builder(this, channelId)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
            .setContentTitle("FiltroTest activo")
            .setContentText("Servicio de prueba en ejecucion")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setOngoing(true)
            .build()

        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(1, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(1, notification)
        }

        val p = getSharedPreferences("state", MODE_PRIVATE)
        p.edit().putLong("hb_start", System.currentTimeMillis()).apply()

        handler.removeCallbacks(beat)
        handler.post(beat)

        return START_STICKY
    }

    override fun onDestroy() {
        handler.removeCallbacks(beat)
        getSharedPreferences("state", MODE_PRIVATE)
            .edit().putLong("hb_end", System.currentTimeMillis()).apply()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
