package com.example.ud08cp00_sqlite.dao

import android.provider.BaseColumns

object LibroContract {
    const val NOMBRE_BD = "dblibros"
    const val VERSION = 1

    object Entrada : BaseColumns {
        const val TABLA = "libros"
        const val ID = "id"
        const val PORTADA = "portada"
        const val TITULO = "titulo"
        const val AUTOR = "autor"
        const val ANIO = "anio"
        const val GENERO = "genero"
        const val ISBN = "isbn"
        const val SINOPSIS = "sinopsis"
    }
}