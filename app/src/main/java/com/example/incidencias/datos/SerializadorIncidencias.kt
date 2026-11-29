package com.example.incidencias.datos

import com.example.incidencias.dominio.Calculo
import com.example.incidencias.dominio.Incidencia
import com.example.incidencias.dominio.Prioridad
import org.json.JSONArray
import org.json.JSONObject

/**
 * Serialización JSON de las incidencias.
 *
 * Se escribe y se lee de forma EXPLÍCITA (sin reflexión ni librerías tipo
 * Gson/Moshi), de modo que la ofuscación R8 de la compilación Release no
 * puede romper la serialización: los campos se acceden por nombre y las
 * clases están protegidas en `proguard-rules.pro`.
 *
 * Es una clase pura (sólo usa org.json), por eso también se prueba con
 * JUnit fuera del dispositivo.
 */
object SerializadorIncidencias {

    fun aJson(lista: List<Incidencia>): String {
        val arreglo = JSONArray()
        lista.forEach { incidencia ->
            val calculo = JSONObject()
                .put("manoDeObra", incidencia.calculo.manoDeObra)
                .put("recargo", incidencia.calculo.recargo)
                .put("subtotal", incidencia.calculo.subtotal)
                .put("iva", incidencia.calculo.iva)
                .put("total", incidencia.calculo.total)
                .put("impacto", incidencia.calculo.impacto)

            val objeto = JSONObject()
                .put("id", incidencia.id)
                .put("titulo", incidencia.titulo)
                .put("descripcion", incidencia.descripcion)
                .put("materiales", incidencia.materiales)
                .put("horas", incidencia.horas)
                .put("tarifa", incidencia.tarifa)
                .put("prioridad", incidencia.prioridad.name)
                .put("fechaEpochMs", incidencia.fechaEpochMs)
                .put("calculo", calculo)

            // JSONObject ignora los null: se escribe JSONObject.NULL para
            // que el campo exista y pueda leerse igual de vuelta.
            objeto.put("rutaFoto", incidencia.rutaFoto ?: JSONObject.NULL)
            objeto.put("latitud", incidencia.latitud ?: JSONObject.NULL)
            objeto.put("longitud", incidencia.longitud ?: JSONObject.NULL)

            arreglo.put(objeto)
        }
        return arreglo.toString()
    }

    fun desdeJson(texto: String?): List<Incidencia> {
        if (texto.isNullOrBlank()) return emptyList()
        return try {
            val arreglo = JSONArray(texto)
            (0 until arreglo.length()).map { indice ->
                val objeto = arreglo.getJSONObject(indice)
                val calculo = objeto.getJSONObject("calculo")
                Incidencia(
                    id = objeto.getLong("id"),
                    titulo = objeto.getString("titulo"),
                    descripcion = objeto.optString("descripcion"),
                    materiales = objeto.getDouble("materiales"),
                    horas = objeto.getDouble("horas"),
                    tarifa = objeto.getDouble("tarifa"),
                    prioridad = Prioridad.valueOf(objeto.getString("prioridad")),
                    rutaFoto = objetoTexto(objeto, "rutaFoto"),
                    latitud = objetoDoble(objeto, "latitud"),
                    longitud = objetoDoble(objeto, "longitud"),
                    fechaEpochMs = objeto.getLong("fechaEpochMs"),
                    calculo = Calculo(
                        manoDeObra = calculo.getDouble("manoDeObra"),
                        recargo = calculo.getDouble("recargo"),
                        subtotal = calculo.getDouble("subtotal"),
                        iva = calculo.getDouble("iva"),
                        total = calculo.getDouble("total"),
                        impacto = calculo.getString("impacto")
                    )
                )
            }
        } catch (e: Exception) {
            // Un archivo corrupto no debe tumbar la aplicación
            emptyList()
        }
    }

    private fun objetoTexto(objeto: JSONObject, clave: String): String? =
        when {
            !objeto.has(clave) -> null
            objeto.isNull(clave) -> null
            else -> objeto.getString(clave)
        }

    private fun objetoDoble(objeto: JSONObject, clave: String): Double? {
        if (objeto.isNull(clave)) return null
        val valor = objeto.optDouble(clave, Double.NaN)
        return if (valor.isNaN()) null else valor
    }
}
