package com.example.act_login

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import cn.pedant.SweetAlert.SweetAlertDialog
import com.android.volley.AuthFailureError
import com.android.volley.DefaultRetryPolicy
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import java.util.HashMap

class RegistroActivity : AppCompatActivity() {

    private lateinit var nombre: EditText
    private lateinit var apellido: EditText
    private lateinit var email: EditText
    private lateinit var clave: EditText
    private lateinit var repetirClave: EditText
    private lateinit var btn_reg: Button

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_registro)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        nombre = findViewById(R.id.txtnombre)
        apellido = findViewById(R.id.txtapellido)
        email = findViewById(R.id.txtemail)
        clave = findViewById(R.id.txtclave)
        repetirClave = findViewById(R.id.txtrepetir_clave)
        btn_reg = findViewById(R.id.btn_registro)

        btn_reg.setOnClickListener {
            val nombreText = nombre.text.toString().trim()
            val apellidoText = apellido.text.toString().trim()
            val emailText = email.text.toString().trim()
            val claveText = clave.text.toString().trim()
            val repetirClaveText = repetirClave.text.toString().trim()

            // Validaciones básicas
            if (nombreText.isBlank() || apellidoText.isBlank() ||
                emailText.isBlank() || claveText.isBlank() || repetirClaveText.isBlank()
            ) {
                // Mostrar SweetAlert para campos vacíos
                SweetAlertDialog(this, SweetAlertDialog.WARNING_TYPE)
                    .setTitleText("Campos incompletos")
                    .setContentText("Por favor, complete todos los campos antes de continuar.")
                    .setConfirmText("Aceptar")
                    .setConfirmClickListener { d -> d.dismissWithAnimation() }
                    .show()
                return@setOnClickListener
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(emailText).matches()) {
                SweetAlertDialog(this, SweetAlertDialog.WARNING_TYPE)
                    .setTitleText("Email inválido")
                    .setContentText("Por favor, ingrese un email válido.")
                    .setConfirmText("Aceptar")
                    .setConfirmClickListener { d -> d.dismissWithAnimation() }
                    .show()
                return@setOnClickListener
            }

            if (claveText != repetirClaveText) {
                SweetAlertDialog(this, SweetAlertDialog.ERROR_TYPE)
                    .setTitleText("Error de Contraseña")
                    .setContentText("Las contraseñas ingresadas no coinciden. Por favor, verifique.")
                    .setConfirmText("Aceptar")
                    .setConfirmClickListener { d -> d.dismissWithAnimation() }
                    .show()
                return@setOnClickListener
            }

            // Combino nombre y apellido para el campo 'nombres' en la BD
            val nombresCompletos = "$nombreText $apellidoText"

            // Enviar al servidor: la tabla usa columnas (nombres, usuario, clave)
            enviarDatosServidor(nombresCompletos, emailText, claveText)
        }
    }

    /**
     * Envía los datos al script PHP en tu servidor que inserta en la tabla USUARIOS.
     * La tabla, según tu captura, tiene columnas: id, nombres, usuario, clave
     *
     * Asegúrate de que el script PHP en la URL lee POST['nombres'], POST['usuario'], POST['clave']
     * y responde con un texto que contenga "success" o "ok" en caso de éxito, o con un mensaje de error.
     */
    private fun enviarDatosServidor(nombres: String, usuario: String, clave: String) {
        // Mostrar progress dialog
        val progress = SweetAlertDialog(this, SweetAlertDialog.PROGRESS_TYPE)
        progress.titleText = "Registrando..."
        progress.setCancelable(false)
        progress.show()

        // URL del script PHP en tu servidor AWS (ajusta si es distinto)
        val url = "http://23.22.68.222/insert_user.php"

        // Deshabilitar botón para evitar envíos múltiples
        btn_reg.isEnabled = false

        val queue = Volley.newRequestQueue(this)
        val postRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener { response ->
                try {
                    progress.dismissWithAnimation()
                    btn_reg.isEnabled = true

                    // Ajusta la comprobación según lo que devuelva tu PHP (texto simple o JSON)
                    if (response.contains("success", ignoreCase = true) ||
                        response.contains("insertado", ignoreCase = true) ||
                        response.contains("ok", ignoreCase = true)
                    ) {
                        SweetAlertDialog(this, SweetAlertDialog.SUCCESS_TYPE)
                            .setTitleText("Registro completo")
                            .setContentText("Usuario guardado correctamente.")
                            .setConfirmText("Aceptar")
                            .setConfirmClickListener { d ->
                                d.dismissWithAnimation()
                                // Ir al listado y cerrar registro
                                val listado = Intent(this, Listado::class.java)
                                startActivity(listado)
                                finish()
                            }
                            .show()
                    } else {
                        // Mostrar respuesta del servidor para facilitar debug con SweetAlert
                        SweetAlertDialog(this, SweetAlertDialog.ERROR_TYPE)
                            .setTitleText("Error")
                            .setContentText("Respuesta del servidor: $response")
                            .setConfirmText("Aceptar")
                            .setConfirmClickListener { d -> d.dismissWithAnimation() }
                            .show()
                    }
                } catch (ex: Exception) {
                    // Cualquier excepción durante el manejo de la respuesta
                    progress.dismissWithAnimation()
                    btn_reg.isEnabled = true
                    SweetAlertDialog(this, SweetAlertDialog.ERROR_TYPE)
                        .setTitleText("Error")
                        .setContentText("Ocurrió un error procesando la respuesta: ${ex.message}")
                        .setConfirmText("Aceptar")
                        .setConfirmClickListener { d -> d.dismissWithAnimation() }
                        .show()
                }
            },
            Response.ErrorListener { error ->
                // Error de red / volley
                progress.dismissWithAnimation()
                btn_reg.isEnabled = true
                SweetAlertDialog(this, SweetAlertDialog.ERROR_TYPE)
                    .setTitleText("Error de red")
                    .setContentText("No se pudo conectar al servidor: ${error.message ?: "sin detalles"}")
                    .setConfirmText("Aceptar")
                    .setConfirmClickListener { d -> d.dismissWithAnimation() }
                    .show()
            }) {

            override fun getBodyContentType(): String {
                return "application/x-www-form-urlencoded; charset=UTF-8"
            }

            @Throws(AuthFailureError::class)
            override fun getParams(): Map<String, String> {
                val params = HashMap<String, String>()
                // Las claves deben coincidir con lo que espera tu script PHP
                params["nombres"] = nombres
                params["usuario"] = usuario
                params["clave"] = clave
                return params
            }
        }

        // Aumentar timeout en caso de servidor lento
        postRequest.retryPolicy = DefaultRetryPolicy(
            10_000, // 10s
            DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
            DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        )

        try {
            queue.add(postRequest)
        } catch (e: Exception) {
            // Error al agregar a la cola (muy raro), mostrar SweetAlert
            progress.dismissWithAnimation()
            btn_reg.isEnabled = true
            SweetAlertDialog(this, SweetAlertDialog.ERROR_TYPE)
                .setTitleText("Error interno")
                .setContentText("No se pudo iniciar la petición: ${e.message}")
                .setConfirmText("Aceptar")
                .setConfirmClickListener { d -> d.dismissWithAnimation() }
                .show()
        }
    }
}