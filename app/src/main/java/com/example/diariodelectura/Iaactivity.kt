package com.example.diariodelectura

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class IaActivity : AppCompatActivity() {

    private lateinit var edtPregunta: EditText
    private lateinit var btnPreguntar: Button
    private lateinit var txtRespuesta: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.iaactivity)

        edtPregunta = findViewById(R.id.edtPreguntaIA)
        btnPreguntar = findViewById(R.id.btnPreguntarIA)
        txtRespuesta = findViewById(R.id.txtRespuestaIA)

        findViewById<Button>(R.id.btnVolverIA)
            .setOnClickListener {
                finish()
            }

        btnPreguntar.setOnClickListener {
            generarRecomendacion()
        }
    }

    private fun generarRecomendacion() {

        val pregunta = edtPregunta.text.toString().trim()

        if (pregunta.isEmpty()) {
            edtPregunta.error = "Escribe qué te gustaría leer"
            edtPregunta.requestFocus()
            return
        }

        btnPreguntar.isEnabled = false
        txtRespuesta.text = getString(R.string.ia_leyendo)

        leerLibros(pregunta)
    }

    private fun leerLibros(pregunta: String) {

        val usuario = FirebaseAuth.getInstance().currentUser

        if (usuario == null) {
            txtRespuesta.text = getString(R.string.ia_sin_sesion)
            btnPreguntar.isEnabled = true
            return
        }

        FirebaseFirestore.getInstance()
            .collection("usuarios")
            .document(usuario.uid)
            .collection("libros")
            .get()
            .addOnSuccessListener { documentos ->

                val lista = StringBuilder()

                for (documento in documentos) {

                    val titulo =
                        documento.getString("titulo") ?: ""

                    val autor =
                        documento.getString("autor") ?: ""

                    val genero =
                        documento.getString("genero") ?: "Sin género"

                    val capitulos =
                        documento.getLong("capitulosLeidos") ?: 0L

                    if (titulo.isNotBlank()) {

                        lista.append(
                            "- Título: $titulo | " +
                                    "Autor: $autor | " +
                                    "Género: $genero | " +
                                    "Capítulos leídos: $capitulos\n"
                        )
                    }
                }

                if (lista.isEmpty()) {

                    txtRespuesta.text =
                        getString(R.string.ia_sin_libros)

                    btnPreguntar.isEnabled = true

                } else {

                    Log.d(
                        "DIARIO_GEMINI",
                        "Libros encontrados: ${documentos.size()}"
                    )

                    pedirRecomendacion(
                        pregunta,
                        lista.toString()
                    )
                }
            }
            .addOnFailureListener { error ->

                txtRespuesta.text =
                    getString(
                        R.string.ia_error,
                        error.message ?: "Error de Firestore"
                    )

                btnPreguntar.isEnabled = true
            }
    }

    private fun pedirRecomendacion(
        pregunta: String,
        lista: String
    ) {

        txtRespuesta.text = getString(R.string.ia_pensando)

        lifecycleScope.launch {

            try {

                val modelo = Firebase.ai(
                    backend = GenerativeBackend.googleAI()
                ).generativeModel(
                    getString(R.string.ia_modelo)
                )

                val instruccion =
                    getString(R.string.ia_instruccion)
                        .replace("MARCADOR_PREGUNTA", pregunta)
                        .replace("MARCADOR_LIBROS", lista)

                Log.d(
                    "DIARIO_GEMINI",
                    "INSTRUCCION ENVIADA:\n$instruccion"
                )

                val respuesta =
                    modelo.generateContent(instruccion)

                txtRespuesta.text =
                    respuesta.text
                        ?: getString(R.string.ia_respuesta_vacia)

            } catch (error: Exception) {

                txtRespuesta.text =
                    getString(
                        R.string.ia_error,
                        error.message ?: "Error desconocido"
                    )

            } finally {

                btnPreguntar.isEnabled = true
            }
        }
    }
}