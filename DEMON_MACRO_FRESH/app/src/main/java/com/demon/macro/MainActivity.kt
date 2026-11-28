package com.demon.macro

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var status: TextView
    private lateinit var log: TextView
    private var running = false
    private var cycles = 0
    private var delayMs = 350L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(28, 40, 28, 24)
            setBackgroundColor(0xFF10141C.toInt())
        }
        fun label(text: String, size: Float, color: Int = 0xFFFFFFFF.toInt()) =
            TextView(this).apply { this.text = text; textSize = size; setTextColor(color); gravity = Gravity.CENTER; setPadding(0, 12, 0, 12) }
        root.addView(label("DEMON MACRO", 28f))
        root.addView(label("SEQUENCE LAB · MODO DE PRUEBA", 13f, 0xFF9AA9BC.toInt()))
        status = label("LISTO · SIMULADOR LOCAL", 17f, 0xFF6DE0A5.toInt())
        root.addView(status)
        root.addView(label("Esta app no controla Free Fire ni envía toques a otras aplicaciones.", 14f, 0xFFFFC978.toInt()))
        val delayInfo = label("Intervalo entre eventos: 350 ms", 15f)
        root.addView(delayInfo)
        val adjust = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        val minus = Button(this).apply { text = "− 50 ms"; setOnClickListener { delayMs = (delayMs - 50).coerceAtLeast(50); delayInfo.text = "Intervalo entre eventos: " + delayMs + " ms" } }
        val plus = Button(this).apply { text = "+ 50 ms"; setOnClickListener { delayMs = (delayMs + 50).coerceAtMost(5000); delayInfo.text = "Intervalo entre eventos: " + delayMs + " ms" } }
        adjust.addView(minus); adjust.addView(plus); root.addView(adjust)
        val start = Button(this).apply { text = "INICIAR SECUENCIA DE PRUEBA"; setOnClickListener { startSequence() } }
        root.addView(start)
        val stop = Button(this).apply { text = "DETENER"; setOnClickListener { running = false; status.text = "DETENIDO"; addLog("Secuencia detenida") } }
        root.addView(stop)
        root.addView(label("REGISTRO DE EVENTOS", 16f))
        log = label("Sin eventos todavía", 13f, 0xFFB8C5D6.toInt())
        root.addView(log)
        setContentView(root)
    }

    private fun startSequence() {
        if (running) return
        running = true
        cycles = 0
        addLog("Inicio de simulación")
        nextEvent(0)
    }

    private fun nextEvent(step: Int) {
        if (!running) return
        val events = listOf("Disparo simulado", "Liberación del botón (simulada)", "Cambio a ranura secundaria (simulado)", "Regreso a ranura principal (simulado)")
        if (step >= events.size) {
            cycles++
            status.text = "CICLO " + cycles + " COMPLETADO"
            running = false
            addLog("Prueba completada correctamente")
            return
        }
        status.text = "EJECUTANDO · " + (step + 1) + "/4"
        addLog(events[step])
        handler.postDelayed({ nextEvent(step + 1) }, delayMs)
    }

    private fun addLog(message: String) {
        log.text = "• " + message + "\n" + log.text.toString().take(700)
    }

    override fun onDestroy() {
        running = false
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}
