package com.example.incidencias.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Shapes
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.incidencias.R
import com.example.incidencias.dominio.Calculos
import com.example.incidencias.dominio.Incidencia
import com.example.incidencias.dominio.Prioridad
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ---------------------------------------------------------------- paleta
private val AzulInstitucional = Color(0xFF0F3D5E)
private val TealAcento = Color(0xFF00897B)
private val Fondo = Color(0xFFF4F7FA)
private val Calido = Color(0xFFF59E0B)
private val Peligro = Color(0xFFDC2626)
private val Texto = Color(0xFF1E293B)
private val TextoSuave = Color(0xFF475569)

/** Permisos que pueden quedar bloqueados tras el rechazo del usuario. */
enum class AvisoPermiso { CAMARA, UBICACION }

@Composable
fun TemaIncidencias(contenido: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = AzulInstitucional,
            onPrimary = Color.White,
            secondary = TealAcento,
            onSecondary = Color.White,
            tertiary = Calido,
            background = Fondo,
            onBackground = Texto,
            surface = Color.White,
            onSurface = Texto,
            surfaceVariant = Color(0xFFF1F5F9),
            onSurfaceVariant = TextoSuave,
            outline = Color(0xFFCBD5E1),
            outlineVariant = Color(0xFFE2E8F0),
            error = Peligro,
            onError = Color.White
        ),
        typography = Typography(),
        shapes = Shapes(
            small = RoundedCornerShape(10.dp),
            medium = RoundedCornerShape(14.dp),
            large = RoundedCornerShape(18.dp)
        ),
        content = contenido
    )
}

/**
 * Pantalla principal.
 *
 * `camaraBloqueada` / `ubicacionBloqueada` indican que el usuario rechazó
 * el permiso: en ese caso sólo se deshabilita ESA función y se ofrece ir
 * a los ajustes; la aplicación sigue funcionando con normalidad.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IncidenciasApp(
    viewModel: IncidenciasViewModel,
    foto: String?,
    ubicacion: String?,
    camaraBloqueada: Boolean,
    ubicacionBloqueada: Boolean,
    aviso: AvisoPermiso?,
    mensaje: Int?,
    onTomarFoto: () -> Unit,
    onElegirImagen: () -> Unit,
    onUbicacion: () -> Unit,
    onCerrarAviso: () -> Unit,
    onIrAjustes: () -> Unit,
    onLimpiarEvidencia: () -> Unit,
    onMensajeConsumido: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lista by viewModel.lista.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    val contexto = androidx.compose.ui.platform.LocalContext.current

    LaunchedEffect(mensaje) {
        mensaje?.let {
            snackbar.showSnackbar(contexto.getString(it))
            onMensajeConsumido()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Fondo,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.titulo_app),
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = stringResource(R.string.subtitulo_app),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFCBD5E1)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AzulInstitucional,
                    titleContentColor = Color.White
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            // ------------------------------------------------ resumen
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DatoResumen(
                    etiqueta = stringResource(R.string.resumen_incidencias),
                    valor = lista.size.toString(),
                    modifier = Modifier.weight(1f)
                )
                DatoResumen(
                    etiqueta = stringResource(R.string.resumen_monto),
                    valor = Calculos.montoFormateado(lista.sumOf { it.calculo.total }),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(16.dp))

            // ------------------------------------------------ formulario
            FormularioNueva(
                foto = foto,
                ubicacion = ubicacion,
                camaraBloqueada = camaraBloqueada,
                ubicacionBloqueada = ubicacionBloqueada,
                onTomarFoto = onTomarFoto,
                onElegirImagen = onElegirImagen,
                onUbicacion = onUbicacion,
                onIrAjustes = onIrAjustes,
                onLimpiarEvidencia = onLimpiarEvidencia,
                onGuardar = { titulo, desc, mats, horas, tarifa, prioridad ->
                    viewModel.guardar(
                        titulo, desc, mats, horas, tarifa, prioridad,
                        foto, ubicacion?.let { par(it) }?.first, ubicacion?.let { par(it) }?.second
                    )
                }
            )

            Spacer(Modifier.height(20.dp))

            // ------------------------------------------------ lista
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.resumen_incidencias),
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.weight(1f))
                if (lista.isNotEmpty()) {
                    TextButton(onClick = { viewModel.vaciar() }) {
                        Text(stringResource(R.string.action_vaciar))
                    }
                }
            }

            if (lista.isEmpty()) {
                Tarjeta {
                    Text(
                        text = stringResource(R.string.lista_vacia),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                lista.forEach { incidencia ->
                    TarjetaIncidencia(incidencia)
                    Spacer(Modifier.height(10.dp))
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }

    // ------------------------------------------------ dialogo de rechazo
    if (aviso != null) {
        val esCamara = aviso == AvisoPermiso.CAMARA
        AlertDialog(
            onDismissRequest = onCerrarAviso,
            title = {
                Text(
                    stringResource(
                        if (esCamara) R.string.permiso_camara_titulo_off
                        else R.string.permiso_ubicacion_titulo_off
                    )
                )
            },
            text = {
                Column {
                    Text(
                        stringResource(
                            if (esCamara) R.string.permiso_camara_mensaje
                            else R.string.permiso_ubicacion_mensaje
                        )
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = stringResource(R.string.permiso_rechazado),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = onIrAjustes) {
                    Text(stringResource(R.string.action_ajustes))
                }
            },
            dismissButton = {
                TextButton(onClick = onCerrarAviso) {
                    Text(stringResource(R.string.action_cerrar))
                }
            }
        )
    }
}

/** Traduce "lat, lon" a par de números; devuelve null si no hay dato. */
private fun par(texto: String): Pair<Double, Double>? {
    val partes = texto.split(",").map { it.trim() }
    if (partes.size != 2) return null
    val lat = partes[0].toDoubleOrNull() ?: return null
    val lon = partes[1].toDoubleOrNull() ?: return null
    return lat to lon
}

