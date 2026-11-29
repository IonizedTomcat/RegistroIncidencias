package com.example.incidencias.dominio

/**
 * Prioridad de la incidencia. Cada nivel aplica un recargo distinto
 * sobre (materiales + mano de obra). Es una enumeración simple y sin
 * dependencias de Android para que las pruebas unitarias puedan usarla.
 */
enum class Prioridad(val recargo: Double) {
    /** Sin recargo. */
    BAJA(0.00),

    /** 10 % adicional. */
    MEDIA(0.10),

    /** 20 % adicional: hay que atenderla de inmediato. */
    ALTA(0.20)
}

/**
 * Desglose del cálculo de una incidencia.
 * Todos los valores se redondean a 2 decimales dentro de [Calculos].
 */
data class Calculo(
    val manoDeObra: Double,
    val recargo: Double,
    val subtotal: Double,
    val iva: Double,
    val total: Double,
    val impacto: String
)

/**
 * Incidencia registrada. La foto y la ubicación son opcionales porque
 * el usuario puede decidir no otorgar esos permisos (ver Fase 2).
 */
data class Incidencia(
    val id: Long,
    val titulo: String,
    val descripcion: String,
    val materiales: Double,
    val horas: Double,
    val tarifa: Double,
    val prioridad: Prioridad,
    val rutaFoto: String?,
    val latitud: Double?,
    val longitud: Double?,
    val fechaEpochMs: Long,
    val calculo: Calculo
)
