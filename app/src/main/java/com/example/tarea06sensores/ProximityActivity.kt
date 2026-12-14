package com.example.tarea06sensores

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.toColorInt
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.util.Locale

class ProximityActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var sensorProximidad: Sensor? = null

    private lateinit var txtDistancia: TextView
    private lateinit var txtEstado: TextView
    private lateinit var txtSubtitulo: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_proximity)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        txtDistancia = findViewById(R.id.txt_distancia)
        txtEstado = findViewById(R.id.txt_estado)
        txtSubtitulo = findViewById(R.id.txt_subtitulo)

        val btnVolver = findViewById<Button>(R.id.btn_volver)
        btnVolver.setOnClickListener { finish() }

        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        sensorProximidad = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY)

        if (sensorProximidad == null) {
            val msg = "⚠️ El dispositivo no cuenta con sensor de proximidad activo"
            Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
            txtEstado.text = msg
            txtEstado.setTextColor("#FF5252".toColorInt())
        } else {
            txtSubtitulo.text = buildString {
                append("Sensor: Proximidad (")
                append(sensorProximidad?.name ?: "Genérico")
                append(")\n\n Ubicación: Cubre el borde SUPERIOR de tu teléfono (junto al auricular de llamadas)")
            }
        }
    }

    override fun onResume() {
        super.onResume()
        sensorProximidad?.also { sensor ->
            // Usamos SENSOR_DELAY_UI / FASTEST para respuesta inmediata al cubrir el sensor
            sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_FASTEST)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_PROXIMITY) {
            val distancia = event.values[0]
            val maxRango = sensorProximidad?.maximumRange ?: 5.0f

            // Los sensores de proximidad en Android suelen ser binarios (0.0 = Cerca, MaxRango = Lejos)
            // o medir distancia en cm. Si distancia < maxRango o es igual a 0.0, el objeto está CERCA.
            val estaCerca = (distancia < maxRango) || (distancia == 0.0f)

            val textoDistancia = String.format(
                Locale.getDefault(),
                "Valor del sensor: %.1f cm\nRango máximo del sensor: %.1f cm",
                distancia, maxRango,
            )

            txtDistancia.text = textoDistancia

            if (estaCerca) {
                txtEstado.text = "⚠️ OBJETO DETECTADO CERCA\n(Mano u objeto tapando la parte superior)"
                txtEstado.setTextColor("#FF5252".toColorInt()) // Rojo Alerta
            } else {
                txtEstado.text = "✅ OBJETO LEJOS\n(Sensor libre / Sin obstáculos)"
                txtEstado.setTextColor("#00E676".toColorInt()) // Verde Ok
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}