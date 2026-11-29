# Guía de distribución interna — Práctica 2, Actividad 2

**Aplicación:** Registro de Incidencias · `com.example.incidencias` · v1.0 (`versionCode 1`)
**Paquetes:** `app-release.apk` (2.42 MB) y `app-release.aab` (3.03 MB), ambos firmados con el keystore
institucional de la DITI.

El enunciado permite **dos caminos**: *Firebase App Distribution* **o** *servidor web seguro con HTTPS*.
A continuación se describe el que se implementó y los pasos para el que requiere cuenta.

---

## ✅ Canal publicado y verificado (resultado real)

| Concepto | URL activa | Verificación |
|---|---|---|
| **Repositorio** | <https://github.com/IonizedTomcat/RegistroIncidencias> | `HTTP 200` |
| **Release v1.0** (con *Release Notes*) | <https://github.com/IonizedTomcat/RegistroIncidencias/releases/tag/v1.0> | `HTTP 200` |
| **Enlace HTTPS directo de descarga** | <https://github.com/IonizedTomcat/RegistroIncidencias/releases/download/v1.0/app-release.apk> | `HTTP 200` · 2,534,843 bytes · ZIP/`PK` correcto, descargado **sin credenciales** |

> GitHub entrega estos enlaces sobre **HTTPS con certificado de CA de confianza pública**, por lo que los
> evaluadores no ven ningún aviso de certificado (a diferencia del servidor autofirmado local).

**Evidencia de la descarga anónima:**

```
200  2534843   .../releases/download/v1.0/app-release.apk
descargado: 2534843 bytes  (esperado 2534843)   coincide: True
cabecera ZIP/APK: PK       (correcto)
```

**Pendiente únicamente de los evaluadores:** las capturas del correo de invitación y de la instalación en
cada uno de los 3 dispositivos (no es reproducible sin sus equipos).

---

## Opción A (implementada y verificada aquí): servidor HTTPS propio

### 1. Estructura

```
distribucion/
├── app-release.apk                 ← binario a instalar (2.42 MB)
├── app-release.aab                 ← binario para Play / App Distribution (3.03 MB)
├── RELEASE_NOTES_v1.0.md           ← notas de la versión
├── entregable2_*.pdf               ← privacidad y permisos
├── entregable3_*.pdf               ← ficha de distribución privada
└── servidor_https/
    ├── servidor_https.py           ← servidor TLS 1.2 mínimo
    ├── cert.pem                    ← certificado autofirmado (CN=localhost, 365 días)
    └── clave.pem                   ← clave privada (NO se publica en el repositorio)
```

### 2. Puesta en marcha

```bat
cd distribucion\servidor_https
python servidor_https.py 8443
```

Salida esperada:

```
====================================================================
  SERVIDOR HTTPS DE DISTRIBUCION INTERNA - UTC / DITI
====================================================================
  Carpeta publicada : ...\RegistroIncidencias\distribucion
  TLS minimo        : 1.2
  Enlace de descarga: https://localhost:8443/app-release.apk
  Listado           : https://localhost:8443/
====================================================================
```

### 3. Verificación de que viaja cifrado (obligatorio: HTTPS)

```bat
python -c "import ssl,socket; c=ssl.create_default_context(); c.check_hostname=False; c.verify_mode=ssl.CERT_NONE; s=c.wrap_socket(socket.create_connection(('localhost',8443)),server_hostname='localhost'); print('protocolo :',s.version()); print('cifrado   :',s.cipher()[0]); s.close()"
```

Resultado obtenido: **`TLSv1.3`** con cifrado `TLS_AES_256_GCM_SHA384`.

### 4. Para que el enlace sea público

`localhost` sólo es accesible desde esta máquina. Para cumplir con **«URL activa»** hay que publicar la
carpeta en cualquier alojamiento con certificado válido (no autofirmado):

* un servidor institucional con *Let's Encrypt* (certificado CA de confianza pública → sin avisos);
* el alojamiento web de la escuela (cualquier plan con HTTPS);
* o **GitHub Releases** (ver Opción C), que entrega de inmediato un `https://github.com/.../releases/...`.

