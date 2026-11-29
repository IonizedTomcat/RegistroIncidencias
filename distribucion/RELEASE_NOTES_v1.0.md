# Registro de Incidencias — Notas de la versión (Release Notes)

**Versión:** 1.0 (`versionName 1.0`, `versionCode 1`)
**Paquete:** `com.example.incidencias`
**Tipo de compilación:** Release (R8 + reducción de recursos, firmado con keystore institucional)
**Fecha:** 29 de noviembre de 2026
**Compatibilidad:** Android 11 (API 30) o superior

---

## ¿Qué hay en esta versión?

Primera entrega funcional del registro de incidencias de mantenimiento:

- **Registro completo de una incidencia**: título, descripción, costo de materiales, horas de trabajo,
  tarifa por hora y prioridad (baja / media / alta).
- **Cálculo automático y verificado**: mano de obra, recargo por prioridad, subtotal, **IVA 16 %**,
  total e impacto económico. El desglose completo se muestra antes y después de guardar.
- **Evidencia fotográfica**: captura con la cámara o selección puntual con el *Photo Picker* nativo
  (sin pedir acceso a toda la galería).
- **Georreferenciación**: registra la coordenada de la incidencia cuando el usuario lo solicita.
- **Lista con resumen**: total de incidencias y monto acumulado, con opción de vaciar la lista.
- **Privacidad por diseño**: la aplicación no tiene permiso de red; todo permanece en el dispositivo.

## Permisos que solicita (sólo al usarlos)

| Permiso | Cuándo se pide |
|---|---|
| Cámara | Al pulsar **«Tomar foto»** |
| Ubicación precisa / aproximada | Al pulsar **«Ubicación»** |

Si el usuario los rechaza, la aplicación **no se cierra**: desactiva únicamente esa función y ofrece
la opción de ir a los ajustes del sistema.

## Correcciones y mejoras respecto de la versión de desarrollo

- Etiquetas de formulario acortadas para evitar que se recorten en pantallas de 5″.
- Botones de evidencia con texto completo en dos líneas (sin recortes en 360 dp).
- `imePadding()` + `adjustResize` para que el teclado virtual no tape los campos.

## Limitaciones conocidas (esperadas en la versión 1.0)

- Los datos se guardan **sólo en el dispositivo**: no hay sincronización ni copia en servidor.
- No incluye autenticación de usuarios ni exportación a PDF.

## Instalación para los evaluadores

1. Descargar `app-release.apk` desde el enlace HTTPS de la invitación.
2. En el equipo, autorizar la instalación de orígenes desconocidos cuando lo solicite el sistema
   (el paquete está firmado con el keystore institucional, huella SHA-256
   `92:C2:13:87:…:B1:62`).
3. Abrir **Registro de Incidencias** y registrar una incidencia de prueba.

> Si en su equipo aparece el aviso de certificado del servidor (enlace HTTPS autofirmado), el evaluador
> debe entrar a *Avanzado → Continuar hacia localhost (no seguro)*. Es el comportamiento esperado de un
> certificado autofirmado y **no** indica un problema con la aplicación.

## Cómo verificar la firma del paquete

```
apksigner verify --print-certs app-release.apk
```
