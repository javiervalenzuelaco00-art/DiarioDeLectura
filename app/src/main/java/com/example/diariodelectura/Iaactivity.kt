package com.example.diariodelectura

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import android.content.Intent

class IaActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.iaactivity)

        val edtPregunta = findViewById<EditText>(R.id.edtPreguntaIA)
        val btnPreguntar = findViewById<Button>(R.id.btnPreguntarIA)
        val txtRespuesta = findViewById<TextView>(R.id.txtRespuestaIA)
        val btnVolver = findViewById<Button>(R.id.btnVolverIA)

        btnVolver.setOnClickListener {
            val intent = Intent(this, ListarActivity::class.java)
            startActivity(intent)
            finish()
        }

        btnPreguntar.setOnClickListener {

            val consulta = edtPregunta.text.toString().lowercase()

            when {

                consulta.contains("terror") -> {
                    txtRespuesta.text =
                        "La IA recomienda: IT\n\nAutor: Stephen King\nGénero: Terror\nUna novela de terror sobre una entidad que adopta la forma de los peores miedos de sus víctimas."
                }

                consulta.contains("fantasia") ||
                        consulta.contains("fantasía") -> {

                    txtRespuesta.text =
                        "La IA recomienda: Elevación\n\nAutor: Stephen King\nGénero: Fantasía\nUna historia breve sobre un fenómeno inexplicable que cambia la vida de Scott Carey."
                }

                consulta.contains("ciencia") ||
                        consulta.contains("ficcion") ||
                        consulta.contains("ficción") -> {

                    txtRespuesta.text =
                        "La IA recomienda: Diario de Bill\n\nAutor: Alex Hirsch\nGénero: Ciencia Ficción\nUn libro lleno de misterios y secretos ambientados en el universo de Gravity Falls."
                }

                else -> {

                    txtRespuesta.text =
                        "Prueba escribiendo: Terror, Fantasía o Ciencia Ficción."
                }

            }
        }
    }
}