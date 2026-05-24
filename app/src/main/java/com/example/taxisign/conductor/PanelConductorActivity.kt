package com.example.taxisign.conductor

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.example.taxisign.R
import com.example.taxisign.Soporte
import com.example.taxisign.conductor.BuscarPasajero

class PanelConductorActivity : AppCompatActivity() {

    private var isOnline = false
    private lateinit var vibrator: Vibrator

    // Handler y Runnable para controlar el retraso antes de buscar pasajeros
    private val handlerSolicitud = Handler(Looper.getMainLooper())
    private lateinit var runnableBuscarPasajero: Runnable

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.panel_conductor)

        // Inicializamos el vibrador para dar feedback táctil a los botones
        vibrator = getSystemService(VIBRATOR_SERVICE) as Vibrator

        // --- 1. REFERENCIAS DE LOS BOTONES ---

        // Superiores
        val btnPerfil = findViewById<CardView>(R.id.btnIrPerfil)
        val btnGananciasMoneda = findViewById<CardView>(R.id.btnIrGanancias)
        val tvReseñas = findViewById<TextView>(R.id.btnIrComentarios)

        // Menú Lateral (Iconos)
        val btnDocumentos = findViewById<CardView>(R.id.btnIrDocumentos)
        val btnSoporte = findViewById<CardView>(R.id.btnIrSoporte)
        val btnAjustes = findViewById<CardView>(R.id.btnIrAjustes)

        // Panel Inferior y Estado
        val btnToggleStatus = findViewById<Button>(R.id.btnToggleStatus)
        val tvStatusLabel = findViewById<TextView>(R.id.tvStatusLabel)
        val tvGananciaHoy = findViewById<TextView>(R.id.tvGananciaHoy)
        val tvViajesHoy = findViewById<TextView>(R.id.tvViajesHoy)

        // --- 2. CONFIGURACIÓN DE NAVEGACIÓN FUNCIONAL ---

        btnPerfil.setOnClickListener { navegarA(PerfilConductorActivity::class.java) }
        btnGananciasMoneda.setOnClickListener { navegarA(ActivityGanancias::class.java) }
        tvReseñas.setOnClickListener { navegarA(ComentariosConductor::class.java) }
        btnDocumentos.setOnClickListener { navegarA(DocumentosConductor::class.java) }
        btnSoporte.setOnClickListener { navegarA(Soporte::class.java) }
        btnAjustes.setOnClickListener { navegarA(AjustesConductor::class.java) }

        // --- 3. DEFINICIÓN DE LA ACCIÓN AUTOMÁTICA DE BÚSQUEDA ---

        runnableBuscarPasajero = Runnable {
            if (isOnline) {
                vibrarDispositivo(150) // Vibración de aviso
                Toast.makeText(this, "Iniciando radar de viaje...", Toast.LENGTH_SHORT).show()

                // REDIRECCIÓN CORRECTA: Abre la pantalla que indicaste
                val intentBuscar = Intent(this, BuscarPasajero::class.java)
                startActivity(intentBuscar)
            }
        }

        // --- 4. LÓGICA DEL BOTÓN DE ESTADO (TURNO) ---

        btnToggleStatus.setOnClickListener {
            vibrarDispositivo(50)
            if (!isOnline) {
                // Conectar
                isOnline = true
                btnToggleStatus.text = "FINALIZAR TURNO"
                btnToggleStatus.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#FF4B4B"))
                btnToggleStatus.setTextColor(Color.WHITE)

                tvStatusLabel.text = "CONECTADO - BUSCANDO PASAJEROS"
                tvStatusLabel.setTextColor(Color.parseColor("#4CAF50"))

                // Valores de ejemplo al conectar
                tvGananciaHoy.text = "S/ 25.00"
                tvViajesHoy.text = "2"

                Toast.makeText(this, "Modo Conductor Activo", Toast.LENGTH_SHORT).show()

                // SIMULACIÓN: Tras 3 segundos (3000ms) te lleva automáticamente a BuscarPasajero
                handlerSolicitud.postDelayed(runnableBuscarPasajero, 3000)

            } else {
                // Desconectar
                isOnline = false
                btnToggleStatus.text = "INICIAR TURNO"
                btnToggleStatus.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#FFD600"))
                btnToggleStatus.setTextColor(Color.parseColor("#151B31"))

                tvStatusLabel.text = "ESTÁS DESCONECTADO"
                tvStatusLabel.setTextColor(Color.parseColor("#B8C1D9"))

                Toast.makeText(this, "Has salido de línea", Toast.LENGTH_SHORT).show()

                // CANCELACIÓN: Si se desconecta, se cancela la búsqueda automática
                handlerSolicitud.removeCallbacks(runnableBuscarPasajero)
            }
        }
    }

    /**
     * Función auxiliar para navegar de forma limpia y con vibración
     */
    private fun navegarA(claseDestino: Class<*>) {
        vibrarDispositivo(30)
        val intent = Intent(this, claseDestino)
        startActivity(intent)
    }

    /**
     * Vibración para dar seguridad al usuario al tocar botones
     */
    private fun vibrarDispositivo(milisegundos: Long) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(milisegundos, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            vibrator.vibrate(milisegundos)
        }
    }

    override fun onPause() {
        super.onPause()
        // Limpieza preventiva para que no se ejecute en segundo plano si la actividad se pausa
        handlerSolicitud.removeCallbacks(runnableBuscarPasajero)
    }
}