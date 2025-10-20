package com.example.act_login

import android.os.Bundle
import android.os.CountDownTimer
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import cn.pedant.SweetAlert.SweetAlertDialog

class CrearClaveActivity : AppCompatActivity() {

    private lateinit var codigoInput: EditText
    private lateinit var nuevaClave: EditText
    private lateinit var repetirClave: EditText
    private lateinit var btnCrear: Button
    private lateinit var contador: TextView

    private var codigoEsperado: Int = 0
    private var codigoValido = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_crear_clave)

        codigoInput = findViewById(R.id.codigoInput)
        nuevaClave = findViewById(R.id.nuevaClave)
        repetirClave = findViewById(R.id.repetirClave)
        btnCrear = findViewById(R.id.btnCrear)
        contador = findViewById(R.id.contador)

        // Recibir código desde RecuperarActivity
        codigoEsperado = intent.getIntExtra("codigo", 0)

        // Temporizador de 60 segundos
        object : CountDownTimer(60000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                contador.text = "${millisUntilFinished / 1000} segundos restantes"
            }

            override fun onFinish() {
                codigoValido = false
                contador.text = "Código expirado"
            }
        }.start()

        btnCrear.setOnClickListener {
            val codigoIngresado = codigoInput.text.toString()
            val clave = nuevaClave.text.toString()
            val repetir = repetirClave.text.toString()

            if (codigoIngresado.isEmpty() || clave.isEmpty() || repetir.isEmpty()) {
                alertError("Debe completar todos los campos.")
                return@setOnClickListener
            }

            if (!codigoValido) {
                alertError("El código ha expirado.")
                return@setOnClickListener
            }

            if (codigoIngresado.toIntOrNull() != codigoEsperado) {
                alertError("El código ingresado no es correcto.")
                return@setOnClickListener
            }

            if (clave != repetir) {
                alertError("Las contraseñas no coinciden.")
                return@setOnClickListener
            }

            if (!esClaveSegura(clave)) {
                alertError("La contraseña debe tener al menos 8 caracteres, con mayúscula, minúscula, número y símbolo.")
                return@setOnClickListener
            }

            SweetAlertDialog(this, SweetAlertDialog.SUCCESS_TYPE)
                .setTitleText("¡Éxito!")
                .setContentText("Su contraseña ha sido restablecida correctamente.")
                .show()
        }
    }

    private fun esClaveSegura(clave: String): Boolean {
        val regex = Regex("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#\$%^&*()_+\\-=]).{8,}\$")
        return regex.matches(clave)
    }

    private fun alertError(msg: String) {
        SweetAlertDialog(this, SweetAlertDialog.ERROR_TYPE)
            .setTitleText("Error")
            .setContentText(msg)
            .show()
    }
}
