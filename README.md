# Registro de Incidencias

Aplicación Android (Kotlin + Jetpack Compose) para registrar incidencias de mantenimiento con
**cálculo automático de costos**, **captura fotográfica**, **selección de imagen con Photo Picker** y
**georreferenciación**.

Proyecto de la asignatura **Desarrollo Móvil Integral** — Universidad Tecnológica de la Costa (DITI)
· Unidad 3: *Pruebas y Liberación del desarrollo móvil* — Prácticas 1 y 2.

| | |
|---|---|
| Paquete | `com.example.incidencias` |
| Versión | `1.0` (`versionCode 1`) |
| Compatibilidad | Android 11 (API 30) → Android 16 (API 36) |
| ⬇ **Descarga directa (HTTPS)** | **<https://github.com/IonizedTomcat/RegistroIncidencias/releases/download/v1.0/app-release.apk>** |
| Release | <https://github.com/IonizedTomcat/RegistroIncidencias/releases/tag/v1.0> |

---

## Compilar

```bash
gradlew test              # 17 pruebas unitarias (JUnit)
gradlew assembleDebug     # app-debug.apk
gradlew assembleRelease   # app-release.apk   (R8 + keystore institucional)
gradlew bundleRelease     # app-release.aab   (para Google Play)
```

> `keystore.properties` y `release.keystore` **no se incluyen** en el repositorio (están en `.gitignore`);
> cada entorno debe generar el suyo con `keytool`.

## Estructura

```
app/src/main/java/com/example/incidencias/
├── MainActivity.kt                 # permisos JIT, cámara, Photo Picker, GPS
├── dominio/Calculos.kt             # lógica de negocio (Kotlin puro, sin Android)
├── dominio/Modelos.kt              # Prioridad, Calculo, Incidencia
├── datos/SerializadorIncidencias.kt # JSON explícito (sin reflexión: seguro con R8)
├── datos/RepositorioIncidencias.kt  # SharedPreferences
└── ui/IncidenciasApp.kt            # interfaz Compose
app/src/test/.../
├── dominio/CalculosTest.kt              # 12 pruebas
└── datos/SerializadorIncidenciasTest.kt #  5 pruebas
```

## Permisos

Sólo tres, solicitados **just-in-time** (al pulsar el botón correspondiente):

| Permiso | Función |
|---|---|
| `CAMERA` | Botón «Tomar foto» |
| `ACCESS_FINE_LOCATION` | Botón «Ubicación» |
| `ACCESS_COARSE_LOCATION` | Respaldo aproximado |

No declara `INTERNET` (todo es local), ni permisos de almacenamiento (usa el **Photo Picker** nativo).
Si el usuario rechaza un permiso, la app **no se cierra**: desactiva únicamente esa función.

## Documentos de la Práctica 2

- `distribucion/entregable2_privacidad_permisos.pdf` — *Data Safety*, aviso de privacidad y matriz de permisos
- `distribucion/entregable3_ficha_distribucion_privada.pdf` — plan de distribución en Modo Privado
- `distribucion/GUIA_DISTRIBUCION_INTERNA.md` — canal interno y verificación HTTPS
- `distribucion/RELEASE_NOTES_v1.0.md` — notas de la versión
- `Reporte_Tecnico_Practica1.pdf` — reporte de la Práctica 1
