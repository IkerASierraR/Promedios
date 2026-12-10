plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {
    namespace = "com.promedio.app.data"
    compileSdk = 37

    defaultConfig {
        minSdk = 26
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    // Robolectric: las pruebas de Room también corren en la PC, sin emulador.
    testOptions.unitTests.isIncludeAndroidResources = true
}

// Las mismas pruebas corren en la PC (Robolectric) y en el emulador, con los esquemas para probar las migraciones.
androidComponents {
    onVariants { v ->
        (v.hostTests.values + v.deviceTests.values).forEach {
            it.sources.kotlin?.addStaticSourceDirectory("src/compartidas/java")
            it.sources.assets?.addStaticSourceDirectory("$rootDir/schemas")
        }
    }
}

// Windows puede bloquear el SQLite nativo de Robolectric (Control de aplicaciones). Ahí estas pruebas se corren
// en el emulador; en Linux, macOS y CI forman parte de `check`.
if (System.getProperty("os.name").startsWith("Windows") && !providers.gradleProperty("robolectric").isPresent) {
    tasks.withType<Test>().configureEach { enabled = false }
    tasks.named("check") {
        doLast { logger.warn("AVISO: pruebas de :data omitidas en Windows. Córrelas con :data:connectedDebugAndroidTest") }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

ksp {
    arg("room.schemaLocation", "$rootDir/schemas")
}

dependencies {
    implementation(project(":domain"))
    implementation(libs.androidx.core.ktx)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    implementation(libs.androidx.datastore.preferences)

    // Lectura de texto en fotos, con el modelo incluido en el APK: funciona sin internet.
    implementation(libs.mlkit.text.recognition)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.test.junit)
    testImplementation(libs.androidx.room.testing)

    androidTestImplementation(libs.junit)
    androidTestImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.room.testing)
}