---

## Opción B: Firebase App Distribution (requiere cuenta Google)

1. Entrar a <https://console.firebase.google.com> y crear (o elegir) un proyecto.
2. En el menú lateral → **Distribuir → App Distribution → Configurar**.
3. En **Aplicaciones** → **Agregar aplicación** → subir `app-release.apk`
   (o registrar la app Android con `com.example.incidencias` y subir el `.aab`).
4. Pestaña **Distribuciones** → **Crear distribución**:
   * **Nota de la versión:** copiar el contenido de `RELEASE_NOTES_v1.0.md`.
   * **Receptores:** los3 correos de los evaluadores (ver plantilla abajo).
5. Enviar. Cada receptor recibe un correo con un **enlace de invitación activo**
   (`https://appdistribution.firebase.google.com/...`) y podrá instalar directamente desde Android.
6. Comprobar en la pestaña **Distribuciones** que figuren los3 aceptados.

> Requisitos: cuenta Google, aplicación Android registrada y los **3 correos reales** de los
> compañeros evaluadores (sólo ellos pueden proporcionarlos).

---

## Opción C: enlace público con GitHub Releases

1. Subir el repositorio al cuenta del alumno.
2. **Releases → Draft a new release** → etiqueta `v1.0`.
3. Adjuntar `app-release.apk` como *asset*.
4. Publicar: entrega una URL pública del tipo
   `https://github.com/<usuario>/RegistroIncidencias/releases/download/v1.0/app-release.apk`
   → **enlace HTTPS directo y activo**, válido para el entregable 1.

---

## Plantilla de invitación a los 3 evaluadores

**Asunto:** Invitación como evaluador interno — Registro de Incidencias v1.0 (Práctica 2, Unidad 3)

```
Hola:

Se te invita como EVALUADOR INTERNO (tester) de la aplicación
"Registro de Incidencias" (com.example.incidencias), versión 1.0,
dentro de la fase de distribución interna de la Práctica 2.

Enlace de descarga e instalación:
    <URL ACTIVA DE FIREBASE APP DISTRIBUTION O HTTPS>

Notas de la versión: ver RELEASE_NOTES_v1.0.md adjunto.

Qué debes hacer y capturar:
 1. Abrir el enlace desde tu teléfono Android.
 2. Autorizar la instalación de origen desconocido si el sistema lo pide.
 3. Abrir la app y registrar una incidencia de prueba
    (título, materiales, horas, tarifa, prioridad).
 4. Probar los botones "Tomar foto" y "Ubicación"; si rechazas el permiso
    la app no debe cerrarse.
 5. Enviar CAPTURA 1 = correo/animación de invitación recibida,
    y CAPTURA 2 = la app ya instalada y abierta en tu equipo.

Nombre del evaluador: ______________________
Correo: ____________________________________
Fecha: ______________________________________

Gracias.
```

**Nota de integridad académica:** las capturas de los3 evaluadores deben ser reales; este paquete no
incluye evidencia de terceros porque depende de sus dispositivos y de sus correos.

---

## Checklist de la Actividad 2

| # | Requisito del enunciado | Estado |
|---|---|---|
| 1 | Proyecto en Firebase App Distribution **o** servidor HTTPS seguro | ✅ Servidor HTTPS implementado y verificado (TLS 1.3) · 📋 pasos de Firebase listos |
| 2 | Binario en modo **Release** subido al canal | ✅ `app-release.apk` + `app-release.aab` firmados |
| 3 | **Release Notes** redactadas | ✅ `RELEASE_NOTES_v1.0.md` |
| 4 | Invitación por correo a **3 evaluadores** | 📋 Plantilla lista — requiere los3 correos reales |
| 5 | Evidencia de invitación recibida y de instalación en los 3 equipos | 🟡 **Procedimiento real verificado** en un entorno de prueba (descarga → MD5 idéntico → instalación → ejecución, ver `evidencia_instalacion_enlaces.md`) · ⬜ faltan las capturas de los **3 compañeros** con sus correos |
