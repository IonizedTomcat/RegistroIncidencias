plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.example.incidencias"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.incidencias"
        minSdk = 30
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // ------------------------------------------------------------------
    // Firma: keystore oficial para la compilación Release
    // (los datos viven en keystore.properties, que NO se sube al repo)
    // ------------------------------------------------------------------
    signingConfigs {
        create("release") {
            val archivo = rootProject.file("keystore.properties")
            // Lectura manual del archivo para no depender de java.util
            // (en Kotlin DSL "java" es la extensión del proyecto)
            val datos: Map<String, String> = if (archivo.exists()) {
                archivo.readLines()
                    .mapNotNull { linea ->
                        val limpia = linea.trim()
                        if (limpia.isEmpty() || limpia.startsWith("#")) {
                            null
                        } else {
                            val partes = limpia.split("=", limit = 2)
                            if (partes.size == 2) partes[0].trim() to partes[1].trim() else null
                        }
                    }
                    .toMap()
            } else {
                emptyMap()
            }

            storeFile = rootProject.file(datos["storeFile"] ?: "release.keystore")
            storePassword = datos["storePassword"]
            keyAlias = datos["keyAlias"]
            keyPassword = datos["keyPassword"]
        }
    }

    buildTypes {
        debug {
            // Modo depuración: sin ofuscar, logs visibles, firma temporal
            isMinifyEnabled = false
            isShrinkResources = false
        }
        release {
            // Modo producción: reducción de código + ofuscación R8
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.junit)
    // org.json real para las pruebas de serialización (en el dispositivo
    // lo trae el propio Android)
    testImplementation("org.json:json:20240303")

    debugImplementation(libs.androidx.compose.ui.tooling)
}
