package com.example.act_login

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import cn.pedant.SweetAlert.SweetAlertDialog
import kotlin.random.Random

class recuperar : AppCompatActivity() {

    private lateinit var emailInput: EditText
    private lateinit var btnRecuperar: Button
    private var codigoGenerado: Int = 0
    private var codigoValido = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_recuperar)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


        emailInput = findViewById(R.id.emailInput)
        btnRecuperar = findViewById(R.id.btnRecuperar)

        btnRecuperar.setOnClickListener {
            val email = emailInput.text.toString().trim()

            if (email.isEmpty()) {
                SweetAlertDialog(this, SweetAlertDialog.ERROR_TYPE)
                    .setTitleText("Error")
                    .setContentText("Debe ingresar su correo electrónico.")
                    .show()
                return@setOnClickListener
            }


            codigoGenerado = Random.nextInt(10000, 99999)



            SweetAlertDialog(this, SweetAlertDialog.SUCCESS_TYPE)
                .setTitleText("Código Enviado")
                .setContentText("Se ha enviado un código de 5 dígitos a $email para la recuperación. El código expira en 1 minuto.")
                .show()
        }
    }
}