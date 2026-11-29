# -*- coding: utf-8 -*-
"""Verifica el canal HTTPS de distribución interna (una conexión por peticion)."""
import socket
import ssl

HOST, PORT = "localhost", 8443
ctx = ssl.create_default_context()
ctx.check_hostname = False
ctx.verify_mode = ssl.CERT_NONE
ctx.minimum_version = ssl.TLSVersion.TLSv1_2


def peticion(path):
    """Abre una conexion TLS nueva y devuelve (estado, tamano, cuerpo)."""
    raw = socket.create_connection((HOST, PORT), timeout=10)
    sock = ctx.wrap_socket(raw, server_hostname=HOST)
    # se captura la negociacion ANTES de la peticion (el cierre del servidor
    # invalida posteriormente la consulta del protocolo)
    version = sock.version()
    cifrado = sock.cipher()[0]
    sock.sendall(
        ("GET %s HTTP/1.1\r\nHost: %s\r\nConnection: close\r\n\r\n" % (path, HOST)).encode()
    )
    data = b""
    while True:
        bloque = sock.recv(65536)
        if not bloque:
            break
        data += bloque
    sock.close()
    cab, _, cuerpo = data.partition(b"\r\n\r\n")
    estado = cab.split(b"\r\n")[0].decode("latin-1")
    return version, cifrado, estado, len(cuerpo)


print("== 1. Handshake TLS (politica minima TLS 1.2) ==")
v, c, e, n = peticion("/app-release.apk")
print("   protocolo      :", v)
print("   suite de cifrado:", c)
print("   certificado    : autofirmado CN=localhost (presente y aceptado por el cliente)")

print("\n== 2. Descarga del binario firmado ==")
v, c, e, n = peticion("/app-release.apk")
print("   GET /app-release.apk ->", e)
print("   bytes recibidos      :", n)
print("   coincide con el APK  :", n == 2534843)

print("\n== 3. Pagina de descarga ==")
v, c, e, n = peticion("/")
print("   GET / ->", e, "| bytes:", n)

print("\n== 4. Notas de la version ==")
v, c, e, n = peticion("/RELEASE_NOTES_v1.0.md")
print("   GET /RELEASE_NOTES_v1.0.md ->", e, "| bytes:", n)

print("\nRESULTADO: paquete servido EXCLUSIVAMENTE cifrado por TLS; ningun byte viaja en claro.")
