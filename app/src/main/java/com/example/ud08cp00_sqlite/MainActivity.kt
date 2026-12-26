package com.example.ud08cp00_sqlite

import android.app.AlertDialog
import android.os.Bundle
import android.widget.SearchView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ud08cp00_sqlite.adapter.LibroAdapter
import com.example.ud08cp00_sqlite.databinding.ActivityMainBinding
import java.util.Locale
import com.example.ud08cp00_sqlite.dao.LibroDAO
import android.content.Intent
import android.view.ContextMenu
import android.view.MenuItem
import android.view.MotionEvent
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    // Todos los libros en memoria
    private val listaCompleta: MutableList<Libro> = mutableListOf()

    // Solo los que se ven en pantalla
    private val listaLibros: MutableList<Libro> = mutableListOf()
    private lateinit var adapter: LibroAdapter
    private lateinit var layoutManager: LinearLayoutManager
    private lateinit var miDAO: LibroDAO
    private var positionLongClicked: Int = -1
    private val editLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val data = result.data
            val nuevoTitulo = data?.getStringExtra("titulo")
            val position = data?.getIntExtra("posicionNuevoTitulo", -1) ?: -1
            if (!nuevoTitulo.isNullOrEmpty() && position in listaLibros.indices) {
                val libroActual = listaLibros[position]
                val libroEditado = libroActual.copy(titulo = nuevoTitulo)
                listaLibros[position] = libroEditado
                val posicionCompleta = listaCompleta.indexOfFirst { it.id == libroActual.id }
                if (posicionCompleta != -1) {
                    listaCompleta[posicionCompleta] = libroEditado
                }
                adapter.submitList(listaLibros.toList())
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        miDAO = LibroDAO()
        listaCompleta.addAll(miDAO.cargarLista(this))
        listaLibros.addAll(listaCompleta)

        layoutManager = LinearLayoutManager(this)
        binding.rvLibros.layoutManager = layoutManager
        adapter = LibroAdapter { libro -> onItemSelected(libro) }
        binding.rvLibros.adapter = adapter
        adapter.submitList(listaLibros.toList())

        setupSearchView()
        setupSwipeRefresh()
        setupContextMenu()

    }

    private fun setupSearchView() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                filterList(newText)
                return true
            }
        })
    }

    private fun filterList(query: String?) {
        if (query == null) return
        val busqueda = query.trim().lowercase(Locale.getDefault())

        val filteredList = if (busqueda.isNotEmpty()) {
            listaCompleta.filter {
                it.titulo.lowercase(Locale.getDefault()).contains(busqueda) || it.autor.lowercase(
                    Locale.getDefault()
                ).contains(busqueda)
            }
        } else {
            listaCompleta
        }

        if (filteredList.isEmpty() && busqueda.isNotEmpty()) {
            Toast.makeText(this, getString(R.string.no_existe_libro), Toast.LENGTH_SHORT).show()
        }

        listaLibros.clear()
        listaLibros.addAll(filteredList)
        adapter.submitList(listaLibros.toList())
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setColorSchemeResources(
            android.R.color.holo_red_dark,
            android.R.color.holo_green_dark,
            android.R.color.holo_blue_dark
        )
        binding.swipeRefresh.setOnRefreshListener {
            listaCompleta.clear()
            listaCompleta.addAll(miDAO.cargarLista(this))
            filterList(binding.searchView.query.toString())
            binding.swipeRefresh.isRefreshing = false
        }
    }

    private fun setupContextMenu() {
        binding.rvLibros.addOnItemTouchListener(object : RecyclerView.SimpleOnItemTouchListener() {
            override fun onInterceptTouchEvent(rv: RecyclerView, e: MotionEvent): Boolean {
                if (e.action == MotionEvent.ACTION_DOWN) {
                    val child = rv.findChildViewUnder(e.x, e.y)
                    if (child != null) {
                        child.setOnLongClickListener {
                            val position = rv.getChildAdapterPosition(child)
                            if (position == RecyclerView.NO_POSITION) {
                                return@setOnLongClickListener false
                            }
                            positionLongClicked = position
                            registerForContextMenu(child)
                            openContextMenu(child)
                            unregisterForContextMenu(child)
                            true
                        }
                    }
                }
                return false
            }
        })
    }

    override fun onCreateContextMenu(
        menu: ContextMenu,
        v: View,
        menuInfo: ContextMenu.ContextMenuInfo?
    ) {
        super.onCreateContextMenu(menu, v, menuInfo)
        menuInflater.inflate(R.menu.menu_ej01, menu)
        if (positionLongClicked in listaLibros.indices) {
            menu.setHeaderTitle(listaLibros[positionLongClicked].titulo)
        }
    }

    private fun onItemSelected(libro: Libro) {
        val intent = Intent(this, DetalleActivity::class.java)
        intent.putExtra("libro", libro)
        startActivity(intent)
    }

    override fun onContextItemSelected(item: MenuItem): Boolean {
        if (positionLongClicked == -1 || positionLongClicked !in listaLibros.indices)
            return super.onContextItemSelected(item)

        val position = positionLongClicked

        return when (item.itemId) {
            R.id.action_delete -> {
                confirmarEliminarLibro(position)
                true
            }

            R.id.action_edit -> {
                editarLibro(position)
                true
            }

            else -> super.onContextItemSelected(item)
        }
    }

    private fun confirmarEliminarLibro(position: Int) {
        if (position !in listaLibros.indices) return
        val libro = listaLibros[position]
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.eliminar_libro, libro.titulo))
            .setMessage(getString(R.string.confirmar_eliminar_libro, libro.titulo))
            .setPositiveButton(getString(R.string.aceptar)) { _, _ ->
                eliminarLibro(libro)
            }
            .setNegativeButton(getString(R.string.cerrar), null)
            .create()
            .show()
    }

    private fun eliminarLibro(libro: Libro) {
        listaCompleta.remove(libro)
        listaLibros.remove(libro)
        adapter.submitList(listaLibros.toList())
        Snackbar.make(
            binding.root,
            getString(R.string.libro_eliminado, libro.titulo),
            Snackbar.LENGTH_LONG
        ).show()
    }

    private fun editarLibro(position: Int) {
        if (position !in listaLibros.indices) return
        val libro = listaLibros[position]
        val intent = Intent(this, EditActivity::class.java)
        intent.putExtra("titulo", libro.titulo)
        intent.putExtra("posicion", position)
        intent.putExtra("portada", libro.portada)
        editLauncher.launch(intent)
    }
}