@Suppress("DSL_SCOPE_VIOLATION")
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "ander.somnus.wear"
    compileSdk = 36

    defaultConfig {
        applicationId = "ander.somnus.wear"
        minSdk = 30
        targetSdk = 32
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }

    buildFeatures {
        compose = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.1"
    }

    useLibrary("wear-sdk")
}
// wear/build.gradle.kts

// ... (tus bloques 'plugins' y 'android' están bien) ...

dependencies {
    implementation(libs.play.services.wearable)

    // --- DEPENDENCIAS DE COMPOSE PARA WEAR OS ---
    // Hemos eliminado el 'bom' (platform) del teléfono que causaba conflictos.
    // Definimos las versiones de Wear Compose explícitamente.
    implementation("androidx.wear.compose:compose-material:1.5.4")
    implementation("androidx.wear.compose:compose-foundation:1.5.4")

    // Usamos las dependencias 'ui' y 'activity' base (necesarias)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.activity.compose)

    // Dependencias de vista previa de Wear
    implementation(libs.androidx.wear.tooling.preview)
    implementation(libs.androidx.core.splashscreen)

    // --- DEPENDENCIAS DE LÓGICA DE SOMNUS ---
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-guava:1.8.0")
    implementation("androidx.datastore:datastore-preferences:1.1.1")
    implementation("androidx.lifecycle:lifecycle-service:2.8.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.1")
    implementation("androidx.health.connect:connect-client:1.1.0-alpha07")

    // --- PRUEBAS ---
    // El BOM está bien aquí en 'androidTest'
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    // --- LÍNEAS PROBLEMÁTICAS ELIMINADAS ---
    // implementation(platform(libs.androidx.compose.bom)) // <-- ELIMINADA DE 'implementation'
    // implementation(libs.androidx.compose.ui.graphics) // <-- Redundante o traída por 'ui'
    // implementation(libs.androidx.compose.foundation) // <-- ELIMINADA (reemplazada por wear-foundation)
}