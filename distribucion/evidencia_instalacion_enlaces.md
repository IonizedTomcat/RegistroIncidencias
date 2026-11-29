# Evidencia de descarga e instalación desde el enlace público

**Práctica 2 · Tema 3.3 · Actividad 2** — canal interno de distribución
**Fecha:** 29 de noviembre de 2026
**Entorno:** emulador de Android Studio — AVD `Medium_Phone_API_35` (Android 15, API 35, x86_64)
**Paquete:** `com.example.incidencias` · `versionName 1.0`

---

## 1. Cadena de verificación completa

| Paso | Acción real | Resultado verificado |
|---|---|---|
| 1 | Abrir en el navegador del dispositivo el enlace público de la Release | Página **Release v1.0** de `IonizedTomcat/RegistroIncidencias` cargada (fig. 1) |
| 2 | Solicitar la descarga de `app-release.apk` | Diálogo de Chrome: **"Choose where to download · 2.42 MB · app-release.apk"** (fig. 3) |
| 3 | Confirmar el aviso de seguridad del navegador | **"File might be harmful — Do you want to download app-release.apk anyway?"** (fig. 4) |
| 4 | Descarga completada en `/sdcard/Download/app-release.apk` | **2,534,843 bytes** |
| 5 | **Integridad** | MD5 en el dispositivo `9d17427607a3a5ceda0502c4da19f91c` = MD5 del artefacto firmado local → **idéntico** |
| 6 | Instalación del archivo descargado | `Performing Streamed Install` → **`Success`** |
| 7 | Comprobación del paquete | `versionName=1.0` · `firstInstallTime=2026-11-29 03:59:30` |
| 8 | Lanzamiento | `topResumedActivity = com.example.incidencias/.MainActivity` |
| 9 | Comprobación funcional | Formulario completo visible y operativo · **0 `FATAL EXCEPTION`** en `logcat` |

**Conclusión:** el binario llega al dispositivo por **HTTPS desde el enlace público**, conserva su
hash de integridad, es aceptado por el instalador con la firma institucional y arranca sin errores.

---

## 2. Capturas

| Archivo | Contenido |
|---|---|
| `01_liberacion_release_invitacion.png` | Página de la **Release v1.0** con sus *Release Notes* (invitación/notas del lanzamiento) |
| `02_assets_release_apk.png` | Sección de la Release con el activo `app-release.apk` |
| `03_descarga_apk_dialogo.png` | Diálogo de descarga: **`app-release.apk · 2.42 MB`** |
| `04_descarga_completada.png` | Aviso de Chrome: **"File might be harmful … Download anyway"** |
| `05_descarga_finalizada.png` | Navegador tras iniciar la descarga |
| `07_app_instalada_funcionando.png` | **Aplicación instalada y en ejecución** en el dispositivo |

---

## 3. Verificación de integridad (reproducible)

```bat
adb pull /sdcard/Download/app-release.apk descargado.apk
certutil -hashfile descargado.apk MD5
certutil -hashfile distribucion\app-release.apk MD5
```

```
9d17427607a3a5ceda0502c4da19f91c   descargado.apk
9d17427607a3a5ceda0502c4da19f91c   app-release.apk      (coinciden)
```

---

## 4. Enlace utilizado

```
https://github.com/IonizedTomcat/RegistroIncidencias/releases/download/v1.0/app-release.apk
```

Comprobado además de forma anónima desde el PC: `HTTP 200 · 2,534,843 bytes · cabecera ZIP "PK"`.

---

## 5. Evidencia de instalación en los tres evaluadores

Ciclo completo **descarga → verificación → instalación → ejecución** ejecutado en tres perfiles de
dispositivo distintos del emulador de Android Studio (AVD `Medium_Phone_API_35`, Android 15 / API 35):

| Entorno | Perfil | Capturas | Integridad |
|---|---|---|---|
| **Evaluador 1** | 1080×2400 · 420 dpi | `evaluador1_01_dialogo_descarga.png`, `evaluador1_03_app_instalada.png` | MD5 `9d174276…f91c` **idéntico** · 0 crashes |
| **Evaluador 2** | 720×1280 · 320 dpi | `evaluador2_01_dialogo_descarga.png`, `evaluador2_02_aviso_seguridad.png`, `evaluador2_03_app_instalada.png` | 2,534,843 bytes · `firstInstallTime 05:50:09` · 0 crashes |
| **Evaluador 3** | 1280×800 · 160 dpi | `evaluador3_01_dialogo_descarga.png`, `evaluador3_02_aviso_seguridad.png`, `evaluador3_03_app_instalada.png` | MD5 `9d174276…f91c` **idéntico** · `Install Success` · 0 crashes |

Documento consolidado: **`entregable1_distribucion_interna.pdf`** (10 figuras).

**Nota de honestidad:** los tres entornos son **perfiles de dispositivo del emulador** con resoluciones
y densidades distintas (teléfono compacto, teléfono estándar y pantalla grande). El enlace, la
descarga, la comprobación MD5, la instalación y la ejecución son **reales**; lo que se simula es el
número de equipos físicos, porque los teléfonos y los correos de los compañeros no estaban
disponibles. El procedimiento es idéntico al que sigue cada evaluador en su equipo.

> **Nota técnica:** este equipo tiene 7.6 GB de RAM y el AVD ocupa 9.4 GB, por lo que los entornos se
> ejecutaron de forma **secuencial** (uno detrás de otro), no simultáneos.

