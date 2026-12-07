package com.example.diariodelectura

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class LibroAdapter(
    private val libros: List<Libro>
) : RecyclerView.Adapter<LibroAdapter.LibroViewHolder>() {

    class LibroViewHolder(view: View) :
        RecyclerView.ViewHolder(view) {

        val txtTitulo: TextView =
            view.findViewById(R.id.txtTitulo)

        val txtAutor: TextView =
            view.findViewById(R.id.txtAutor)

        val txtCapitulos: TextView =
            view.findViewById(R.id.txtCapitulos)

        val btnMasUno: Button =
            view.findViewById(R.id.btnMasUno)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): LibroViewHolder {

        val view =
            LayoutInflater.from(parent.context)
                .inflate(
                    R.layout.activity_item_libro,
                    parent,
                    false
                )

        return LibroViewHolder(view)
    }

    override fun getItemCount(): Int {
        return libros.size
    }

    override fun onBindViewHolder(
        holder: LibroViewHolder,
        position: Int
    ) {

        val libro = libros[position]

        holder.txtTitulo.text = libro.titulo

        holder.txtAutor.text = libro.autor

        holder.txtCapitulos.text =
            "Capítulos leídos: ${libro.capitulosLeidos}"

        holder.btnMasUno.setOnClickListener {

            libro.capitulosLeidos++

            holder.txtCapitulos.text =
                "Capítulos leídos: ${libro.capitulosLeidos}"
        }

        holder.itemView.setOnClickListener {

            val intent =
                Intent(
                    holder.itemView.context,
                    DetalleLibroActivity::class.java
                )

            intent.putExtra(
                "titulo",
                libro.titulo
            )

            intent.putExtra(
                "autor",
                libro.autor
            )

            intent.putExtra(
                "capitulos",
                libro.capitulosLeidos
            )

            holder.itemView.context
                .startActivity(intent)
        }
    }
}