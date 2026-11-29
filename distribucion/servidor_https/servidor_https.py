# -*- coding: utf-8 -*-
"""
Servidor HTTPS para distribución interna de la aplicación.
Práctica 2 · Tema 3.3 · Actividad 2 (opción "servidor web seguro con HTTPS").

Uso:
    python servidor_https.py            # puerto 8443
    python servidor_https.py 443        # otro puerto

Los certificados cert.pem / clave.pem se generan una sola vez con OpenSSL:
    openssl req -x509 -newkey rsa:2048 -keyout clave.pem -out cert.pem \
            -days 365 -nodes -subj "/C=MX/ST=Nayarit/L=Tepic/O=UTC-DITI/CN=localhost"
"""
import http.server
import os
import ssl
import sys
from functools import partial

PUERTO = int(sys.argv[1]) if len(sys.argv) > 1 else 8443
AQUI = os.path.dirname(os.path.abspath(__file__))
RAIZ = os.path.abspath(os.path.join(AQUI, ".."))   # carpeta "distribucion"

# --- política TLS: nunca por debajo de TLS 1.2 (requisito de las tiendas) ---
contexto = ssl.SSLContext(ssl.PROTOCOL_TLS_SERVER)
contexto.minimum_version = ssl.TLSVersion.TLSv1_2
contexto.load_cert_chain(
    certfile=os.path.join(AQUI, "cert.pem"),
    keyfile=os.path.join(AQUI, "clave.pem"),
)

Manejador = partial(http.server.SimpleHTTPRequestHandler, directory=RAIZ)


class Servidor(http.server.ThreadingHTTPServer):
    daemon_threads = True
    allow_reuse_address = True


if __name__ == "__main__":
    with Servidor(("0.0.0.0", PUERTO), Manejador) as servidor:
        servidor.socket = contexto.wrap_socket(servidor.socket, server_side=True)
        print("=" * 68)
        print("  SERVIDOR HTTPS DE DISTRIBUCION INTERNA - UTC / DITI")
        print("=" * 68)
        print("  Carpeta publicada :", RAIZ)
        print("  TLS minimo        : 1.2")
        print("  Enlace de descarga: https://localhost:%d/app-release.apk" % PUERTO)
        print("  Listado           : https://localhost:%d/" % PUERTO)
        print("  (Ctrl+C para detener)")
        print("=" * 68)
        try:
            servidor.serve_forever()
        except KeyboardInterrupt:
            print("\nServidor detenido.")