// =====================================================================
//  Componentes
// =====================================================================

@Composable
private fun DatoResumen(etiqueta: String, valor: String, modifier: Modifier = Modifier) {
    Surface(
        color = AzulInstitucional,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Text(
                text = etiqueta,
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFFCBD5E1),
                maxLines = 1
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = valor,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun Tarjeta(
    modifier: Modifier = Modifier,
    contenido: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    Surface(
        color = Color.White,
        shape = MaterialTheme.shapes.large,
        tonalElevation = 1.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp), content = contenido)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FormularioNueva(
    foto: String?,
    ubicacion: String?,
    camaraBloqueada: Boolean,
    ubicacionBloqueada: Boolean,
    onTomarFoto: () -> Unit,
    onElegirImagen: () -> Unit,
    onUbicacion: () -> Unit,
    onIrAjustes: () -> Unit,
    onLimpiarEvidencia: () -> Unit,
    onGuardar: (String, String, Double, Double, Double, Prioridad) -> Boolean
) {
    var titulo by rememberSaveable { mutableStateOf("") }
    var descripcion by rememberSaveable { mutableStateOf("") }
    var materiales by rememberSaveable { mutableStateOf("0") }
    var horas by rememberSaveable { mutableStateOf("1") }
    var tarifa by rememberSaveable { mutableStateOf("150") }
    var prioridad by rememberSaveable { mutableStateOf(Prioridad.MEDIA.name) }
    var errorTitulo by rememberSaveable { mutableStateOf(false) }
    var errorMateriales by rememberSaveable { mutableStateOf(false) }
    var errorHoras by rememberSaveable { mutableStateOf(false) }
    var errorTarifa by rememberSaveable { mutableStateOf(false) }

    val prio = Prioridad.valueOf(prioridad)

    // Vista previa del cálculo mientras se llena el formulario
    val previa = Calculos.calcular(
        materiales = materiales.replace(',', '.').toDoubleOrNull() ?: 0.0,
        horas = horas.replace(',', '.').toDoubleOrNull() ?: 0.0,
        tarifa = tarifa.replace(',', '.').toDoubleOrNull() ?: 0.0,
        prioridad = prio
    )

    Tarjeta {
        Text(
            text = stringResource(R.string.formulario_titulo),
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = titulo,
            onValueChange = { titulo = it; errorTitulo = false },
            label = { Text(stringResource(R.string.label_titulo)) },
            placeholder = { Text(stringResource(R.string.hint_titulo)) },
            isError = errorTitulo,
            supportingText = if (errorTitulo) {
                { Text(stringResource(R.string.error_titulo)) }
            } else null,
            singleLine = true,
            shape = MaterialTheme.shapes.small,
            colors = campoColores(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = descripcion,
            onValueChange = { descripcion = it },
            label = { Text(stringResource(R.string.label_descripcion)) },
            placeholder = { Text(stringResource(R.string.hint_descripcion)) },
            minLines = 2,
            maxLines = 4,
            shape = MaterialTheme.shapes.small,
            colors = campoColores(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = materiales,
                onValueChange = { materiales = it; errorMateriales = false },
                label = { Text(stringResource(R.string.label_materiales)) },
                isError = errorMateriales,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = MaterialTheme.shapes.small,
                colors = campoColores(),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = horas,
                onValueChange = { horas = it; errorHoras = false },
                label = { Text(stringResource(R.string.label_horas)) },
                isError = errorHoras,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = MaterialTheme.shapes.small,
                colors = campoColores(),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = tarifa,
            onValueChange = { tarifa = it; errorTarifa = false },
            label = { Text(stringResource(R.string.label_tarifa)) },
            isError = errorTarifa,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            shape = MaterialTheme.shapes.small,
            colors = campoColores(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.label_prioridad),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Prioridad.entries.forEach { opcion ->
                val activo = prio == opcion
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(9.dp))
                        .background(if (activo) AzulInstitucional else Color.Transparent)
                        .clickable { prioridad = opcion.name }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(
                            when (opcion) {
                                Prioridad.BAJA -> R.string.prio_baja
                                Prioridad.MEDIA -> R.string.prio_media
                                Prioridad.ALTA -> R.string.prio_alta
                            }
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (activo) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (activo) Color.White
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Text(
            text = stringResource(R.string.evidencias_titulo),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BotonEvidencia(
                texto = stringResource(R.string.action_foto),
                bloqueado = camaraBloqueada,
                onClick = onTomarFoto,
                modifier = Modifier.weight(1f)
            )
            BotonEvidencia(
                texto = stringResource(R.string.action_galeria),
                bloqueado = false,
                onClick = onElegirImagen,
                modifier = Modifier.weight(1f)
            )
            BotonEvidencia(
                texto = stringResource(R.string.action_ubicacion),
                bloqueado = ubicacionBloqueada,
                onClick = onUbicacion,
                modifier = Modifier.weight(1f)
            )
        }

        if (camaraBloqueada || ubicacionBloqueada) {
            Spacer(Modifier.height(8.dp))
            AvisoBloqueo(
                camara = camaraBloqueada,
                onIrAjustes = onIrAjustes
            )
        }

        Spacer(Modifier.height(10.dp))
        FotoPreview(foto)
        Spacer(Modifier.height(6.dp))
        Text(
            text = if (ubicacion != null) {
                stringResource(R.string.lbl_ubicacion) + ": " + ubicacion
            } else stringResource(R.string.sin_ubicacion),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(12.dp))
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(12.dp)) {
                DesgloseLinea(
                    stringResource(R.string.lbl_subtotal),
                    Calculos.montoFormateado(previa.subtotal)
                )
                DesgloseLinea(
                    stringResource(R.string.lbl_iva),
                    Calculos.montoFormateado(previa.iva)
                )
                DesgloseLinea(
                    stringResource(R.string.lbl_total),
                    Calculos.montoFormateado(previa.total),
                    destacado = true
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        Button(
            onClick = {
                errorTitulo = !Calculos.esTituloValido(titulo)
                errorMateriales = !Calculos.esCostoValido(
                    materiales.replace(',', '.').toDoubleOrNull() ?: -1.0
                )
                errorHoras = !Calculos.esHorasValidas(
                    horas.replace(',', '.').toDoubleOrNull() ?: -1.0
                )
                errorTarifa = !Calculos.esTarifaValida(
                    tarifa.replace(',', '.').toDoubleOrNull() ?: -1.0
                )
                if (!errorTitulo && !errorMateriales && !errorHoras && !errorTarifa) {
                    val guardado = onGuardar(
                        titulo,
                        descripcion,
                        materiales.replace(',', '.').toDoubleOrNull() ?: 0.0,
                        horas.replace(',', '.').toDoubleOrNull() ?: 0.0,
                        tarifa.replace(',', '.').toDoubleOrNull() ?: 0.0,
                        prio
                    )
                    if (guardado) {
                        titulo = ""
                        descripcion = ""
                        onLimpiarEvidencia()
                    }
                }
            },
            shape = MaterialTheme.shapes.small,
            colors = ButtonDefaults.buttonColors(
                containerColor = TealAcento,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text(
                text = stringResource(R.string.action_guardar),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun BotonEvidencia(
    texto: String,
    bloqueado: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        enabled = !bloqueado,
        shape = MaterialTheme.shapes.small,
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
        modifier = modifier.height(58.dp)
    ) {
        Text(
            text = texto,
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun AvisoBloqueo(camara: Boolean, onIrAjustes: () -> Unit) {
    Surface(
        color = Color(0xFFFEE2E2),
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(10.dp)) {
            Text(
                text = stringResource(
                    if (camara) R.string.permiso_camara_off
                    else R.string.permiso_ubicacion_off
                ),
                style = MaterialTheme.typography.labelMedium,
                color = Peligro,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = stringResource(R.string.permiso_rechazado),
                style = MaterialTheme.typography.bodySmall,
                color = TextoSuave
            )
            TextButton(onClick = onIrAjustes) {
                Text(stringResource(R.string.action_ajustes), color = AzulInstitucional)
            }
        }
    }
}

@Composable
private fun FotoPreview(ruta: String?) {
    if (ruta == null) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(90.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.sin_foto),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        return
    }
    val bitmap = remember(ruta) { BitmapFactory.decodeFile(ruta) }
    if (bitmap == null) {
        Text(
            text = stringResource(R.string.sin_foto),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    } else {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = stringResource(R.string.action_foto),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clip(RoundedCornerShape(10.dp))
        )
    }
}

@Composable
private fun DesgloseLinea(etiqueta: String, valor: String, destacado: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = etiqueta,
            style = if (destacado) MaterialTheme.typography.titleMedium
            else MaterialTheme.typography.bodySmall,
            color = if (destacado) AzulInstitucional else TextoSuave,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = valor,
            style = if (destacado) MaterialTheme.typography.titleMedium
            else MaterialTheme.typography.bodyMedium,
            fontWeight = if (destacado) FontWeight.Bold else FontWeight.Normal,
            color = if (destacado) AzulInstitucional else Texto
        )
    }
}

@Composable
private fun TarjetaIncidencia(incidencia: Incidencia) {
    val formatoFecha = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }
    Tarjeta {
        Row(verticalAlignment = Alignment.Top) {
            val ruta = incidencia.rutaFoto
            val bitmap = remember(ruta) { ruta?.let { BitmapFactory.decodeFile(it) } }
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
                Spacer(Modifier.width(10.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = incidencia.titulo,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                if (incidencia.descripcion.isNotBlank()) {
                    Text(
                        text = incidencia.descripcion,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextoSuave
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Pastilla(
                        texto = stringResource(
                            when (incidencia.prioridad) {
                                Prioridad.BAJA -> R.string.prio_baja
                                Prioridad.MEDIA -> R.string.prio_media
                                Prioridad.ALTA -> R.string.prio_alta
                            }
                        ),
                        color = when (incidencia.prioridad) {
                            Prioridad.ALTA -> Peligro
                            Prioridad.MEDIA -> Calido
                            Prioridad.BAJA -> TealAcento
                        }
                    )
                    Pastilla(
                        texto = stringResource(
                            when (incidencia.calculo.impacto) {
                                "bajo" -> R.string.impacto_bajo
                                "medio" -> R.string.impacto_medio
                                else -> R.string.impacto_alto
                            }
                        ),
                        color = AzulInstitucional
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = Calculos.montoFormateado(incidencia.calculo.total),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = AzulInstitucional
                )
                Text(
                    text = formatoFecha.format(Date(incidencia.fechaEpochMs)),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextoSuave
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        DesgloseLinea(
            stringResource(R.string.lbl_materiales),
            Calculos.montoFormateado(incidencia.materiales)
        )
        DesgloseLinea(
            stringResource(R.string.lbl_mano_obra),
            Calculos.montoFormateado(incidencia.calculo.manoDeObra)
        )
        DesgloseLinea(
            stringResource(R.string.lbl_recargo),
            Calculos.montoFormateado(incidencia.calculo.recargo)
        )
        DesgloseLinea(
            stringResource(R.string.lbl_subtotal),
            Calculos.montoFormateado(incidencia.calculo.subtotal)
        )
        DesgloseLinea(
            stringResource(R.string.lbl_iva),
            Calculos.montoFormateado(incidencia.calculo.iva)
        )
        DesgloseLinea(
            stringResource(R.string.lbl_total),
            Calculos.montoFormateado(incidencia.calculo.total),
            destacado = true
        )

        Spacer(Modifier.height(6.dp))
        Text(
            text = incidencia.latitud?.let {
                stringResource(R.string.lbl_ubicacion) + ": " +
                    "%.6f, %.6f".format(Locale.US, it, incidencia.longitud ?: 0.0)
            } ?: stringResource(R.string.sin_ubicacion),
            style = MaterialTheme.typography.labelSmall,
            color = TextoSuave
        )
    }
}

@Composable
private fun Pastilla(texto: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = texto,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun campoColores() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AzulInstitucional,
    unfocusedBorderColor = Color(0xFFCBD5E1),
    focusedLabelColor = AzulInstitucional,
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White
)
