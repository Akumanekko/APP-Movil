package com.example.act_login

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import cn.pedant.SweetAlert.SweetAlertDialog
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import org.json.JSONException

lateinit var usu: EditText
lateinit var clave: EditText
lateinit var btn: Button
lateinit var Datos: RequestQueue

class MainActivity : AppCompatActivity() {

    private lateinit var btnIngresar: Button
    private lateinit var linkRegistrarse: TextView
    private lateinit var linkOlvideClave: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        usu = findViewById(R.id.input_usuario)
        clave = findViewById(R.id.input_contrasena)
        btn = findViewById(R.id.btn_ingresar)
        Datos = Volley.newRequestQueue(this)

        btnIngresar = findViewById(R.id.btn_ingresar)
        linkRegistrarse = findViewById(R.id.link_registrarse)
        linkOlvideClave = findViewById(R.id.link_olvide_contrasena)

        // 🔹 Validar antes de intentar iniciar sesión
        btnIngresar.setOnClickListener {
            val usuario = usu.text.toString().trim()
            val password = clave.text.toString().trim()

            if (usuario.isEmpty() || password.isEmpty()) {
                SweetAlertDialog(this, SweetAlertDialog.WARNING_TYPE)
                    .setTitleText("Campos vacíos")
                    .setContentText("Por favor, ingrese su usuario y contraseña")
                    .setConfirmText("OK")
                    .show()
            } else {
                consultarDatos(usuario, password)
            }
        }

        // 🔹 Ir a registro
        linkRegistrarse.setOnClickListener {
            val intent = Intent(this, RegistroActivity::class.java)
            startActivity(intent)
        }

        // 🔹 Ir a recuperar clave
        linkOlvideClave.setOnClickListener {
            val intent = Intent(this, recuperar::class.java)
            startActivity(intent)
        }
    }

    private fun consultarDatos(usu: String, pass: String) {
        val url = "http://23.22.68.222/apiconsultausu.php?usu=$usu&pass=$pass"
        val request = JsonObjectRequest(
            Request.Method.GET, url, null,
            { response ->
                try {
                    val estado = response.getString("estado")
                    if (estado == "0") {
                        SweetAlertDialog(this@MainActivity, SweetAlertDialog.ERROR_TYPE)
                            .setTitleText("Error")
                            .setContentText("Usuario o contraseña incorrectos")
                            .setConfirmText("OK")
                            .show()
                    } else {
                        // ✅ Si las credenciales son correctas, redirige al menú principal
                        val intent = Intent(this@MainActivity, activity_menu_principal::class.java)
                        SweetAlertDialog(this@MainActivity, SweetAlertDialog.SUCCESS_TYPE)
                            .setTitleText("Bienvenido")
                            .setContentText("Inicio de sesión exitoso")
                            .setConfirmText("Continuar")
                            .setConfirmClickListener { dialog ->
                                dialog.dismissWithAnimation()
                                startActivity(intent)
                                finish() // 🔹 Opcional: evita volver al login al presionar “atrás”
                            }
                            .show()
                    }
                } catch (e: JSONException) {
                    e.printStackTrace()
                }
            },
            {
                SweetAlertDialog(this@MainActivity, SweetAlertDialog.WARNING_TYPE)
                    .setTitleText("Error de conexión")
                    .setContentText("No se pudo conectar al servidor")
                    .setConfirmText("Reintentar")
                    .show()
            }
        )
        Datos.add(request)
    }
}





