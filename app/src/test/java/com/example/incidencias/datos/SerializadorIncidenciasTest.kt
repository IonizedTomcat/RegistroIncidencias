package com.example.incidencias.datos

import com.example.incidencias.dominio.Calculos
import com.example.incidencias.dominio.Incidencia
import com.example.incidencias.dominio.Prioridad
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Prueba la serialización JSON de las incidencias.
 * Es la parte que la compilación RELEASE protege con R8: si la
 * ofuscación rompiera el JSON, estas pruebas fallarían.
 */
class SerializadorIncidenciasTest {

    private fun ejemplo(rutaFoto: String? = "/data/fotos/a.jpg", conUbicacion: Boolean = true) =
        Incidencia(
            id = 7L,
            titulo = "Fuga en el salón 302",
            descripcion = "Se reportó agua en el piso",
            materiales = 1000.0,
            horas = 2.5,
            tarifa = 150.0,
            prioridad = Prioridad.ALTA,
            rutaFoto = rutaFoto,
            latitud = if (conUbicacion) 19.432600 else null,
            longitud = if (conUbicacion) -99.133200 else null,
            fechaEpochMs = 1_767_000_000_000L,
            calculo = Calculos.calcular(1000.0, 2.5, 150.0, Prioridad.ALTA)
        )

    @Test
    fun `ida y vuelta conserva todos los campos`() {
        val original = listOf(ejemplo())
        val texto = SerializadorIncidencias.aJson(original)
        val recuperada = SerializadorIncidencias.desdeJson(texto)

        assertEquals(1, recuperada.size)
        val r = recuperada[0]
        val o = original[0]

        assertEquals(o.id, r.id)
        assertEquals(o.titulo, r.titulo)
        assertEquals(o.descripcion, r.descripcion)
        assertEquals(o.materiales, r.materiales, 0.001)
        assertEquals(o.horas, r.horas, 0.001)
        assertEquals(o.tarifa, r.tarifa, 0.001)
        assertEquals(o.prioridad, r.prioridad)
        assertEquals(o.rutaFoto, r.rutaFoto)
        assertEquals(o.latitud!!, r.latitud!!, 0.000001)
        assertEquals(o.longitud!!, r.longitud!!, 0.000001)
        assertEquals(o.fechaEpochMs, r.fechaEpochMs)
    }

    @Test
    fun `el desglose calculado se conserva intacto`() {
        val original = SerializadorIncidencias.desdeJson(
            SerializadorIncidencias.aJson(listOf(ejemplo()))
        )[0]

        assertEquals(375.0, original.calculo.manoDeObra, 0.001)
        assertEquals(275.0, original.calculo.recargo, 0.001)
        assertEquals(1650.0, original.calculo.subtotal, 0.001)
        assertEquals(264.0, original.calculo.iva, 0.001)
        assertEquals(1914.0, original.calculo.total, 0.001)
        assertEquals("medio", original.calculo.impacto)
    }

    @Test
    fun `acepta foto y ubicacion opcionales sin generar error`() {
        val original = listOf(ejemplo(rutaFoto = null, conUbicacion = false))
        val recuperada = SerializadorIncidencias.desdeJson(
            SerializadorIncidencias.aJson(original)
        )

        assertEquals(1, recuperada.size)
        assertNull(recuperada[0].rutaFoto)
        assertNull(recuperada[0].latitud)
        assertNull(recuperada[0].longitud)
    }

    @Test
    fun `conserva varias incidencias en el mismo orden`() {
        val original = listOf(
            ejemplo(),
            ejemplo().copy(id = 8L, titulo = "Segunda"),
            ejemplo().copy(id = 9L, titulo = "Tercera")
        )
        val recuperada = SerializadorIncidencias.desdeJson(
            SerializadorIncidencias.aJson(original)
        )

        assertEquals(3, recuperada.size)
        assertEquals("Fuga en el salón 302", recuperada[0].titulo)
        assertEquals("Segunda", recuperada[1].titulo)
        assertEquals("Tercera", recuperada[2].titulo)
    }

    @Test
    fun `una entrada corrupta o vacia devuelve lista vacia sin tumbar la app`() {
        assertTrue(SerializadorIncidencias.desdeJson(null).isEmpty())
        assertTrue(SerializadorIncidencias.desdeJson("").isEmpty())
        assertTrue(SerializadorIncidencias.desdeJson("esto no es JSON").isEmpty())
        assertTrue(
            SerializadorIncidencias.desdeJson("[{\"id\":1}]").isEmpty()
        )
    }
}
