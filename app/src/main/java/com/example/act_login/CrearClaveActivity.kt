package com.example.act_login

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import cn.pedant.SweetAlert.SweetAlertDialog
import com.android.volley.DefaultRetryPolicy
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class CrearClaveActivity : AppCompatActivity() {

    private lateinit var codigoInput: EditText
    private lateinit var nuevaClaveInput: EditText
    private lateinit var repetirClaveInput: EditText
    private lateinit var btnCambiar: Button

    // Ajusta la base URL según tu servidor
    private val BASE_URL = "http://23.22.68.222"
    private val RESET_PASSWORD_ENDPOINT = "$BASE_URL/reset_password.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_crear_clave)

        codigoInput = findViewById(R.id.codigoInput)
        nuevaClaveInput = findViewById(R.id.nuevaClaveInput)
        repetirClaveInput = findViewById(R.id.repetirClaveInput)
        btnCambiar = findViewById(R.id.btnCambiarClave)

        // Si venimos del paso anterior, podemos mostrar el email y/o el código (si vino en extras para testing)
        val email = intent.getStringExtra("EMAIL_RECUPERACION") ?: ""
        val codigoPrevio = intent.getStringExtra("CODIGO_RECUPERACION") ?: ""
        if (email.isNotEmpty()) {
            // opcional: mostrar en un hint u otro campo; aquí lo dejamos como hint en codigoInput si vino el código
            if (codigoPrevio.isNotEmpty()) {
                codigoInput.setText(codigoPrevio)
            }
        }

        btnCambiar.setOnClickListener {
            val codigo = codigoInput.text.toString().trim()
            val nueva = nuevaClaveInput.text.toString().trim()
            val repetir = repetirClaveInput.text.toString().trim()

            if (codigo.isEmpty() || nueva.isEmpty() || repetir.isEmpty()) {
                SweetAlertDialog(this, SweetAlertDialog.WARNING_TYPE)
                    .setTitleText("Campos incompletos")
                    .setContentText("Por favor, complete todos los campos.")
                    .setConfirmText("Aceptar")
                    .setConfirmClickListener { d -> d.dismissWithAnimation() }
                    .show()
                return@setOnClickListener
            }

            if (nueva != repetir) {
                SweetAlertDialog(this, SweetAlertDialog.ERROR_TYPE)
                    .setTitleText("Error")
                    .setContentText("Las contraseñas no coinciden.")
                    .setConfirmText("Aceptar")
                    .setConfirmClickListener { d -> d.dismissWithAnimation() }
                    .show()
                return@setOnClickListener
            }

            if (email.isEmpty()) {
                SweetAlertDialog(this, SweetAlertDialog.ERROR_TYPE)
                    .setTitleText("Error")
                    .setContentText("No se recibió el email asociado. Vuelve a solicitar el código.")
                    .setConfirmText("Aceptar")
                    .setConfirmClickListener { d -> d.dismissWithAnimation() }
                    .show()
                return@setOnClickListener
            }

            cambiarContrasena(email, codigo, nueva)
        }
    }

    private fun cambiarContrasena(usuario: String, codigo: String, nueva: String) {
        val progress = SweetAlertDialog(this, SweetAlertDialog.PROGRESS_TYPE)
        progress.titleText = "Actualizando contraseña..."
        progress.setCancelable(false)
        progress.show()

        val queue = Volley.newRequestQueue(this)
        val postRequest = object : StringRequest(
            Method.POST,
            RESET_PASSWORD_ENDPOINT,
            Response.Listener<String> { response ->
                progress.dismissWithAnimation()
                try {
                    val json = JSONObject(response)
                    val status = json.optString("status", "")
                    val message = json.optString("message", "")

                    when (status) {
                        "success" -> {
                            SweetAlertDialog(this, SweetAlertDialog.SUCCESS_TYPE)
                                .setTitleText("Listo")
                                .setContentText("Contraseña actualizada correctamente.")
                                .setConfirmText("Aceptar")
                                .setConfirmClickListener { d ->
                                    d.dismissWithAnimation()
                                    // Volver a la pantalla de login o MainActivity según tu flujo
                                    val intent = Intent(this, MainActivity::class.java)
                                    startActivity(intent)
                                    finish()
                                }
                                .show()
                        }
                        "missing", "error" -> {
                            SweetAlertDialog(this, SweetAlertDialog.ERROR_TYPE)
                                .setTitleText("Error")
                                .setContentText(message.ifEmpty { "No se pudo actualizar la contraseña." })
                                .setConfirmText("Aceptar")
                                .setConfirmClickListener { d -> d.dismissWithAnimation() }
                                .show()
                        }
                        else -> {
                            SweetAlertDialog(this, SweetAlertDialog.ERROR_TYPE)
                                .setTitleText("Error")
                                .setContentText("Respuesta inesperada del servidor.")
                                .setConfirmText("Aceptar")
                                .setConfirmClickListener { d -> d.dismissWithAnimation() }
                                .show()
                        }
                    }
                } catch (ex: Exception) {
                    SweetAlertDialog(this, SweetAlertDialog.ERROR_TYPE)
                        .setTitleText("Error")
                        .setContentText("Respuesta inválida del servidor.")
                        .setConfirmText("Aceptar")
                        .setConfirmClickListener { d -> d.dismissWithAnimation() }
                        .show()
                }
            },
            Response.ErrorListener { error ->
                progress.dismissWithAnimation()
                SweetAlertDialog(this, SweetAlertDialog.ERROR_TYPE)
                    .setTitleText("Error de red")
                    .setContentText("No se pudo conectar al servidor: ${error.message ?: "sin detalles"}")
                    .setConfirmText("Aceptar")
                    .setConfirmClickListener { d -> d.dismissWithAnimation() }
                    .show()
            }
        ) {
            override fun getParams(): Map<String, String> {
                val params = HashMap<String, String>()
                params["usuario"] = usuario
                params["codigo"] = codigo
                params["nueva_clave"] = nueva
                return params
            }
        }

        postRequest.retryPolicy = DefaultRetryPolicy(
            15_000,
            DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
            DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        )

        queue.add(postRequest)
    }
}
