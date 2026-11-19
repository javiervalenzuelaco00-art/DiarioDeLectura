package com.example.diariodelectura

import android.os.Bundle
import android.widget.Button
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class IaActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.iaactivity)

        val radioGroup = findViewById<RadioGroup>(R.id.rdgGeneroIA)
        val btnPregunta = findViewById<Button>(R.id.btnPreguntarIA)
        val txtRespuesta = findViewById<TextView>(R.id.txtRespuestaIA)

        btnPregunta.setOnClickListener {

            when (radioGroup.checkedRadioButtonId) {

                R.id.rdbCienciaFiccion -> {
                    txtRespuesta.text =
                        "Recomendación IA: Diario de Bill.\n\nAutor: Alex Hirsch.\nGénero: Ciencia Ficción.\nUna obra llena de misterios, criaturas extrañas y secretos que expanden el universo de Gravity Falls."
                }

                R.id.rdbFantasia -> {
                    txtRespuesta.text =
                        "Recomendación IA: Elevación.\n\nAutor: Stephen King.\nGénero: Fantasía.\nScott Carey experimenta un fenómeno inexplicable que cambiará su vida y su forma de ver el mundo."
                }

                R.id.rdbTerror -> {
                    txtRespuesta.text =
                        "Recomendación IA: IT.\n\nAutor: Stephen King.\nGénero: Terror.\nUn grupo de amigos debe enfrentarse a una entidad maligna que adopta la forma de los peores miedos de sus víctimas."
                }

                else -> {
                    txtRespuesta.text =
                        "Selecciona un género para obtener una recomendación."
                }
            }
        }
    }
}