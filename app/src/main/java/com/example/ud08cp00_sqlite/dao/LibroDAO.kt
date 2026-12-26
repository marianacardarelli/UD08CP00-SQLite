package com.example.ud08cp00_sqlite.dao

import com.example.ud08cp00_sqlite.Libro
import android.content.Context
import com.example.ud08cp00_sqlite.dao.LibroContract.Entrada

class LibroDAO {

    fun cargarLista(context: Context): MutableList<Libro> {

        val db = DBOpenHelper.getInstance(context).readableDatabase

        val columnas = arrayOf(

            Entrada.ID, Entrada.PORTADA, Entrada.TITULO, Entrada.AUTOR,

            Entrada.ANIO, Entrada.GENERO, Entrada.ISBN, Entrada.SINOPSIS

        )

        val res = mutableListOf<Libro>()

        db.query(

            Entrada.TABLA, columnas, null, null, null, null, Entrada.ID + " ASC"

        ).use { c ->

            while (c.moveToNext()) {

                res.add(

                    Libro(

                        id = c.getLong(0),

                        portada = c.getInt(1),

                        titulo = c.getString(2),

                        autor = c.getString(3),

                        anio = c.getInt(4),

                        genero = c.getString(5),

                        isbn = c.getString(6),

                        sinopsis = c.getString(7)

                    )

                )

            }

        }

        return res

    }
}
