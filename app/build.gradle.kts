import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.wizlabs.photofit"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.wizlabs.photofit"
        minSdk = 26
        targetSdk = 36
        versionCode = 5
        versionName = "1.4.0"
        // Ship only English resources (drops dozens of unused library translations).
        resourceConfigurations += listOf("en", "hi", "es", "pt-rBR", "in", "ar", "ru", "tr", "vi", "fr", "en-rXA", "ar-rXB")
    }

    buildTypes {
        debug { isPseudoLocalesEnabled = true }   // en-XA / ar-XB for QA only
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // House rule: local release builds use the common Wiz key (read by absolute path, never copied or printed);
            // CI uses the KEYSTORE_* GitHub secrets.
            val ks = System.getenv("KEYSTORE_FILE")
            if (!ks.isNullOrBlank()) {
                signingConfig = signingConfigs.create("release") {
                    storeFile = file(ks)
                    storePassword = System.getenv("KEYSTORE_PASSWORD")
                    keyAlias = System.getenv("KEY_ALIAS")
                    keyPassword = System.getenv("KEY_PASSWORD")
                }
            } else {
                // Evaluated only locally: a Windows path in file() breaks the Linux CI runner.
                val common = file("D:/Claude Code/Key/keystore.properties")
                if (common.exists()) {
                    val props = Properties().apply { common.inputStream().use { load(it) } }
                    // The shared file may hold a path from another machine; then the local release stays unsigned (CI signs).
                    if (file(props.getProperty("storeFile")).exists()) signingConfig = signingConfigs.create("release") {
                        storeFile = file(props.getProperty("storeFile"))
                        storePassword = props.getProperty("storePassword")
                        keyAlias = props.getProperty("keyAlias")
                        keyPassword = props.getProperty("keyPassword")
                    }
                }
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true; buildConfig = true }
    testOptions { unitTests.isReturnDefaultValues = true }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2025.02.00")
    implementation(composeBom)
    // Installs bundled baseline profiles on sideloaded installs too: faster start, smoother first scrolls.
    implementation("androidx.profileinstaller:profileinstaller:1.4.0")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    // Core icon set only (no icons-extended): rarer icons are drawn in code.
    implementation("androidx.compose.material:material-icons-core")
    debugImplementation("androidx.compose.ui:ui-tooling")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.exifinterface:exifinterface:1.4.0")
    implementation("androidx.core:core-splashscreen:1.0.1")
    // Play In-App Updates and In-App Review (Java artifacts, used by com.wizlabs.update).
    // Pin the cached fragment 1.8.6 (play-services-basement wants 1.1.0, which is not in the offline cache).
    implementation("androidx.fragment:fragment:1.8.6")
    implementation("com.google.android.play:app-update-ktx:2.1.0")
    implementation("com.google.android.play:review:2.0.2")

    // On-device ML Kit through Google Play services ("thin" clients): the models are fetched once by Play
    // services and run on the phone. Keeps the APK small (the bundled selfie model alone is ~21 MB per ABI)
    // and the app itself needs no INTERNET permission.
    implementation("com.google.android.gms:play-services-mlkit-subject-segmentation:16.0.0-beta1")
    implementation("com.google.android.gms:play-services-mlkit-face-detection:17.1.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.9.0")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
}
