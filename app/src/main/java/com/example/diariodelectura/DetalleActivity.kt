package com.example.diariodelectura

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class DetalleActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()

    private lateinit var edtCapitulosLeidos: EditText
    private lateinit var edtComentarioLibro: EditText

    private lateinit var btnGuardarCambios: Button
    private lateinit var btnEliminarLibro: Button

    private var idLibro: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_detalle)

        idLibro = intent.getStringExtra("id") ?: ""

        edtCapitulosLeidos = findViewById(R.id.edtCapitulosLeidos)
        edtComentarioLibro = findViewById(R.id.edtComentarioLibro)

        btnGuardarCambios = findViewById(R.id.btnGuardarCambios)
        btnEliminarLibro = findViewById(R.id.btnEliminarLibro)

        findViewById<Button>(R.id.btnVolver)
            .setOnClickListener {
                finish()
            }

        if (idLibro.isEmpty()) {
            Toast.makeText(
                this,
                "No se encontró el libro seleccionado",
                Toast.LENGTH_LONG
            ).show()

            finish()
            return
        }

        cargarDetalleLibro()

        btnGuardarCambios.setOnClickListener {
            guardarCambios()
        }

        btnEliminarLibro.setOnClickListener {
            confirmarEliminacion()
        }
    }

    private fun referenciaLibro() =
        db.collection("usuarios")
            .document(FirebaseAuth.getInstance().currentUser!!.uid)
            .collection("libros")
            .document(idLibro)

    private fun cargarDetalleLibro() {

        referenciaLibro()
            .get()
            .addOnSuccessListener { documento ->

                if (!documento.exists()) {
                    Toast.makeText(
                        this,
                        "El libro ya no existe",
                        Toast.LENGTH_SHORT
                    ).show()

                    finish()
                    return@addOnSuccessListener
                }

                val titulo = documento.getString("titulo") ?: ""
                val autor = documento.getString("autor") ?: ""
                val genero = documento.getString("genero") ?: "Sin género"

                val capitulos =
                    documento.getLong("capitulosLeidos") ?: 0L

                val paginasTotales =
                    documento.getLong("paginasTotales")

                val comentario =
                    documento.getString("comentario") ?: ""

                findViewById<TextView>(R.id.txtTituloDetalle)
                    .text = titulo

                findViewById<TextView>(R.id.txtAutorDetalle)
                    .text = "Autor: $autor"

                findViewById<TextView>(R.id.txtGeneroDetalle)
                    .text = "Género: $genero"

                findViewById<TextView>(R.id.txtCapitulosDetalle)
                    .text = "Capítulos leídos: $capitulos"

                findViewById<TextView>(R.id.txtPaginasTotales)
                    .text = paginasTotales?.toString() ?: "Sin registrar"

                edtCapitulosLeidos.setText(capitulos.toString())
                edtComentarioLibro.setText(comentario)
            }
            .addOnFailureListener { error ->

                Toast.makeText(
                    this,
                    error.message ?: "Error al cargar el libro",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun guardarCambios() {

        val capitulos =
            edtCapitulosLeidos.text.toString().toIntOrNull()

        val comentario =
            edtComentarioLibro.text.toString().trim()

        if (capitulos == null || capitulos < 0) {
            edtCapitulosLeidos.error =
                "Escribe una cantidad válida"

            edtCapitulosLeidos.requestFocus()
            return
        }

        btnGuardarCambios.isEnabled = false

        referenciaLibro()
            .update(
                mapOf(
                    "capitulosLeidos" to capitulos,
                    "comentario" to comentario
                )
            )
            .addOnCompleteListener { tarea ->

                btnGuardarCambios.isEnabled = true

                if (tarea.isSuccessful) {

                    Toast.makeText(
                        this,
                        "Cambios guardados correctamente",
                        Toast.LENGTH_SHORT
                    ).show()

                    findViewById<TextView>(R.id.txtCapitulosDetalle)
                        .text = "Capítulos leídos: $capitulos"

                } else {

                    Toast.makeText(
                        this,
                        tarea.exception?.message
                            ?: "No se pudieron guardar los cambios",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }

    private fun confirmarEliminacion() {

        AlertDialog.Builder(this)
            .setTitle("Eliminar libro")
            .setMessage(
                "¿Estás seguro de que quieres eliminar este libro?"
            )
            .setPositiveButton("Eliminar") { _, _ ->
                eliminarLibro()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun eliminarLibro() {

        btnEliminarLibro.isEnabled = false

        referenciaLibro()
            .delete()
            .addOnCompleteListener { tarea ->

                if (tarea.isSuccessful) {

                    Toast.makeText(
                        this,
                        "Libro eliminado correctamente",
                        Toast.LENGTH_SHORT
                    ).show()

                    finish()

                } else {

                    btnEliminarLibro.isEnabled = true

                    Toast.makeText(
                        this,
                        tarea.exception?.message
                            ?: "No se pudo eliminar el libro",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }
}