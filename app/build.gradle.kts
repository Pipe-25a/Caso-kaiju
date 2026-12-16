import java.util.Properties

val localProperties = Properties().apply {
    val localPropertiesFile = rootProject.file("local.properties")
    if (localPropertiesFile.exists()) {
        localPropertiesFile.inputStream().use { load(it) }
    }
}

// Credenciales de firma: se leen (en este orden) de local.properties, de variables de
// entorno o de ~/.gradle/gradle.properties. Nunca se escriben en el repositorio.
fun credencial(nombre: String): String? =
    localProperties.getProperty(nombre)
        ?: System.getenv(nombre)
        ?: providers.gradleProperty(nombre).orNull

val nombreKeystore = credencial("KEYSTORE_FILE") ?: "Kaiju.jks"
val archivoKeystore = File(nombreKeystore).let { if (it.isAbsolute) it else File(rootDir, nombreKeystore) }
val storePasswordFirma = credencial("KEYSTORE_PASSWORD")
val aliasFirma = credencial("KEY_ALIAS")
val keyPasswordFirma = credencial("KEY_PASSWORD")
val firmaDisponible = archivoKeystore.exists() &&
        !storePasswordFirma.isNullOrBlank() &&
        !aliasFirma.isNullOrBlank() &&
        !keyPasswordFirma.isNullOrBlank()

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    jacoco
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

android {
    namespace = "com.datacore.kaijuapp"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.datacore.kaijuapp"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        val emulatorUrl = localProperties.getProperty("BASE_URL_EMULATOR") ?: "http://10.0.2.2:8080/api/v1/"
        val serverUrl = localProperties.getProperty("BASE_URL_SERVER") ?: "http://34.229.47.180:8080/api/v1/"
        val baseUrl = localProperties.getProperty("BASE_URL") ?: serverUrl

        buildConfigField("String", "BASE_URL_EMULATOR", "\"$emulatorUrl\"")
        buildConfigField("String", "BASE_URL_SERVER", "\"$serverUrl\"")
        buildConfigField("String", "BASE_URL", "\"$baseUrl\"")
    }

    signingConfigs {
        if (firmaDisponible) {
            create("release") {
                storeFile = archivoKeystore
                storePassword = storePasswordFirma
                keyAlias = aliasFirma
                keyPassword = keyPasswordFirma
            }
        }
    }

    buildTypes {
        debug {
            enableUnitTestCoverage = true
        }
        release {
            if (firmaDisponible) {
                signingConfig = signingConfigs.getByName("release")
            } else {
                logger.warn(
                    "AVISO: faltan credenciales o el keystore; el APK release saldrá SIN firmar. " +
                            "Revisa local.properties.example."
                )
            }
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation("androidx.compose.material:material-icons-extended")
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.0")
    implementation("androidx.navigation:navigation-compose:2.9.8")
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    testImplementation("io.mockk:mockk:1.13.13")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0")
    ksp(libs.androidx.room.compiler)
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
    implementation("io.coil-kt:coil-compose:2.7.0")
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}

// ---------- Cobertura del código lógico (JaCoCo) ----------
// Uso: ./gradlew :app:jacocoLogica
// Informe: app/build/reports/jacoco/jacocoLogica/html/index.html
// Se mide la lógica (model, viewmodel, repository y data). La interfaz Compose no entra,
// ni el código de arranque que necesita un dispositivo, ni los datos de ejemplo.
val clasesLogica = files(
    listOf(
        "intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes",
        "tmp/kotlin-classes/debug"
    ).map { ruta ->
        fileTree(layout.buildDirectory.dir(ruta)) {
            include(
                "com/datacore/kaijuapp/model/**",
                "com/datacore/kaijuapp/viewmodel/**",
                "com/datacore/kaijuapp/repository/**",
                "com/datacore/kaijuapp/data/**"
            )
            exclude(
                "**/*_Impl*",
                "**/DatosDePrueba*",
                "**/ServiceLocator*",
                "**/KaijuDatabase*",
                "**/KaijuApiClient*",
                "**/PokeApiClient*"
            )
        }
    }
)
val datosCobertura = fileTree(layout.buildDirectory) { include("**/testDebugUnitTest.exec") }

tasks.register<JacocoReport>("jacocoLogica") {
    dependsOn("testDebugUnitTest")
    classDirectories.setFrom(clasesLogica)
    sourceDirectories.setFrom(files("src/main/java"))
    executionData.setFrom(datosCobertura)
    reports {
        html.required.set(true)
        xml.required.set(true)
    }
}

// Falla si la cobertura de líneas baja del 80%: ./gradlew :app:jacocoVerificar
tasks.register<JacocoCoverageVerification>("jacocoVerificar") {
    dependsOn("jacocoLogica")
    classDirectories.setFrom(clasesLogica)
    sourceDirectories.setFrom(files("src/main/java"))
    executionData.setFrom(datosCobertura)
    violationRules {
        rule {
            limit {
                counter = "LINE"
                minimum = "0.80".toBigDecimal()
            }
        }
    }
}
