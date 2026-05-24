package com.example.taxisign.Conductor

import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.widget.Button
import android.widget.ImageButton
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.example.taxisign.R

class DuranteViajeConductor : AppCompatActivity() {

    private lateinit var vibrator: Vibrator

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.duranteviaje_conductor)

        vibrator = getSystemService(VIBRATOR_SERVICE) as Vibrator

        val btnFinalizar = findViewById<Button>(R.id.btnFinalizarViaje)
        val btnSos = findViewById<CardView>(R.id.btnSos)
        val btnChat = findViewById<ImageButton>(R.id.btnMensajePasajero)

        // 1. Botón SOS (Emergencia)
        btnSos.setOnClickListener {
            vibrarLargo()
            Toast.makeText(this, "¡ALERTA SOS ACTIVADA!", Toast.LENGTH_LONG).show()
        }

        // 2. Chat con pasajero
        btnChat.setOnClickListener {
            vibrarBreve()
            Toast.makeText(this, "Abriendo chat...", Toast.LENGTH_SHORT).show()
        }

        // 3. Confirmar Finalización de Viaje
        btnFinalizar.setOnClickListener {
            vibrarBreve()
            mostrarDialogoFinalizar()
        }
    }

    private fun mostrarDialogoFinalizar() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("¿Llegaste al destino?")
        builder.setMessage("Confirma que el viaje ha terminado para procesar el pago.")
        builder.setPositiveButton("SÍ, FINALIZAR") { _, _ ->
            Toast.makeText(this, "Viaje completado con éxito", Toast.LENGTH_SHORT).show()
            // Regresar al panel principal o ir a resumen
            finish()
        }
        builder.setNegativeButton("CANCELAR", null)
        builder.show()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun vibrarBreve() {
        vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun vibrarLargo() {
        vibrator.vibrate(VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE))
    }
}