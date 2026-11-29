package com.example.incidencias.dominio

/**
 * ====================================================================
 *  LÓGICA DE NEGOCIO DE LA APLICACIÓN
 *  Esta clase es 100 % Kotlin puro: no importa nada de Android, por lo
 *  que se puede ejecutar aislada con JUnit en menos de un segundo.
 *  Es el objeto de las 3+ pruebas unitarias de la Práctica 1.
 * ====================================================================
 */
object Calculos {

    /** Tasa de IVA vigente en México. */
    const val IVA = 0.16

    /** Límite entre impacto bajo y medio (pesos). */
    const val UMBRAL_MEDIO = 1_000.0

    /** Límite entre impacto medio y alto (pesos). */
    const val UMBRAL_ALTO = 5_000.0

    /** Redondea a 2 decimales (centavos) de forma estable. */
    fun redondear2(valor: Double): Double {
        if (!valor.isFinite()) return 0.0
        return Math.round(valor * 100.0) / 100.0
    }

    /** Mano de obra = horas trabajadas × tarifa por hora. */
    fun manoDeObra(horas: Double, tarifa: Double): Double =
        redondear2(horas * tarifa)

    /**
     * Recargo por prioridad aplicado sobre materiales + mano de obra.
     * Baja 0 %, Media 10 %, Alta 20 %.
     */
    fun montoRecargo(materiales: Double, horas: Double, tarifa: Double, prioridad: Prioridad): Double {
        val base = redondear2(materiales + manoDeObra(horas, tarifa))
        return redondear2(base * prioridad.recargo)
    }

    /** Subtotal = materiales + mano de obra + recargo por prioridad. */
    fun subtotal(materiales: Double, horas: Double, tarifa: Double, prioridad: Prioridad): Double =
        redondear2(
            materiales +
                manoDeObra(horas, tarifa) +
                montoRecargo(materiales, horas, tarifa, prioridad)
        )

    /** IVA del 16 % calculado sobre el subtotal. */
    fun iva(subtotal: Double): Double = redondear2(subtotal * IVA)

    /** Total a pagar = subtotal + IVA. */
    fun total(materiales: Double, horas: Double, tarifa: Double, prioridad: Prioridad): Double {
        val base = subtotal(materiales, horas, tarifa, prioridad)
        return redondear2(base + iva(base))
    }

    /**
     * Clasifica el impacto económico de la incidencia:
     *   total < 1,000  -> bajo
     *   total < 5,000  -> medio
     *   en adelante    -> alto
     */
    fun impacto(total: Double): String = when {
        total < UMBRAL_MEDIO -> "bajo"
        total < UMBRAL_ALTO -> "medio"
        else -> "alto"
    }

    /** Ejecuta el cálculo completo y devuelve el desglose. */
    fun calcular(
        materiales: Double,
        horas: Double,
        tarifa: Double,
        prioridad: Prioridad
    ): Calculo {
        val manoObra = manoDeObra(horas, tarifa)
        val recargo = montoRecargo(materiales, horas, tarifa, prioridad)
        val sub = redondear2(materiales + manoObra + recargo)
        val impuesto = iva(sub)
        val tot = redondear2(sub + impuesto)
        return Calculo(
            manoDeObra = manoObra,
            recargo = recargo,
            subtotal = sub,
            iva = impuesto,
            total = tot,
            impacto = impacto(tot)
        )
    }

    // ------------------------------------------------------------ validaciones

    /** Un costo debe ser un número finito mayor o igual a cero. */
    fun esCostoValido(valor: Double): Boolean = valor.isFinite() && valor >= 0.0

    /** Las horas deben ser un número finito entre 0 y 24 por jornada. */
    fun esHorasValidas(horas: Double): Boolean =
        horas.isFinite() && horas >= 0.0 && horas <= 24.0

    /** La tarifa por hora debe ser un número finito no negativo. */
    fun esTarifaValida(tarifa: Double): Boolean =
        tarifa.isFinite() && tarifa >= 0.0

    /** El título no puede quedar vacío ni ser solo espacios. */
    fun esTituloValido(titulo: String): Boolean = titulo.trim().isNotEmpty()

    /** Formatea un monto a 2 decimales sin depender de la configuración regional. */
    fun montoFormateado(valor: Double): String = String.format(java.util.Locale.US, "%.2f", redondear2(valor))
}
