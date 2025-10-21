package com.example.act_login

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import cn.pedant.SweetAlert.SweetAlertDialog
import com.android.volley.DefaultRetryPolicy
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class EditarUsuarioActivity : AppCompatActivity() {

    private lateinit var etNombres: EditText
    private lateinit var etUsuario: EditText
    private lateinit var btnActualizar: Button
    private lateinit var btnEliminar: Button

    private val BASE_URL = "http://23.22.68.222" // Ajusta según tu servidor
    private val UPDATE_ENDPOINT = "$BASE_URL/update_user.php"
    private val DELETE_ENDPOINT = "$BASE_URL/delete_user.php"

    private var idUsuario: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_editar_usuario)

        etNombres = findViewById(R.id.etNombres)
        etUsuario = findViewById(R.id.etUsuario)
        btnActualizar = findViewById(R.id.btnActualizar)
        btnEliminar = findViewById(R.id.btnEliminar)

        // recibir extras
        idUsuario = intent.getStringExtra("id") ?: ""
        val nombres = intent.getStringExtra("nombres") ?: ""
        val usuario = intent.getStringExtra("usuario") ?: ""

        etNombres.setText(nombres)
        etUsuario.setText(usuario)

        btnActualizar.setOnClickListener {
            val newNombres = etNombres.text.toString().trim()
            val newUsuario = etUsuario.text.toString().trim()
            if (newNombres.isEmpty() || newUsuario.isEmpty()) {
                SweetAlertDialog(this, SweetAlertDialog.WARNING_TYPE)
                    .setTitleText("Campos incompletos")
                    .setContentText("Complete todos los campos")
                    .setConfirmText("Aceptar")
                    .setConfirmClickListener { d -> d.dismissWithAnimation() }
                    .show()
                return@setOnClickListener
            }
            actualizarUsuario(idUsuario, newNombres, newUsuario)
        }

        btnEliminar.setOnClickListener {
            SweetAlertDialog(this, SweetAlertDialog.WARNING_TYPE)
                .setTitleText("¿Eliminar usuario?")
                .setContentText("Esta acción no se puede deshacer")
                .setConfirmText("Eliminar")
                .setCancelText("Cancelar")
                .setConfirmClickListener { d ->
                    d.dismissWithAnimation()
                    eliminarUsuario(idUsuario)
                }
                .show()
        }
    }

    private fun actualizarUsuario(id: String, nombres: String, usuario: String) {
        val progress = SweetAlertDialog(this, SweetAlertDialog.PROGRESS_TYPE)
        progress.titleText = "Actualizando..."
        progress.setCancelable(false)
        progress.show()

        val queue = Volley.newRequestQueue(this)
        val req = object : StringRequest(
            Method.POST,
            UPDATE_ENDPOINT,
            Response.Listener<String> { response ->
                progress.dismissWithAnimation()
                try {
                    val json = JSONObject(response)
                    val status = json.optString("status")
                    val message = json.optString("message")
                    if (status == "success") {
                        SweetAlertDialog(this, SweetAlertDialog.SUCCESS_TYPE)
                            .setTitleText("Actualizado")
                            .setContentText("Usuario actualizado correctamente")
                            .setConfirmText("Aceptar")
                            .setConfirmClickListener { d ->
                                d.dismissWithAnimation()
                                // volver al listado
                                val intent = Intent(this, Listado::class.java)
                                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                                startActivity(intent)
                                finish()
                            }
                            .show()
                    } else {
                        SweetAlertDialog(this, SweetAlertDialog.ERROR_TYPE)
                            .setTitleText("Error")
                            .setContentText(message.ifEmpty { "No se pudo actualizar" })
                            .setConfirmText("Aceptar")
                            .setConfirmClickListener { d -> d.dismissWithAnimation() }
                            .show()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            },
            Response.ErrorListener { error ->
                progress.dismissWithAnimation()
                SweetAlertDialog(this, SweetAlertDialog.ERROR_TYPE)
                    .setTitleText("Error de red")
                    .setContentText(error.message ?: "Sin detalles")
                    .setConfirmText("Aceptar")
                    .setConfirmClickListener { d -> d.dismissWithAnimation() }
                    .show()
            }
        ) {
            override fun getParams(): Map<String, String> {
                val p = HashMap<String, String>()
                p["id"] = id
                p["nombres"] = nombres
                p["usuario"] = usuario
                return p
            }
        }

        req.retryPolicy = DefaultRetryPolicy(15000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT)
        queue.add(req)
    }

    private fun eliminarUsuario(id: String) {
        val progress = SweetAlertDialog(this, SweetAlertDialog.PROGRESS_TYPE)
        progress.titleText = "Eliminando..."
        progress.setCancelable(false)
        progress.show()

        val queue = Volley.newRequestQueue(this)
        val req = object : StringRequest(
            Method.POST,
            DELETE_ENDPOINT,
            Response.Listener<String> { response ->
                progress.dismissWithAnimation()
                try {
                    val json = JSONObject(response)
                    val status = json.optString("status")
                    val message = json.optString("message")
                    if (status == "success") {
                        SweetAlertDialog(this, SweetAlertDialog.SUCCESS_TYPE)
                            .setTitleText("Eliminado")
                            .setContentText("Usuario eliminado correctamente")
                            .setConfirmText("Aceptar")
                            .setConfirmClickListener { d ->
                                d.dismissWithAnimation()
                                val intent = Intent(this, Listado::class.java)
                                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                                startActivity(intent)
                                finish()
                            }
                            .show()
                    } else {
                        SweetAlertDialog(this, SweetAlertDialog.ERROR_TYPE)
                            .setTitleText("Error")
                            .setContentText(message.ifEmpty { "No se pudo eliminar" })
                            .setConfirmText("Aceptar")
                            .setConfirmClickListener { d -> d.dismissWithAnimation() }
                            .show()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            },
            Response.ErrorListener { error ->
                progress.dismissWithAnimation()
                SweetAlertDialog(this, SweetAlertDialog.ERROR_TYPE)
                    .setTitleText("Error de red")
                    .setContentText(error.message ?: "Sin detalles")
                    .setConfirmText("Aceptar")
                    .setConfirmClickListener { d -> d.dismissWithAnimation() }
                    .show()
            }
        ) {
            override fun getParams(): Map<String, String> {
                val p = HashMap<String, String>()
                p["id"] = id
                return p
            }
        }

        req.retryPolicy = DefaultRetryPolicy(15000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT)
        queue.add(req)
    }
}