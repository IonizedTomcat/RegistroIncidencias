package com.example.incidencias.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.incidencias.dominio.Calculos
import com.example.incidencias.dominio.Incidencia
import com.example.incidencias.dominio.Prioridad
import com.example.incidencias.datos.RepositorioIncidencias
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Estado de la pantalla. La validación y los cálculos los realiza la
 * capa de dominio ([Calculos]); aquí sólo se orquesta el guardado.
 */
class IncidenciasViewModel(aplicacion: Application) : AndroidViewModel(aplicacion) {

    private val repositorio = RepositorioIncidencias(aplicacion)

    private val _lista = MutableStateFlow(repositorio.cargar())
    val lista: StateFlow<List<Incidencia>> = _lista.asStateFlow()

    /**
     * Valida y guarda una incidencia.
     * @return `true` si se guardó; `false` si algún dato no es válido
     * (en ese caso la pantalla muestra el mensaje de error correspondiente).
     */
    fun guardar(
        titulo: String,
        descripcion: String,
        materiales: Double,
        horas: Double,
        tarifa: Double,
        prioridad: Prioridad,
        rutaFoto: String?,
        latitud: Double?,
        longitud: Double?
    ): Boolean {
        if (!Calculos.esTituloValido(titulo)) return false
        if (!Calculos.esCostoValido(materiales)) return false
        if (!Calculos.esHorasValidas(horas)) return false
        if (!Calculos.esTarifaValida(tarifa)) return false

        val siguienteId = (_lista.value.maxOfOrNull { it.id } ?: 0L)
            .coerceAtLeast(System.currentTimeMillis()) + 1L

        val nueva = Incidencia(
            id = siguienteId,
            titulo = titulo.trim(),
            descripcion = descripcion.trim(),
            materiales = materiales,
            horas = horas,
            tarifa = tarifa,
            prioridad = prioridad,
            rutaFoto = rutaFoto,
            latitud = latitud,
            longitud = longitud,
            fechaEpochMs = System.currentTimeMillis(),
            calculo = Calculos.calcular(materiales, horas, tarifa, prioridad)
        )

        val resultado = listOf(nueva) + _lista.value
        _lista.value = resultado
        repositorio.guardar(resultado)
        return true
    }

    /** Borra todas las incidencias guardadas. */
    fun vaciar() {
        _lista.value = emptyList()
        repositorio.vaciar()
    }
}
