package com.example.diariodelectura

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import android.widget.SearchView
import android.content.Intent
import android.widget.Button

class BuscarActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_buscar)

        val searchLibro = findViewById<SearchView>(R.id.searchLibro)
        val cardElevacion = findViewById<CardView>(R.id.cardElevacion)
        val txtResultado = findViewById<TextView>(R.id.txtResultado)
        val btnVolver = findViewById<Button>(R.id.btnVolverLista)

        btnVolver.setOnClickListener {
            val intent = Intent(this, ListarActivity::class.java)
            startActivity(intent)
            finish()
        }

        searchLibro.setOnQueryTextListener(object : SearchView.OnQueryTextListener {

            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {

                if (newText.equals("elevacion", true)) {

                    cardElevacion.visibility = View.VISIBLE
                    txtResultado.visibility = View.VISIBLE

                } else {

                    cardElevacion.visibility = View.GONE
                    txtResultado.visibility = View.GONE

                }

                return true
            }
        })
    }
}
