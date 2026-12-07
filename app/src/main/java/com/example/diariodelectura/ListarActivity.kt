package com.example.diariodelectura

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ListarActivity : AppCompatActivity() {

    private lateinit var autenticacion: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        autenticacion = FirebaseAuth.getInstance()

        if (autenticacion.currentUser == null) {
            volverAlLogin()
            return
        }

        setContentView(R.layout.activity_listar)

        val txtUsuarioActual =
            findViewById<TextView>(R.id.txtUsuarioActual)

        val correo =
            autenticacion.currentUser?.email
                ?: getString(R.string.usuario_sin_correo)

        txtUsuarioActual.text =
            getString(R.string.usuario_con_correo, correo)

        cargarLibrosFirestore()

        val btnPerfil = findViewById<Button>(R.id.btnPerfil)

        btnPerfil.setOnClickListener {
            startActivity(
                Intent(this, PerfilActivity::class.java)
            )
        }

        val btnCerrarSesion =
            findViewById<Button>(R.id.btnCerrarSesion)

        btnCerrarSesion.setOnClickListener {
            autenticacion.signOut()
            volverAlLogin()
        }

        val btnResumenes =
            findViewById<Button>(R.id.btnResumenes)

        btnResumenes.setOnClickListener {
            startActivity(
                Intent(this, DetalleActivity::class.java)
            )
        }

        val btnAgregarLibro =
            findViewById<Button>(R.id.btnAgregarLibro)

        btnAgregarLibro.setOnClickListener {
            startActivity(
                Intent(this, NuevoLibroActivity::class.java)
            )
        }

        val btnBuscar =
            findViewById<Button>(R.id.btnBuscar)

        btnBuscar.setOnClickListener {
            startActivity(
                Intent(this, BuscarActivity::class.java)
            )
        }

        val btnIA =
            findViewById<Button>(R.id.btnIA)

        btnIA.setOnClickListener {
            startActivity(
                Intent(this, IaActivity::class.java)
            )
        }
    }

    override fun onResume() {
        super.onResume()
        cargarLibrosFirestore()
    }

    private fun cargarLibrosFirestore() {

        val txtLibros =
            findViewById<TextView>(R.id.txtLibrosFirestore)

        val uid =
            FirebaseAuth.getInstance().currentUser!!.uid

        FirebaseFirestore.getInstance()
            .collection("usuarios")
            .document(uid)
            .collection("libros")
            .orderBy("titulo")
            .get()
            .addOnSuccessListener { documentos ->

                if (documentos.isEmpty) {

                    txtLibros.text =
                        "Todavía no has agregado libros"

                    return@addOnSuccessListener
                }

                val resultado = StringBuilder()

                for (doc in documentos) {

                    val titulo =
                        doc.getString("titulo") ?: ""

                    val autor =
                        doc.getString("autor") ?: ""

                    val capitulos =
                        (doc.getLong("capitulosLeidos")
                            ?: 0L).toInt()

                    resultado.append(
                        "📖 $titulo\n" +
                                "Autor: $autor\n" +
                                "Capítulos leídos: $capitulos\n\n"
                    )
                }

                txtLibros.text = resultado.toString()
            }
    }

    private fun volverAlLogin() {

        val intent =
            Intent(this, MainActivity::class.java)

        intent.flags =
            Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
        finish()
    }
}