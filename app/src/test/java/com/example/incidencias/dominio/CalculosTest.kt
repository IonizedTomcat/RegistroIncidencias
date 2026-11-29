package com.example.incidencias.dominio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Práctica 1 · Actividad 1 — Pruebas unitarias de la lógica de negocio.
 * Se ejecutan aisladas (sin dispositivo ni emulador) con JUnit.
 */
class CalculosTest {

    // ---------------------------------------------------------- cálculos

    @Test
    fun `la mano de obra es horas multiplicadas por la tarifa`() {
        assertEquals(375.0, Calculos.manoDeObra(2.5, 150.0), 0.001)
        assertEquals(0.0, Calculos.manoDeObra(0.0, 150.0), 0.001)
    }

    @Test
    fun `el IVA corresponde al 16 por ciento del subtotal`() {
        assertEquals(220.0, Calculos.iva(1375.0), 0.001)
        assertEquals(160.0, Calculos.iva(1000.0), 0.001)
        assertEquals(0.0, Calculos.iva(0.0), 0.001)
    }

    @Test
    fun `la prioridad alta aplica un recargo del 20 por ciento`() {
        // materiales 1000 + mano de obra 375 = 1375 -> 20% = 275
        assertEquals(
            275.0,
            Calculos.montoRecargo(1000.0, 2.5, 150.0, Prioridad.ALTA),
            0.001
        )
    }

    @Test
    fun `la prioridad media aplica 10 por ciento y la baja no aplica nada`() {
        assertEquals(
            137.5,
            Calculos.montoRecargo(1000.0, 2.5, 150.0, Prioridad.MEDIA),
            0.001
        )
        assertEquals(
            0.0,
            Calculos.montoRecargo(1000.0, 2.5, 150.0, Prioridad.BAJA),
            0.001
        )
    }

    @Test
    fun `el subtotal suma materiales mano de obra y recargo`() {
        // prioridad media: 1000 + 375 + 137.50 = 1512.50
        assertEquals(
            1512.50,
            Calculos.subtotal(1000.0, 2.5, 150.0, Prioridad.MEDIA),
            0.001
        )
    }

    @Test
    fun `el total de una incidencia prioridad alta es subtotal mas IVA`() {
        // subtotal 1650.00 + IVA 264.00 = 1914.00
        assertEquals(
            1914.0,
            Calculos.total(1000.0, 2.5, 150.0, Prioridad.ALTA),
            0.001
        )
    }

    @Test
    fun `el desglose devuelto por calcular cuadra con el total`() {
        val calculo = Calculos.calcular(2000.0, 4.0, 180.0, Prioridad.ALTA)
        assertEquals(Calculos.manoDeObra(4.0, 180.0), calculo.manoDeObra, 0.001)
        assertEquals(
            Calculos.redondear2(calculo.subtotal + calculo.iva),
            calculo.total,
            0.001
        )
        assertEquals(Calculos.impacto(calculo.total), calculo.impacto)
    }

    // ----------------------------------------------------------- impacto

    @Test
    fun `el impacto se clasifica segun los rangos definidos`() {
        assertEquals("bajo", Calculos.impacto(0.0))
        assertEquals("bajo", Calculos.impacto(999.99))
        assertEquals("medio", Calculos.impacto(1000.0))
        assertEquals("medio", Calculos.impacto(4999.99))
        assertEquals("alto", Calculos.impacto(5000.0))
        assertEquals("alto", Calculos.impacto(98000.0))
    }

    // -------------------------------------------------------- validación

    @Test
    fun `los montos se redondean a dos decimales`() {
        assertEquals(1.23, Calculos.redondear2(1.231), 0.001)
        assertEquals(1.24, Calculos.redondear2(1.239), 0.001)
        assertEquals(10.0, Calculos.redondear2(10.0), 0.001)
    }

    @Test
    fun `se rechazan costos horas y tarifas fuera de rango`() {
        assertTrue(Calculos.esCostoValido(0.0))
        assertTrue(Calculos.esCostoValido(1500.75))
        assertFalse(Calculos.esCostoValido(-10.0))
        assertFalse(Calculos.esCostoValido(Double.NaN))

        assertTrue(Calculos.esHorasValidas(8.0))
        assertFalse(Calculos.esHorasValidas(-1.0))
        assertFalse(Calculos.esHorasValidas(30.0))

        assertTrue(Calculos.esTarifaValida(250.0))
        assertFalse(Calculos.esTarifaValida(-0.5))
    }

    @Test
    fun `el titulo no puede quedar vacio`() {
        assertTrue(Calculos.esTituloValido("Fuga en el salón 302"))
        assertTrue(Calculos.esTituloValido("   Fuga   "))
        assertFalse(Calculos.esTituloValido(""))
        assertFalse(Calculos.esTituloValido("      "))
    }

    @Test
    fun `el monto formateado usa siempre dos decimales`() {
        assertEquals("1914.00", Calculos.montoFormateado(1914.0))
        assertEquals("0.50", Calculos.montoFormateado(0.5))
    }
}
