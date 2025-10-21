package com.example.act_login

import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraManager
import android.icu.text.SimpleDateFormat
import android.icu.util.Calendar
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.android.volley.VolleyError
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import cn.pedant.SweetAlert.SweetAlertDialog
import org.json.JSONException
import org.json.JSONObject
import java.util.Locale

class MicroServicios : AppCompatActivity() {

    private lateinit var datos: RequestQueue
    private val mHandler = Handler(Looper.getMainLooper())
    private lateinit var fecha: TextView
    private lateinit var temp: TextView
    private lateinit var hum: TextView
    private lateinit var imagenTemp: ImageView
    private lateinit var imagenAmpolleta: ImageView

    // Variables nuevas para el control del flash/linterna
    private lateinit var cameraManager: CameraManager
    private var cameraId: String? = null

    private var esAmpolletaEncendida = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_micro_servicios)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        fecha = findViewById(R.id.txt_fecha)
        temp = findViewById(R.id.txt_temp)
        hum = findViewById(R.id.txt_humedad)
        imagenTemp = findViewById(R.id.imagen_temp)
        imagenAmpolleta = findViewById(R.id.imageView5)

        datos = Volley.newRequestQueue(this)

        cameraManager = getSystemService(Context.CAMERA_SERVICE) as CameraManager
        try {
            cameraId = cameraManager.cameraIdList[0]
        } catch (e: CameraAccessException) {
            e.printStackTrace()
            Toast.makeText(this, "Error al acceder a la cámara (flash)", Toast.LENGTH_SHORT).show()
        }

        imagenAmpolleta.setOnClickListener {
            controlarAmpolleta()
        }

        mHandler.post(refrescar)
    }

    private fun encenderFlash() {
        if (cameraId != null) {
            try {
                cameraManager.setTorchMode(cameraId!!, true)
            } catch (e: CameraAccessException) {
                e.printStackTrace()
            }
        }
    }

    private fun apagarFlash() {
        if (cameraId != null) {
            try {
                cameraManager.setTorchMode(cameraId!!, false)
            } catch (e: CameraAccessException) {
                e.printStackTrace()
            }
        }
    }

    private fun controlarAmpolleta() {
        esAmpolletaEncendida = !esAmpolletaEncendida

        if (esAmpolletaEncendida) {
            imagenAmpolleta.setImageResource(R.drawable.amprendida)
            mostrarSweetAlert("Luz Encendida", "La linterna está encendida.")
            encenderFlash() // ✅ Enciende la linterna real
        } else {
            imagenAmpolleta.setImageResource(R.drawable.amapagada)
            mostrarSweetAlert("Luz Apagada", "La linterna está apagada.")
            apagarFlash() // ✅ Apaga la linterna real
        }
    }

    override fun onPause() {
        super.onPause()
        if (esAmpolletaEncendida) {
            apagarFlash()
            esAmpolletaEncendida = false
        }
    }

    fun fechahora(): String {
        val sdf = SimpleDateFormat("dd MMMM YYYY, hh:mm:ssa", Locale.getDefault())
        return sdf.format(Calendar.getInstance().time)
    }

    private fun obtenerDatos() {
        val url = "https://www.pnk.cl/muestra_datos.php"
        val request = JsonObjectRequest(
            Request.Method.GET, url, null, { response: JSONObject ->
                try {
                    val temperatura = response.getString("temperatura")
                    val humedad = response.getString("humedad")

                    temp.text = "Temp: $temperatura °C"
                    hum.text = "Humedad: $humedad %"

                    val valor = temperatura.toFloat()
                    cambiarIconoTemperatura(valor)
                } catch (e: JSONException) {
                    e.printStackTrace()
                }
            },
            { error: VolleyError ->
                Toast.makeText(this, "Error de conexión a la API", Toast.LENGTH_SHORT).show()
                error.printStackTrace()
            }
        )
        datos.add(request)
    }

    private fun cambiarIconoTemperatura(valor: Float) {
        if (valor > 20) {
            imagenTemp.setImageResource(R.drawable.tempalta)
        } else {
            imagenTemp.setImageResource(R.drawable.tempbaja)
        }
    }

    private val refrescar = object : Runnable {
        override fun run() {
            fecha.text = fechahora()
            obtenerDatos()
            mHandler.postDelayed(this, 2000)
        }
    }

    private fun mostrarSweetAlert(titulo: String, contenido: String) {
        SweetAlertDialog(this, SweetAlertDialog.SUCCESS_TYPE)
            .setTitleText(titulo)
            .setContentText(contenido)
            .setConfirmText("OK")
            .show()
    }
}