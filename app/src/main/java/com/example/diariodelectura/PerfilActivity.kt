package com.example.diariodelectura

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class PerfilActivity : AppCompatActivity() {

    private lateinit var autenticacion: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        autenticacion = FirebaseAuth.getInstance()

        if (autenticacion.currentUser == null) {
            volverAlLogin()
            return
        }

        setContentView(R.layout.activity_perfil)

        val txtCorreo =
            findViewById<TextView>(R.id.txtCorreoPerfil)

        txtCorreo.text =
            autenticacion.currentUser?.email
                ?: getString(R.string.usuario_sin_correo)

        findViewById<Button>(R.id.btnVolverListaPerfil)
            .setOnClickListener {
                finish()
            }

        findViewById<Button>(R.id.btnCerrarSesionPerfil)
            .setOnClickListener {
                autenticacion.signOut()
                volverAlLogin()
            }
    }

    private fun volverAlLogin() {
        val intent = Intent(this, MainActivity::class.java)

        intent.flags =
            Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
        finish()
    }
}