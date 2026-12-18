package com.example.diariodelectura

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ListarActivity : AppCompatActivity() {

    private lateinit var autenticacion: FirebaseAuth
    private lateinit var contenedorLibros: LinearLayout

    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        autenticacion = FirebaseAuth.getInstance()

        if (autenticacion.currentUser == null) {
            volverAlLogin()
            return
        }

        setContentView(R.layout.activity_listar)

        contenedorLibros = findViewById(R.id.contenedorLibros)

        val txtUsuarioActual =
            findViewById<TextView>(R.id.txtUsuarioActual)

        val correo =
            autenticacion.currentUser?.email
                ?: getString(R.string.usuario_sin_correo)

        txtUsuarioActual.text =
            getString(R.string.usuario_con_correo, correo)

        findViewById<Button>(R.id.btnPerfil)
            .setOnClickListener {
                startActivity(
                    Intent(this, PerfilActivity::class.java)
                )
            }

        findViewById<Button>(R.id.btnCerrarSesion)
            .setOnClickListener {
                autenticacion.signOut()
                volverAlLogin()
            }

        findViewById<Button>(R.id.btnAgregarLibro)
            .setOnClickListener {
                startActivity(
                    Intent(this, NuevoLibroActivity::class.java)
                )
            }

        findViewById<Button>(R.id.btnBuscar)
            .setOnClickListener {
                startActivity(
                    Intent(this, BuscarActivity::class.java)
                )
            }

        findViewById<Button>(R.id.btnIA)
            .setOnClickListener {
                startActivity(
                    Intent(this, IaActivity::class.java)
                )
            }
    }

    override fun onResume() {
        super.onResume()

        if (autenticacion.currentUser != null) {
            cargarLibrosFirestore()
        }
    }

    private fun cargarLibrosFirestore() {

        val usuario = autenticacion.currentUser ?: return

        contenedorLibros.removeAllViews()

        val cargando = TextView(this).apply {
            text = "Cargando libros..."
            textSize = 16f
            setPadding(12, 16, 12, 16)
        }

        contenedorLibros.addView(cargando)

        db.collection("usuarios")
            .document(usuario.uid)
            .collection("libros")
            .orderBy("titulo")
            .get()
            .addOnSuccessListener { documentos ->

                contenedorLibros.removeAllViews()

                if (documentos.isEmpty) {

                    val vacio = TextView(this).apply {
                        text = "Todavía no has agregado libros"
                        textSize = 16f
                        setPadding(12, 20, 12, 20)
                    }

                    contenedorLibros.addView(vacio)
                    return@addOnSuccessListener
                }

                for (documento in documentos) {

                    val titulo =
                        documento.getString("titulo") ?: ""

                    val autor =
                        documento.getString("autor") ?: ""

                    val genero =
                        documento.getString("genero") ?: "Sin género"

                    val capitulos =
                        (documento.getLong("capitulosLeidos")
                            ?: 0L).toInt()

                    crearFilaLibro(
                        documento.id,
                        titulo,
                        autor,
                        genero,
                        capitulos,
                        usuario.uid
                    )
                }
            }
            .addOnFailureListener { error ->

                contenedorLibros.removeAllViews()

                val txtError = TextView(this).apply {
                    text = "Error al cargar libros: ${error.message}"
                    textSize = 14f
                }

                contenedorLibros.addView(txtError)
            }
    }

    private fun crearFilaLibro(
        id: String,
        titulo: String,
        autor: String,
        genero: String,
        capitulosIniciales: Int,
        uid: String
    ) {

        var capitulos = capitulosIniciales

        val fila = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(12, 16, 12, 16)

            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val informacion = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL

            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        }

        val txtTitulo = TextView(this).apply {
            text = "📖 $titulo"
            textSize = 18f
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        val txtAutor = TextView(this).apply {
            text = "Autor: $autor"
            textSize = 14f
        }

        val txtGenero = TextView(this).apply {
            text = "Género: $genero"
            textSize = 14f
        }

        val txtCapitulos = TextView(this).apply {
            text = "Capítulos leídos: $capitulos"
            textSize = 14f
        }

        informacion.addView(txtTitulo)
        informacion.addView(txtAutor)
        informacion.addView(txtGenero)
        informacion.addView(txtCapitulos)

        val btnMasUno = Button(this).apply {
            text = "+1"
            textSize = 16f
            isAllCaps = false

            layoutParams = LinearLayout.LayoutParams(
                75.dp(),
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        btnMasUno.setOnClickListener {

            btnMasUno.isEnabled = false

            val nuevoValor = capitulos + 1

            db.collection("usuarios")
                .document(uid)
                .collection("libros")
                .document(id)
                .update("capitulosLeidos", nuevoValor)
                .addOnSuccessListener {

                    capitulos = nuevoValor
                    txtCapitulos.text = "Capítulos leídos: $capitulos"

                    btnMasUno.isEnabled = true
                }
                .addOnFailureListener { error ->

                    btnMasUno.isEnabled = true

                    Toast.makeText(
                        this,
                        "No se pudo actualizar: ${error.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
        }

        informacion.setOnClickListener {

            val intent =
                Intent(this, DetalleActivity::class.java)

            intent.putExtra("id", id)

            startActivity(intent)
        }

        fila.addView(informacion)
        fila.addView(btnMasUno)

        contenedorLibros.addView(fila)
    }

    private fun Int.dp(): Int {
        return (this * resources.displayMetrics.density).toInt()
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