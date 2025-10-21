package com.example.act_login

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class CRUD_Usuarios : AppCompatActivity() {
    private lateinit var btning: Button
    private lateinit var btnlis: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_crud_usuarios)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        btning = findViewById(R.id.btn_ing)
        btnlis = findViewById(R.id.btn_lis)

        btning.setOnClickListener {
            val registro = Intent(this, RegistroActivity::class.java)
            startActivity(registro)
        }

        btnlis.setOnClickListener {
            val listado = Intent(this, Listado::class.java)
            startActivity(listado)
        }
    }
}