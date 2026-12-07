package com.example.diariodelectura

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class DetalleLibroActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(
            R.layout.activity_detalle_libro
        )

        val titulo =
            intent.getStringExtra("titulo")

        val autor =
            intent.getStringExtra("autor")

        val capitulos =
            intent.getIntExtra(
                "capitulos",
                0
            )

        findViewById<TextView>(
            R.id.txtTituloDetalle
        ).text = titulo

        findViewById<TextView>(
            R.id.txtAutorDetalle
        ).text = autor

        findViewById<TextView>(
            R.id.txtCapitulosDetalle
        ).text =
            "Capítulos leídos: $capitulos"

        findViewById<Button>(
            R.id.btnVolverDetalle
        ).setOnClickListener {
            finish()
        }
    }
}