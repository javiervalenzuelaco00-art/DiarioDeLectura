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

        val btnGuardar = findViewById<Button>(R.id.btnGuardarLibro)
        val btnCancelar = findViewById<Button>(R.id.btnCancelarLibro)

        btnGuardar.setOnClickListener {

            val titulo = edtTitulo.text.toString().trim()
            val autor = edtAutor.text.toString().trim()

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

            val uid =
                FirebaseAuth.getInstance().currentUser!!.uid

            val datos = hashMapOf(
                "titulo" to titulo,
                "autor" to autor,
                "capitulosLeidos" to 0
            )

            FirebaseFirestore
                .getInstance()
                .collection("usuarios")
                .document(uid)
                .collection("libros")
                .add(datos)
                .addOnCompleteListener(this) { entregado ->

                    if (entregado.isSuccessful) {

                        Toast.makeText(
                            this,
                            "Libro guardado",
                            Toast.LENGTH_SHORT
                        ).show()

                        finish()

                    } else {

                        Toast.makeText(
                            this,
                            entregado.exception?.message ?: "Error desconocido",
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