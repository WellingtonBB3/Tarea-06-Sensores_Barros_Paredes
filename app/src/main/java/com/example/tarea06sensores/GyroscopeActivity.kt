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
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.max
import kotlin.math.sqrt

class GyroscopeActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var giroscopio: Sensor? = null
    private var acelerometro: Sensor? = null

    private lateinit var txtValores: TextView
    private lateinit var txtEstado: TextView

    private var timestamp: Long = 0
    private var pitch: Float = 0f // Inclinación Y (adelante/atrás en grados)
    private var roll: Float = 0f  // Inclinación X (izquierda/derecha en grados)

    private var pitchOffset: Float = 0f
    private var rollOffset: Float = 0f

    private var currentWx: Float = 0f
    private var currentWy: Float = 0f
    private var currentWz: Float = 0f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_gyroscope)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        txtValores = findViewById(R.id.txt_valores)
        txtEstado = findViewById(R.id.txt_estado)

        val btnCalibrar = findViewById<Button>(R.id.btn_calibrar)
        val btnVolver = findViewById<Button>(R.id.btn_volver)

        btnVolver.setOnClickListener { finish() }
        btnCalibrar.setOnClickListener {
            pitchOffset = pitch
            rollOffset = roll
            Toast.makeText(this, "Nivel calibrado a 0°", Toast.LENGTH_SHORT).show()
        }

        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        giroscopio = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
        acelerometro = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        if (giroscopio == null) {
            val msg = "El dispositivo no cuenta con sensor de giroscopio"
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
            txtEstado.text = msg
        }
    }

    override fun onResume() {
        super.onResume()
        timestamp = 0
        giroscopio?.also { sensor ->
            sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_GAME)
        }
        acelerometro?.also { sensor ->
            sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return

        if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
            val ax = event.values[0]
            val ay = event.values[1]
            val az = event.values[2]

            // Calcular inclinación base de acelerómetro
            val accPitch = (atan2(ay.toDouble(), sqrt(((ax * ax) + (az * az)).toDouble())) * (180.0 / Math.PI)).toFloat()
            val accRoll = (atan2(-ax.toDouble(), az.toDouble()) * (180.0 / Math.PI)).toFloat()

            // Inicialización si el giroscopio recién arranca
            if (timestamp == 0L) {
                pitch = accPitch
                roll = accRoll
            }
        }

        if (event.sensor.type == Sensor.TYPE_GYROSCOPE) {
            currentWx = event.values[0]
            currentWy = event.values[1]
            currentWz = event.values[2]

            if (timestamp != 0L) {
                val dt = ((event.timestamp - timestamp) * 1.0f) / 1000000000.0f

                // Integrar velocidad angular (rad/s -> grados)
                pitch += (currentWx * dt * (180.0f / Math.PI.toFloat()))
                roll += (currentWy * dt * (180.0f / Math.PI.toFloat()))
            }
            timestamp = event.timestamp

            actualizarNivelador()
        }
    }

    private fun actualizarNivelador() {
        val finalPitch = pitch - pitchOffset
        val finalRoll = roll - rollOffset

        val maxInclinacion = max(abs(finalPitch), abs(finalRoll))

        val textoValores = String.format(
            Locale.getDefault(),
            "Pitch (Adelante/Atrás): %.1f°\nRoll (Izquierda/Derecha): %.1f°\n\nVelocidad Angular Giroscopio:\nX: %.2f | Y: %.2f | Z: %.2f rad/s",
            finalPitch, finalRoll, currentWx, currentWy, currentWz,
        )

        txtValores.text = textoValores

        val orientacionDetalle = StringBuilder()
        if (finalPitch > 2.0f) orientacionDetalle.append("Inclinado hacia abajo/adelante ")
        else if (finalPitch < -2.0f) orientacionDetalle.append("Inclinado hacia arriba/atrás ")

        if (finalRoll > 2.0f) orientacionDetalle.append("Inclinado a la derecha")
        else if (finalRoll < -2.0f) orientacionDetalle.append("Inclinado a la izquierda")

        if (maxInclinacion <= 1.5f) {
            txtEstado.text = "🟢 SUPERFICIE NIVELADA ✓\n(0° de Desviación)"
            txtEstado.setTextColor("#00E676".toColorInt())
        } else if (maxInclinacion <= 5.0f) {
            txtEstado.text = buildString {
                append("🟡 LIGERAMENTE INCLINADO\n")
                append(orientacionDetalle.toString().trim())
            }
            txtEstado.setTextColor("#FFC107".toColorInt())
        } else {
            txtEstado.text = buildString {
                append("🔴 SUPERFICIE DESNIVELADA\n")
                append(orientacionDetalle.toString().trim())
            }
            txtEstado.setTextColor("#FF5252".toColorInt())
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}