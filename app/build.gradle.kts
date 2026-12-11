import com.android.build.api.artifact.SingleArtifact
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {
    namespace = "com.promedio.app"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.promedio.app"
        minSdk = 26
        targetSdk = 37
        versionCode = 5
        versionName = "2.0"
        // ML Kit trae librerías nativas: solo se incluyen las de celulares (ARM) para aligerar el APK.
        ndk { abiFilters += listOf("arm64-v8a", "armeabi-v7a") }
    }

    signingConfigs {
        create("release") {
            // Se lee desde keystore.properties (no versionado). Si no existe, el release se firma con la clave debug.
            val propsFile = rootProject.file("keystore.properties")
            if (propsFile.exists()) {
                val props = Properties().apply { propsFile.inputStream().use { load(it) } }
                storeFile = rootProject.file(props.getProperty("storeFile"))
                storePassword = props.getProperty("storePassword")
                keyAlias = props.getProperty("keyAlias")
                keyPassword = props.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            ndk { abiFilters += "x86_64" } // emuladores
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // Con keystore.properties se firma con tu clave; si no, con la clave debug para que el APK sea instalable.
            signingConfig = if (rootProject.file("keystore.properties").exists()) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    // El APK se reparte como descarga directa: comprimir las librerías nativas lo reduce a menos de la mitad.
    packaging {
        jniLibs.useLegacyPackaging = true
    }

    buildFeatures {
        compose = true
        buildConfig = true // versión en "Acerca de"
    }
}

// Las pruebas de seguridad revisan el manifest final de release y si R8 está activo.
class DatosDeRelease(
    @get:InputFile @get:PathSensitive(PathSensitivity.NONE) val manifest: Provider<RegularFile>,
    @get:Input val minificado: Boolean,
    @get:Internal val raiz: String,
) : CommandLineArgumentProvider {
    override fun asArguments() = listOf(
        "-Dpromedio.manifest=${manifest.get().asFile}", "-Dpromedio.minificado=$minificado", "-Dpromedio.raiz=$raiz",
    )
}

androidComponents {
    onVariants(selector().withBuildType("release")) { v ->
        val datos = DatosDeRelease(
            v.artifacts.get(SingleArtifact.MERGED_MANIFEST), android.buildTypes.getByName("release").isMinifyEnabled, "$rootDir",
        )
        tasks.withType<Test>().configureEach { jvmArgumentProviders += datos }
    }
}

// La prueba de "sin registros" lee el código de todos los módulos.
tasks.withType<Test>().configureEach {
    inputs.files(listOf("app", "data", "domain", "widget").map { fileTree("$rootDir/$it/src/main") })
        .withPropertyName("codigo").withPathSensitivity(PathSensitivity.RELATIVE)
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(project(":domain"))
    // Solo para armar el APK y el grafo de Hilt: el código de :app usa las interfaces de :domain.
    implementation(project(":data"))
    implementation(project(":widget"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.navigation.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.compose.material.icons.extended)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(libs.hilt.android)
    implementation(libs.androidx.hilt.viewmodel.compose)
    ksp(libs.hilt.compiler)

    testImplementation(libs.junit)
}
