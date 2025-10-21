package com.example.act_login

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class activity_menu_principal : AppCompatActivity() {

    private lateinit var btnCrud: Button
    private lateinit var btnSensor: Button
    private lateinit var btnDesarrollador: Button
    private lateinit var fecha: TextView

    private val handler = Handler(Looper.getMainLooper())
    private val updateRunnable = object : Runnable {
        override fun run() {
            val now = Date()
            val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
            fecha.text = sdf.format(now)
            handler.postDelayed(this, 1000) // actualiza cada segundo
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_menu_principal)

        // Ajuste de insets (mantengo tu lógica)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Vincular vistas
        btnCrud = findViewById(R.id.btn_crud)
        btnSensor = findViewById(R.id.btn_sensor)
        btnDesarrollador = findViewById(R.id.btn_desarrollador)
        // Asegúrate de que tu layout tenga este TextView con id "fecha"
        fecha = findViewById(R.id.txt_fecha)

        // Listeners originales
        btnCrud.setOnClickListener {
            val intent = Intent(this, CRUD_Usuarios::class.java)
            startActivity(intent)
        }

        btnSensor.setOnClickListener {
            val intent = Intent(this, MicroServicios::class.java)
            startActivity(intent)
        }

        btnDesarrollador.setOnClickListener {
            val intent = Intent(this, activity_desarrollador::class.java)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        // Iniciar actualización cuando la Activity esté visible
        handler.post(updateRunnable)
    }

    override fun onPause() {
        super.onPause()
        // Detener actualizaciones para ahorrar recursos
        handler.removeCallbacks(updateRunnable)
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
    }
}
