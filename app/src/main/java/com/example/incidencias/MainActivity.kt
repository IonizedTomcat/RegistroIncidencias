package com.example.incidencias

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.incidencias.ui.AvisoPermiso
import com.example.incidencias.ui.IncidenciasApp
import com.example.incidencias.ui.IncidenciasViewModel
import com.example.incidencias.ui.TemaIncidencias
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

/**
 * ====================================================================
 *  GESTIÓN DE PERMISOS EN CONTEXTO (Just-in-Time)
 *
 *  · Cámara        -> se pide al presionar "Tomar foto"
 *  · Ubicación     -> se pide al presionar "Ubicación"
 *  · Galería       -> NO pide permiso: usa el Photo Picker nativo
 *  · Nunca se piden permisos al abrir la aplicación
 *
 *  Si el usuario responde "No permitir" la aplicación NO se cierra:
 *  sólo se deshabilita esa función y se muestra un aviso con opción
 *  de abrir los ajustes del sistema.
 * ====================================================================
 */
class MainActivity : ComponentActivity() {

    // ---------------------------------------------------------- estado UI
    private var foto by mutableStateOf<String?>(null)
    private var ubicacion by mutableStateOf<String?>(null)
    private var aviso by mutableStateOf<AvisoPermiso?>(null)
    private var mensaje by mutableStateOf<Int?>(null)
    private var camaraBloqueada by mutableStateOf(false)
    private var ubicacionBloqueada by mutableStateOf(false)
    private var rutaPendiente: String? = null

    private val modelo: IncidenciasViewModel by viewModels()

    // ------------------------------------------------------- lanzadores
    private val solicitudCamara =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
            if (concedido) {
                camaraBloqueada = false
                lanzarCamara()
            } else {
                // Rechazo controlado: no se cierra la app, se bloquea sólo esta función
                camaraBloqueada = true
                aviso = AvisoPermiso.CAMARA
            }
        }

    private val capturaFoto =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { correcto ->
            if (correcto) {
                rutaPendiente?.let { ruta ->
                    foto = ruta
                    mensaje = R.string.foto_tomada
                }
            }
            rutaPendiente = null
        }

    private val solicitudUbicacion =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { resultados ->
            val concedido = resultados[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                resultados[Manifest.permission.ACCESS_COARSE_LOCATION] == true
            if (concedido) {
                ubicacionBloqueada = false
                obtenerUbicacion()
            } else {
                ubicacionBloqueada = true
                aviso = AvisoPermiso.UBICACION
            }
        }

    /**
     * Photo Picker nativo del sistema: NO requiere ningún permiso y no
     * expone la galería completa (sustituye al permiso de lectura de
     * almacenamiento que exigía el método anterior).
     */
    private val elegirImagen =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) {
                if (copiarImagen(uri)) mensaje = R.string.foto_elegida
                else mensaje = R.string.error_imagen
            }
        }

    // ------------------------------------------------------------ ciclo
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            TemaIncidencias {
                IncidenciasApp(
                    viewModel = modelo,
                    foto = foto,
                    ubicacion = ubicacion,
                    camaraBloqueada = camaraBloqueada,
                    ubicacionBloqueada = ubicacionBloqueada,
                    aviso = aviso,
                    mensaje = mensaje,
                    onTomarFoto = ::alTocarFoto,
                    onElegirImagen = {
                        elegirImagen.launch(
                            PickVisualMediaRequest(
                                ActivityResultContracts.PickVisualMedia.ImageOnly
                            )
                        )
                    },
                    onUbicacion = ::alTocarUbicacion,
                    onCerrarAviso = { aviso = null },
                    onIrAjustes = ::irAjustes,
                    onLimpiarEvidencia = {
                        foto = null
                        ubicacion = null
                    },
                    onMensajeConsumido = { mensaje = null }
                )
            }
        }
    }

    /**
     * Al volver de los ajustes del sistema se vuelve a revisar el estado
     * de los permisos: si el usuario los activó, la función se re habilita.
     */
    override fun onResume() {
        super.onResume()
        if (concede(Manifest.permission.CAMERA)) camaraBloqueada = false
        if (concede(Manifest.permission.ACCESS_FINE_LOCATION) ||
            concede(Manifest.permission.ACCESS_COARSE_LOCATION)
        ) {
            ubicacionBloqueada = false
        }
    }

    // ------------------------------------------------------- acciones
    /** Solicitud JUST-IN-TIME de la cámara, sólo al tocar el botón. */
    private fun alTocarFoto() {
        if (concede(Manifest.permission.CAMERA)) lanzarCamara()
        else solicitudCamara.launch(Manifest.permission.CAMERA)
    }

    /** Solicitud JUST-IN-TIME de ubicación, sólo al tocar el botón. */
    private fun alTocarUbicacion() {
        if (concede(Manifest.permission.ACCESS_FINE_LOCATION) ||
            concede(Manifest.permission.ACCESS_COARSE_LOCATION)
        ) {
            obtenerUbicacion()
        } else {
            solicitudUbicacion.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun concede(permiso: String): Boolean =
        ContextCompat.checkSelfPermission(this, permiso) == PackageManager.PERMISSION_GRANTED

    private fun lanzarCamara() {
        val directorio = File(cacheDir, "fotos").apply { mkdirs() }
        val archivo = File(directorio, "inc_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", archivo)
        rutaPendiente = archivo.absolutePath
        try {
            capturaFoto.launch(uri)
        } catch (e: Exception) {
            rutaPendiente = null
            mensaje = R.string.camara_no_disponible
        }
    }

    private fun copiarImagen(uri: Uri): Boolean {
        return try {
            val directorio = File(filesDir, "imagenes").apply { mkdirs() }
            val destino = File(directorio, "img_${System.currentTimeMillis()}.jpg")
            val entrada = contentResolver.openInputStream(uri) ?: return false
            entrada.use { flujo ->
                FileOutputStream(destino).use { salida -> flujo.copyTo(salida) }
            }
            foto = destino.absolutePath
            true
        } catch (e: Exception) {
            false
        }
    }

    private fun obtenerUbicacion() {
        val gestor = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val proveedor = when {
            gestor.allProviders.contains(LocationManager.GPS_PROVIDER) ->
                LocationManager.GPS_PROVIDER
            gestor.allProviders.contains(LocationManager.NETWORK_PROVIDER) ->
                LocationManager.NETWORK_PROVIDER
            else -> null
        }
        if (proveedor == null) {
            mensaje = R.string.ubicacion_error
            return
        }
        try {
            gestor.getCurrentLocation(proveedor, null, mainExecutor) { loc ->
                if (loc != null) {
                    ubicacion = "%.6f, %.6f".format(Locale.US, loc.latitude, loc.longitude)
                    mensaje = R.string.ubicacion_ok
                } else {
                    mensaje = R.string.ubicacion_error
                }
            }
        } catch (e: SecurityException) {
            // El permiso se revocó entre medias: no se cierra la aplicación
            ubicacionBloqueada = true
            aviso = AvisoPermiso.UBICACION
        } catch (e: Exception) {
            mensaje = R.string.ubicacion_error
        }
    }

    private fun irAjustes() {
        aviso = null
        try {
            startActivity(
                Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:$packageName")
                )
            )
        } catch (e: Exception) {
            // Algunos equipos no exponen esa pantalla; no es un fallo grave
        }
    }
}
