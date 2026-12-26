package com.example.ud08cp00_sqlite.adapter

import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.bumptech.glide.Glide
import com.example.ud08cp00_sqlite.Libro
import com.example.ud08cp00_sqlite.R
import com.example.ud08cp00_sqlite.databinding.ItemLibroBinding

class LibroViewHolder(private val binding: ItemLibroBinding) : ViewHolder(binding.root) {

    fun render(libro: Libro, onClickListener: (Libro) -> Unit) {
        binding.tvTitulo.text = libro.titulo
        binding.tvAutor.text = libro.autor
        binding.tvAnio.text = binding.root.context.getString(R.string.detalle_anio, libro.anio)
        Glide.with(binding.ivPortada.context)
            .load(libro.portada)
            .fitCenter()
            .into(binding.ivPortada)
        binding.root.setOnClickListener {
            onClickListener(libro)
        }
    }
}