package com.example.ud08cp00_sqlite

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.ud08cp00_sqlite.databinding.ActivityEditBinding

class EditActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEditBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityEditBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Recogemos los datos que nos envía MainActivity
        val titulo = intent.getStringExtra("titulo") ?: ""
        val posicion = intent.getIntExtra("posicion", -1)
        val portada = intent.getIntExtra("portada", 0)

        binding.ivPortada.setImageResource(portada)
        binding.etTitulo.hint = titulo

        binding.btnCambiar.setOnClickListener {
            val nuevoTitulo = binding.etTitulo.text.toString().trim()
            if (nuevoTitulo.isEmpty()) {
                Toast.makeText(this, getString(R.string.titulo_vacio), Toast.LENGTH_SHORT).show()
            } else {
                // Devolvemos el título nuevo y la posición del libro
                val resultado = Intent()
                resultado.putExtra("titulo", nuevoTitulo)
                resultado.putExtra("posicionNuevoTitulo", posicion)
                setResult(RESULT_OK, resultado)
                finish()
            }
        }

        binding.btnCancelar.setOnClickListener {
            finish()
        }
    }
}