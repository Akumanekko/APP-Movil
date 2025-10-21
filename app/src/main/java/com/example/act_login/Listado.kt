package com.example.act_login

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONArray

data class Usuario(val id: String, val nombres: String, val usuario: String)

lateinit var list: ListView
lateinit var dato: RequestQueue

class Listado : AppCompatActivity() {

    private val BASE_URL = "http://23.22.68.222" // Ajusta si cambia
    private val CONSULTA_ENDPOINT = "$BASE_URL/consulta.php"

    private val listaUsuarios = ArrayList<Usuario>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_listado)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
        }

        list = findViewById(R.id.lista)
        dato = Volley.newRequestQueue(this)
        cargaLista()

        // Click en item -> abrir pantalla de edición
        list.setOnItemClickListener { parent, view, position, id ->
            val usuario = listaUsuarios[position]
            val intent = Intent(this@Listado, EditarUsuarioActivity::class.java)
            intent.putExtra("id", usuario.id)
            intent.putExtra("nombres", usuario.nombres)
            intent.putExtra("usuario", usuario.usuario)
            startActivity(intent)
        }
    }

    private fun cargaLista() {
        listaUsuarios.clear()
        val listaMostrar = ArrayList<String>()

        val request = StringRequest(
            Request.Method.GET,
            CONSULTA_ENDPOINT,
            Response.Listener { response ->
                try {
                    val json = JSONArray(response)
                    for (i in 0 until json.length()) {
                        val obj = json.getJSONObject(i)
                        val id = obj.optString("id", obj.optString("ID", "")) // intenta diferentes nombres de columna
                        val nombres = obj.optString("nombres", "")
                        val usuarioStr = obj.optString("usuario", "")
                        listaUsuarios.add(Usuario(id, nombres, usuarioStr))
                        listaMostrar.add("$nombres  <$usuarioStr>")
                    }
                    val adapter = ArrayAdapter(
                        this,
                        android.R.layout.simple_list_item_1,
                        listaMostrar
                    )
                    list.adapter = adapter
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            },
            Response.ErrorListener { error ->
                error.printStackTrace()
            }
        )
        // usar la cola local
        dato.add(request)
    }
}