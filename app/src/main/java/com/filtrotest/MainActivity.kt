package com.filtrotest

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.text.format.DateFormat
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.Date

class MainActivity : Activity() {

    private lateinit var status: TextView
    private val handler = Handler(Looper.getMainLooper())
    private val refresh = object : Runnable {
        override fun run() {
            updateStatus()
            handler.postDelayed(this, 2000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 60, 40, 40)
        }

        status = TextView(this).apply { textSize = 16f }
        layout.addView(status)

        fun addButton(text: String, action: () -> Unit) {
            val b = Button(this)
            b.text = text
            b.setOnClickListener { action() }
            layout.addView(
                b,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            )
        }

        addButton("1. Permitir notificaciones") {
            if (Build.VERSION.SDK_INT >= 33) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
            }
        }
        addButton("2. Abrir ajustes de accesibilidad") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        addButton("3. Iniciar servicio en primer plano") {
            val i = Intent(this, HeartbeatService::class.java)
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(i) else startService(i)
        }
        addButton("4. Ajustes de la app (batería, inicio automático)") {
            val i = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
            i.data = Uri.parse("package:$packageName")
            startActivity(i)
        }
        addButton("Borrar registro") {
            getSharedPreferences("state", MODE_PRIVATE).edit().clear().apply()
            updateStatus()
        }

        val scroll = ScrollView(this)
        scroll.addView(layout)
        setContentView(scroll)
    }

    override fun onResume() {
        super.onResume()
        handler.post(refresh)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(refresh)
    }

    private fun fmt(ms: Long): String =
        if (ms == 0L) "nunca" else DateFormat.format("dd/MM HH:mm:ss", Date(ms)).toString()

    private fun updateStatus() {
        val p = getSharedPreferences("state", MODE_PRIVATE)
        val enabled = (Settings.Secure.getString(
            contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: "").contains(packageName)

        status.text = """
            Ahora: ${fmt(System.currentTimeMillis())}

            ACCESIBILIDAD
            Activada en ajustes: ${if (enabled) "SI" else "NO"}
            Conectada desde: ${fmt(p.getLong("acc_start", 0))}
            Ultimo latido: ${fmt(p.getLong("acc_last", 0))}
            Ultima desconexion: ${fmt(p.getLong("acc_end", 0))}

            SERVICIO PRIMER PLANO
            Iniciado: ${fmt(p.getLong("hb_start", 0))}
            Ultimo latido: ${fmt(p.getLong("hb_last", 0))}
            Ultima parada: ${fmt(p.getLong("hb_end", 0))}

            Si el ultimo latido se queda viejo (mas de 1 minuto) o aparece una desconexion, Xiaomi cerro el servicio.
        """.trimIndent()
    }
}
