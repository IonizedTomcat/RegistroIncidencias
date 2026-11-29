package com.example.incidencias.datos

import android.content.Context
import com.example.incidencias.dominio.Incidencia

/**
 * Guarda la lista de incidencias en SharedPreferences como un texto JSON.
 * Es la única parte de los datos que toca Android; la lógica de
 * serialización vive en [SerializadorIncidencias] (pura y testeable).
 */
class RepositorioIncidencias(contexto: Context) {

    private val prefs = contexto.applicationContext
        .getSharedPreferences(NOMBRE_ARCHIVO, Context.MODE_PRIVATE)

    fun cargar(): List<Incidencia> =
        SerializadorIncidencias.desdeJson(prefs.getString(CLAVE_LISTA, null))

    fun guardar(lista: List<Incidencia>) {
        prefs.edit()
            .putString(CLAVE_LISTA, SerializadorIncidencias.aJson(lista))
            .apply()
    }

    fun vaciar() {
        prefs.edit().remove(CLAVE_LISTA).apply()
    }

    private companion object {
        const val NOMBRE_ARCHIVO = "incidencias"
        const val CLAVE_LISTA = "lista"
    }
}
