package com.example.diariodelectura

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private lateinit var autenticacion: FirebaseAuth
    private lateinit var edtCorreo: EditText
    private lateinit var edtPassword: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        autenticacion = FirebaseAuth.getInstance()

        if (autenticacion.currentUser != null) {
            abrirLista()
            return
        }

        setContentView(R.layout.activity_main)

        edtCorreo = findViewById(R.id.edtCorreo)
        edtPassword = findViewById(R.id.edtPassword)

        findViewById<Button>(R.id.btnIngresar).setOnClickListener { view ->
            ingresar(view)
        }

        findViewById<Button>(R.id.btnCrearCuenta).setOnClickListener { view ->
            irARegistro(view)
        }
    }

    fun ingresar(view: View) {
        val correo = edtCorreo.text.toString().trim()
        val password = edtPassword.text.toString()

        when {
            correo.isEmpty() -> {
                edtCorreo.error = "Escribe tu correo"
                edtCorreo.requestFocus()
                return
            }

            !Patterns.EMAIL_ADDRESS.matcher(correo).matches() -> {
                edtCorreo.error = "El correo no es válido"
                edtCorreo.requestFocus()
                return
            }

            password.length < 6 -> {
                edtPassword.error = "La contraseña debe tener al menos 6 caracteres"
                edtPassword.requestFocus()
                return
            }
        }

        autenticacion.signInWithEmailAndPassword(correo, password)
            .addOnCompleteListener(this) { tarea ->
                if (tarea.isSuccessful) {
                    Toast.makeText(this, "Sesión iniciada", Toast.LENGTH_SHORT).show()
                    abrirLista()
                } else {
                    Toast.makeText(
                        this,
                        "Correo o contraseña incorrectos",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }

    fun irARegistro(view: View) {
        startActivity(Intent(this, RegistroActivity::class.java))
    }

    private fun abrirLista() {
        val intent = Intent(this, ListarActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}