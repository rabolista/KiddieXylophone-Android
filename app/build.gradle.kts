import java.io.FileInputStream
import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties()
if (keystorePropertiesFile.exists()) {
    keystoreProperties.load(FileInputStream(keystorePropertiesFile))
}

fun keystoreConfigured(): Boolean {
    if (!keystorePropertiesFile.exists()) return false
    val store = keystoreProperties.getProperty("storeFile")?.trim().orEmpty()
    val alias = keystoreProperties.getProperty("keyAlias")?.trim().orEmpty()
    val storePassword = keystoreProperties.getProperty("storePassword")?.trim().orEmpty()
    val keyPassword = keystoreProperties.getProperty("keyPassword")?.trim().orEmpty()
    if (store.isEmpty() || alias.isEmpty() || storePassword.isEmpty() || keyPassword.isEmpty()) {
        return false
    }
    return rootProject.file(store).isFile
}

android {
    namespace = "com.rabolista.kiddiexylophone"
    // Play's floor for new apps (Aug 31, 2026) is target API 36. Current Jetpack
    // requires compiling against API 37, which AGP 9.1 supports.
    compileSdk = 37

    defaultConfig {
        applicationId = "com.rabolista.kiddiexylophone"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "7.0"
    }

    signingConfigs {
        if (keystoreConfigured()) {
            create("release") {
                storeFile = rootProject.file(keystoreProperties.getProperty("storeFile").trim())
                storePassword = keystoreProperties.getProperty("storePassword")
                keyAlias = keystoreProperties.getProperty("keyAlias").trim()
                keyPassword = keystoreProperties.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            if (keystoreConfigured()) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }

    lint {
        abortOnError = true
        warningsAsErrors = false
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.9.4")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.9.4")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.4")
    implementation(platform("androidx.compose:compose-bom:2026.12.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.datastore:datastore-preferences:1.1.7")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")
    debugImplementation("androidx.compose.ui:ui-tooling")
    testImplementation("junit:junit:4.13.2")
}
