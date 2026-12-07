package com.example.diariodelectura

import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException

class RegistroActivity : AppCompatActivity() {

    private lateinit var autenticacion: FirebaseAuth
    private lateinit var edtNombre: EditText
    private lateinit var edtCorreo: EditText
    private lateinit var edtPassword: EditText
    private lateinit var edtRepetirPassword: EditText
    private lateinit var rdgGenero: RadioGroup
    private lateinit var chkTerminos: CheckBox

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registro)

        autenticacion = FirebaseAuth.getInstance()

        edtNombre = findViewById(R.id.edtNombre)
        edtCorreo = findViewById(R.id.edtCorreo)
        edtPassword = findViewById(R.id.edtPassword)
        edtRepetirPassword = findViewById(R.id.edtRepetirPassword)
        rdgGenero = findViewById(R.id.rdgGenero)
        chkTerminos = findViewById(R.id.chkTerminos)

        findViewById<Button>(R.id.btnRegistrar).setOnClickListener { view ->
            registrar(view)
        }

        findViewById<Button>(R.id.btnVolverLogin).setOnClickListener { view ->
            volverLogin(view)
        }
    }

    fun registrar(view: View) {
        val nombre = edtNombre.text.toString().trim()
        val correo = edtCorreo.text.toString().trim()
        val password = edtPassword.text.toString()
        val repetirPassword = edtRepetirPassword.text.toString()

        when {
            nombre.isEmpty() -> {
                edtNombre.error = "Escribe un nombre de usuario"
                edtNombre.requestFocus()
                return
            }

            correo.isEmpty() -> {
                edtCorreo.error = "Escribe un correo"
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

            password != repetirPassword -> {
                edtRepetirPassword.error = "Las contraseñas no coinciden"
                edtRepetirPassword.requestFocus()
                return
            }

            !chkTerminos.isChecked -> {
                Toast.makeText(
                    this,
                    "Debes aceptar los términos y condiciones",
                    Toast.LENGTH_SHORT
                ).show()
                return
            }
        }

        val selectedId = rdgGenero.checkedRadioButtonId
        val generoSeleccionado = if (selectedId != -1) {
            findViewById<RadioButton>(selectedId).text.toString()
        } else {
            "Sin género"
        }

        autenticacion.createUserWithEmailAndPassword(correo, password)
            .addOnCompleteListener(this) { tarea ->
                if (tarea.isSuccessful) {
                    autenticacion.signOut()
                    Toast.makeText(
                        this,
                        "Registrado: $nombre ($generoSeleccionado)",
                        Toast.LENGTH_LONG
                    ).show()
                    finish()
                } else {
                    if (tarea.exception is FirebaseAuthUserCollisionException) {
                        edtCorreo.error = "Este correo ya tiene una cuenta registrada"
                        edtCorreo.requestFocus()
                    } else {
                        val mensaje = tarea.exception?.localizedMessage
                            ?: "No se pudo crear la cuenta"
                        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
                    }
                }
            }
    }

    fun volverLogin(view: View) {
        finish()
    }
}