package com.filtrotest

import android.accessibilityservice.AccessibilityService
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent

class TestAccessibilityService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private val beat = object : Runnable {
        override fun run() {
            getSharedPreferences("state", MODE_PRIVATE)
                .edit().putLong("acc_last", System.currentTimeMillis()).apply()
            handler.postDelayed(this, 10_000)
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        getSharedPreferences("state", MODE_PRIVATE)
            .edit().putLong("acc_start", System.currentTimeMillis()).apply()
        handler.removeCallbacks(beat)
        handler.post(beat)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // No hace nada: solo es una prueba de estabilidad.
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        handler.removeCallbacks(beat)
        getSharedPreferences("state", MODE_PRIVATE)
            .edit().putLong("acc_end", System.currentTimeMillis()).apply()
        super.onDestroy()
    }
}
