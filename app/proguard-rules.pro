# =====================================================================
#  Reglas R8 / ProGuard para la compilación RELEASE
# =====================================================================

# Atributos necesarios para trazas de errores legibles y para la
# serialización JSON (firmas de las clases)
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod, SourceFile, LineNumberTable

# --- Modelos de datos serializados a JSON -----------------------------
# Se conservan completos para que R8 NO rompa la serialización de los
# modelos al instalar el paquete Release en el dispositivo físico.
-keep class com.example.incidencias.dominio.Incidencia { *; }
-keep class com.example.incidencias.dominio.Prioridad { *; }
-keep class com.example.incidencias.dominio.Calculo { *; }

# Se conservan los nombres de los campos (org.json los escribe y lee por
# nombre de forma explícita)
-keepclassmembers class com.example.incidencias.dominio.** {
    <fields>;
    <init>(...);
}

# Kotlin
-dontwarn kotlinx.coroutines.**
-keepclassmembers class kotlinx.coroutines.** { *; }
