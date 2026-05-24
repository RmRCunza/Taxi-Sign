package com.example.taxisign.pasajero

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.taxisign.R
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.net.FindAutocompletePredictionsRequest
import com.google.android.libraries.places.api.net.PlacesClient

class BuscarDestinoActivity :
    AppCompatActivity(),
    OnMapReadyCallback {

    private var vibrator: Vibrator? = null

    private lateinit var mMap: GoogleMap

    private lateinit var placesClient: PlacesClient

    private lateinit var etBusqueda: EditText

    private lateinit var recyclerResultados: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContentView(R.layout.buscar_destino)

        vibrator =
            getSystemService(VIBRATOR_SERVICE) as? Vibrator

        // GOOGLE MAPS

        val mapFragment =
            supportFragmentManager
                .findFragmentById(R.id.map)
                    as SupportMapFragment

        mapFragment.getMapAsync(this)

        // GOOGLE PLACES

        if (!Places.isInitialized()) {

            Places.initialize(
                applicationContext,
                "AIzaSyBXZDPoloKmzL9k0tDLBjfQ37hZ2kh87JE"
            )
        }

        placesClient =
            Places.createClient(this)

        // REFERENCIAS

        val btnBack =
            findViewById<ImageButton>(
                R.id.btn_back
            )

        etBusqueda =
            findViewById(
                R.id.et_busqueda
            )

        recyclerResultados =
            findViewById(
                R.id.recyclerResultados
            )

        recyclerResultados.layoutManager =
            LinearLayoutManager(this)

        val btnAceptarDestino =
            findViewById<LinearLayout>(
                R.id.btn_confirmar_destino
            )

        // BOTON ATRAS

        btnBack.setOnClickListener {

            vibrar()

            finish()
        }

        // BUSQUEDA EN TIEMPO REAL

        etBusqueda.addTextChangedListener(

            object : TextWatcher {

                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {
                }

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {

                    buscarDirecciones(
                        s.toString()
                    )
                }

                override fun afterTextChanged(
                    s: Editable?
                ) {
                }
            }
        )

        // CONFIRMAR DESTINO

        btnAceptarDestino.setOnClickListener {

            vibrar()

            val destino =
                etBusqueda.text
                    .toString()
                    .trim()

            if (destino.isEmpty()) {

                Toast.makeText(
                    this,
                    "Selecciona un destino",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            Toast.makeText(
                this,
                "Destino: $destino",
                Toast.LENGTH_SHORT
            ).show()

            val intent =
                Intent(
                    this,
                    BuscarConductorActivity::class.java
                )

            intent.putExtra(
                "destino",
                destino
            )

            startActivity(intent)
        }
    }

    override fun onMapReady(
        googleMap: GoogleMap
    ) {

        mMap = googleMap

        // ESTILO OSCURO

        mMap.setMapStyle(
            MapStyleOptions.loadRawResourceStyle(
                this,
                R.raw.map_style_dark
            )
        )

        // CONFIGURACIONES

        mMap.uiSettings.isCompassEnabled =
            false

        mMap.uiSettings.isZoomControlsEnabled =
            false

        mMap.uiSettings.isMapToolbarEnabled =
            false

        mMap.uiSettings.isMyLocationButtonEnabled =
            false

        // PERMISOS

        if (
            ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            ActivityCompat.requestPermissions(
                this,
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION
                ),
                2001
            )

            return
        }

        // UBICACION ACTUAL

        mMap.isMyLocationEnabled = true

        moverAMiUbicacion()
    }

    private fun moverAMiUbicacion() {

        if (
            ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val fusedLocationClient =
            LocationServices
                .getFusedLocationProviderClient(this)

        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->

                if (location != null) {

                    val miUbicacion =
                        LatLng(
                            location.latitude,
                            location.longitude
                        )

                    mMap.animateCamera(
                        CameraUpdateFactory.newLatLngZoom(
                            miUbicacion,
                            16f
                        )
                    )
                }
            }
    }

    private fun buscarDirecciones(
        query: String
    ) {

        if (query.length < 3) {

            recyclerResultados.visibility =
                View.GONE

            return
        }

        val request =
            FindAutocompletePredictionsRequest
                .builder()
                .setQuery(query)
                .build()

        placesClient
            .findAutocompletePredictions(request)
            .addOnSuccessListener { response ->

                recyclerResultados.visibility =
                    View.VISIBLE

                val resultados =
                    response.autocompletePredictions

                // AQUI LUEGO PONDREMOS EL ADAPTER
            }
    }

    private fun vibrar() {

        vibrator?.let {

            if (!it.hasVibrator()) return

            if (
                Build.VERSION.SDK_INT >=
                Build.VERSION_CODES.O
            ) {

                it.vibrate(
                    VibrationEffect.createOneShot(
                        70,
                        VibrationEffect.DEFAULT_AMPLITUDE
                    )
                )

            } else {

                @Suppress("DEPRECATION")

                it.vibrate(70)
            }
        }
    }
}