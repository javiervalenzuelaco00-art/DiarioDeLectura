package com.example.diariodelectura

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class ListarActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_listar)

        // Botón Resúmenes
        val btnResumenes = findViewById<Button>(R.id.btnResumenes)

        btnResumenes.setOnClickListener {
            val intent = Intent(this, DetalleActivity::class.java)
            startActivity(intent)
        }

        // Botón Buscar (Lupa)
        val btnBuscar = findViewById<Button>(R.id.btnBuscar)
        btnBuscar.setOnClickListener {
            val intent = Intent(this, BuscarActivity::class.java)
            startActivity(intent)

        }
        val btnIA = findViewById<Button>(R.id.btnIA)

        btnIA.setOnClickListener {
            val intent = Intent(this, IaActivity::class.java)
            startActivity(intent)
        }
    }
}