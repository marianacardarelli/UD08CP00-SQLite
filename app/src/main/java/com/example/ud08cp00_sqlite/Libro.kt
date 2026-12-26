package com.example.ud08cp00_sqlite

import java.io.Serializable


data class Libro(
    val id: Long,
    val portada: Int,
    val titulo: String,
    val autor: String,
    val anio: Int,
    val genero: String,
    val isbn: String,
    val sinopsis: String
): Serializable