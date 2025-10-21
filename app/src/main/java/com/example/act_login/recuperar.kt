package com.example.act_login

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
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

class recuperar : AppCompatActivity() {

    private lateinit var emailInput: EditText
    private lateinit var btnRecuperar: Button

    // BASE URL: ajusta si tu servidor está en otra IP / dominio
    private val BASE_URL = "http://23.22.68.222"
    private val REQUEST_RESET_ENDPOINT = "$BASE_URL/request_reset.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_recuperar)

        emailInput = findViewById(R.id.emailInput)
        btnRecuperar = findViewById(R.id.btnRecuperar)

        btnRecuperar.setOnClickListener {
            val email = emailInput.text.toString().trim()

            if (email.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                solicitarCodigoRecuperacion(email)
            } else {
                SweetAlertDialog(this, SweetAlertDialog.WARNING_TYPE)
                    .setTitleText("Email inválido")
                    .setContentText("Ingrese un email válido.")
                    .setConfirmText("Aceptar")
                    .setConfirmClickListener { d -> d.dismissWithAnimation() }
                    .show()
            }
        }
    }

    private fun solicitarCodigoRecuperacion(email: String) {
        val progress = SweetAlertDialog(this, SweetAlertDialog.PROGRESS_TYPE)
        progress.titleText = "Solicitando código..."
        progress.setCancelable(false)
        progress.show()

        val queue = Volley.newRequestQueue(this)
        val postRequest = object : StringRequest(
            Method.POST,
            REQUEST_RESET_ENDPOINT,
            Response.Listener<String> { response ->
                progress.dismissWithAnimation()
                try {
                    val json = JSONObject(response)
                    val status = json.optString("status", "")
                    val message = json.optString("message", "")

                    when (status) {
                        "success" -> {
                            SweetAlertDialog(this, SweetAlertDialog.SUCCESS_TYPE)
                                .setTitleText("Enviado")
                                .setContentText("Se envió un código a tu email. Revísalo e ingrésalo en la siguiente pantalla.")
                                .setConfirmText("Continuar")
                                .setConfirmClickListener { d ->
                                    d.dismissWithAnimation()
                                    // Ir a pantalla para ingresar código y nueva contraseña
                                    val intent = Intent(this, CrearClaveActivity::class.java)
                                    intent.putExtra("EMAIL_RECUPERACION", email)
                                    startActivity(intent)
                                }
                                .show()
                        }
                        "warning" -> {
                            // En el script sugerido, warning puede incluir el código (solo para pruebas)
                            SweetAlertDialog(this, SweetAlertDialog.WARNING_TYPE)
                                .setTitleText("Aviso")
                                .setContentText(message)
                                .setConfirmText("Continuar")
                                .setConfirmClickListener { d ->
                                    d.dismissWithAnimation()
                                    // Si el servidor devolvió el código en el message (modo testing),
                                    // extraerlo y enviarlo a la siguiente pantalla para pruebas:
                                    val intent = Intent(this, CrearClaveActivity::class.java)
                                    intent.putExtra("EMAIL_RECUPERACION", email)
                                    // intentar extraer código numérico del mensaje
                                    val codeMatch = Regex("\\d{4,6}").find(message)
                                    if (codeMatch != null) {
                                        intent.putExtra("CODIGO_RECUPERACION", codeMatch.value)
                                    }
                                    startActivity(intent)
                                }
                                .show()
                        }
                        "missing" -> {
                            SweetAlertDialog(this, SweetAlertDialog.ERROR_TYPE)
                                .setTitleText("Error")
                                .setContentText("Faltan parámetros. Verifica e intenta nuevamente.")
                                .setConfirmText("Aceptar")
                                .setConfirmClickListener { d -> d.dismissWithAnimation() }
                                .show()
                        }
                        else -> {
                            // cualquier otro error
                            SweetAlertDialog(this, SweetAlertDialog.ERROR_TYPE)
                                .setTitleText("Error")
                                .setContentText(message.ifEmpty { "Respuesta inesperada del servidor." })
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
                params["usuario"] = email
                return params
            }
        }

        // Timeout un poco mayor por si el servidor demora en generar/enviar email
        postRequest.retryPolicy = DefaultRetryPolicy(
            15_000,
            DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
            DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        )

        queue.add(postRequest)
    }
}