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
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.sqrt

class AccelerometerActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var acelerometro: Sensor? = null

    private lateinit var txtValores: TextView
    private lateinit var txtEstado: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_accelerometer)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        txtValores = findViewById(R.id.txt_valores)
        txtEstado = findViewById(R.id.txt_estado)

        val btnVolver = findViewById<Button>(R.id.btn_volver)
        btnVolver.setOnClickListener { finish() }

        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        acelerometro = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        if (acelerometro == null) {
            val msg = "El dispositivo no cuenta con sensor de acelerómetro"
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
            txtEstado.text = msg
        }
    }

    override fun onResume() {
        super.onResume()
        acelerometro?.also { sensor ->
            sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_ACCELEROMETER) {
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]

            val magnitud = sqrt((x * x) + (y * y) + (z * z))
            val diffGravedad = abs(magnitud - SensorManager.GRAVITY_EARTH)

            val estadoMovimiento = when {
                diffGravedad > 7.0f -> " SACUDIDA / MOVIMIENTO INTENSO"
                diffGravedad > 2.5f -> " MOVIMIENTO MODERADO"
                diffGravedad > 0.8f -> " MOVIMIENTO LIGERO"
                else -> " DISPOSITIVO EN REPOSO (ESTÁTICO)"
            }

            val orientacion = when {
                x > 4.0f -> "Inclinación: Izquierda"
                x < -4.0f -> "Inclinación: Derecha"
                y > 4.0f -> "Posición: Vertical (Erguido)"
                y < -4.0f -> "Posición: Invertido"
                z > 8.0f -> "Posición: Horizontal (Mirando arriba)"
                z < -8.0f -> "Posición: Boca abajo"
                else -> "Orientación: Diagonal"
            }

            val textoValores = String.format(
                Locale.getDefault(),
                "Eje X: %.2f m/s²\nEje Y: %.2f m/s²\nEje Z: %.2f m/s²\n\nMagnitud Total: %.2f m/s²",
                x, y, z, magnitud,
            )

            txtValores.text = textoValores
            txtEstado.text = buildString {
                append(estadoMovimiento)
                append("\n")
                append(orientacion)
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}