package com.example.diariodelectura

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class NuevoLibroActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_nuevo_libro)

        val edtTitulo = findViewById<EditText>(R.id.edtTituloLibro)
        val edtAutor = findViewById<EditText>(R.id.edtAutorLibro)
        val edtGenero = findViewById<EditText>(R.id.edtGeneroLibro)
        val edtPaginas = findViewById<EditText>(R.id.edtPaginasTotales)

        val btnGuardar = findViewById<Button>(R.id.btnGuardarLibro)
        val btnCancelar = findViewById<Button>(R.id.btnCancelarLibro)

        btnGuardar.setOnClickListener {

            val titulo = edtTitulo.text.toString().trim()
            val autor = edtAutor.text.toString().trim()
            val genero = edtGenero.text.toString().trim()
            val paginasTexto = edtPaginas.text.toString().trim()

            if (titulo.isEmpty()) {
                edtTitulo.error = "Escribe un título"
                edtTitulo.requestFocus()
                return@setOnClickListener
            }

            if (autor.isEmpty()) {
                edtAutor.error = "Escribe un autor"
                edtAutor.requestFocus()
                return@setOnClickListener
            }

            if (genero.isEmpty()) {
                edtGenero.error = "Escribe el género literario"
                edtGenero.requestFocus()
                return@setOnClickListener
            }

            val paginasTotales = paginasTexto.toIntOrNull()

            if (paginasTotales == null || paginasTotales <= 0) {
                edtPaginas.error =
                    "Escribe un número válido mayor que 0"

                edtPaginas.requestFocus()
                return@setOnClickListener
            }

            val usuario = FirebaseAuth.getInstance().currentUser

            if (usuario == null) {
                Toast.makeText(
                    this,
                    "Debes iniciar sesión",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            btnGuardar.isEnabled = false

            val datos = hashMapOf(
                "titulo" to titulo,
                "autor" to autor,
                "genero" to genero,
                "paginasTotales" to paginasTotales,
                "capitulosLeidos" to 0,
                "comentario" to ""
            )

            FirebaseFirestore.getInstance()
                .collection("usuarios")
                .document(usuario.uid)
                .collection("libros")
                .add(datos)
                .addOnCompleteListener(this) { tarea ->

                    btnGuardar.isEnabled = true

                    if (tarea.isSuccessful) {

                        Toast.makeText(
                            this,
                            "Libro guardado correctamente",
                            Toast.LENGTH_SHORT
                        ).show()

                        finish()

                    } else {

                        Toast.makeText(
                            this,
                            tarea.exception?.message
                                ?: "No se pudo guardar el libro",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
        }

        btnCancelar.setOnClickListener {
            finish()
        }
    }
}