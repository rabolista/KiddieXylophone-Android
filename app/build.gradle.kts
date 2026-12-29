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

// Real AdMob IDs live only in admob.properties. Debug builds ignore them.
val admobPropertiesFile = rootProject.file("admob.properties")
val admobProperties = Properties()
if (admobPropertiesFile.exists()) {
    admobProperties.load(FileInputStream(admobPropertiesFile))
}

val googleTestAppId = "ca-app-pub-3940256099942544~3347511713"
val googleTestBannerId = "ca-app-pub-3940256099942544/6300978111"
val releaseAdmobAppId = admobProperties.getProperty("admobAppId")?.trim().orEmpty()
val releaseBannerAdUnitId = admobProperties.getProperty("bannerAdUnitId")?.trim().orEmpty()

fun isGoogleTestAdId(id: String): Boolean = id.contains("3940256099942544")

fun requireReleaseAdMobIds() {
    val problems = mutableListOf<String>()
    if (releaseAdmobAppId.isEmpty()) {
        problems += "admobAppId is missing"
    } else if (isGoogleTestAdId(releaseAdmobAppId) || !releaseAdmobAppId.startsWith("ca-app-pub-") || !releaseAdmobAppId.contains("~")) {
        problems += "admobAppId is not a real AdMob app ID"
    }
    if (releaseBannerAdUnitId.isEmpty()) {
        problems += "bannerAdUnitId is missing"
    } else if (isGoogleTestAdId(releaseBannerAdUnitId) || !releaseBannerAdUnitId.startsWith("ca-app-pub-") || !releaseBannerAdUnitId.contains("/")) {
        problems += "bannerAdUnitId is not a real AdMob banner ad unit ID"
    }
    if (problems.isNotEmpty()) {
        throw GradleException(
            "Release builds need real AdMob IDs in admob.properties. " +
                problems.joinToString("; ") +
                ". Debug builds use Google's public test IDs. " +
                "Do not invent IDs, and do not ship Google test IDs.",
        )
    }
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
        versionCode = 2
        versionName = "7.1"
        manifestPlaceholders["admobAppId"] = googleTestAppId
        buildConfigField("String", "ADMOB_BANNER_AD_UNIT_ID", "\"$googleTestBannerId\"")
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
        debug {
            manifestPlaceholders["admobAppId"] = googleTestAppId
            buildConfigField("String", "ADMOB_BANNER_AD_UNIT_ID", "\"$googleTestBannerId\"")
        }
        release {
            isMinifyEnabled = false
            manifestPlaceholders["admobAppId"] = releaseAdmobAppId.ifEmpty { "missing-admob-app-id" }
            buildConfigField(
                "String",
                "ADMOB_BANNER_AD_UNIT_ID",
                "\"${releaseBannerAdUnitId.ifEmpty { "missing-banner-ad-unit-id" }}\"",
            )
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

tasks.configureEach {
    val releaseTask = name == "assembleRelease" ||
        name == "bundleRelease" ||
        name == "packageRelease" ||
        name.startsWith("assembleRelease") ||
        name.startsWith("bundleRelease")
    if (releaseTask) {
        doFirst { requireReleaseAdMobIds() }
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
    // Families Self-Certified Ads SDK Program: play-services-ads 19.0.0 or later.
    // 25.5.0 is the newest release whose Kotlin metadata still compiles with this
    // project's Kotlin 2.2.21. 25.6.0 was built with Kotlin 2.4 metadata.
    implementation("com.google.android.gms:play-services-ads:25.5.0")
    debugImplementation("androidx.compose.ui:ui-tooling")
    testImplementation("junit:junit:4.13.2")
}
