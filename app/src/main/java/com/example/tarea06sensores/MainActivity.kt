package com.example.tarea06sensores

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val btnAcelerometro = findViewById<Button>(R.id.btn_acelerometro)
        val btnProximidad = findViewById<Button>(R.id.btn_proximidad)
        val btnGiroscopio = findViewById<Button>(R.id.btn_giroscopio)

        btnAcelerometro.setOnClickListener {
            val intent = Intent(this, AccelerometerActivity::class.java)
            startActivity(intent)
        }

        btnProximidad.setOnClickListener {
            val intent = Intent(this, ProximityActivity::class.java)
            startActivity(intent)
        }

        btnGiroscopio.setOnClickListener {
            val intent = Intent(this, GyroscopeActivity::class.java)
            startActivity(intent)
        }
    }
}