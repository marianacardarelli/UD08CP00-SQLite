package com.example.ud08cp00_sqlite

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.ud08cp00_sqlite.databinding.ActivityDetalleBinding

class DetalleActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetalleBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDetalleBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Recogemos el libro que nos envía MainActivity
        val libro = intent.getSerializableExtra("libro", Libro::class.java) ?: return

        // Mostramos sus datos
        binding.tvTitulo.text = libro.titulo
        binding.ivPortada.setImageResource(libro.portada)
        binding.tvSinopsis.text = libro.sinopsis
        binding.tvAnio.text = getString(R.string.detalle_anio, libro.anio)
        binding.tvGenero.text = libro.genero
        binding.tvAutor.text = getString(R.string.detalle_autor, libro.autor)
    }
}