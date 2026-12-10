plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.spotapp.personal"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.spotapp.personal"
        minSdk = 26
        targetSdk = 36
        versionCode = 2
        versionName = "2.0.0"
    }

    // The upload key lives only in CI secrets. Nothing secret is stored in this file.
    // CI passes SPOT_UPLOAD_KEYSTORE (path), SPOT_UPLOAD_STORE_PASSWORD, SPOT_UPLOAD_KEY_ALIAS, SPOT_UPLOAD_KEY_PASSWORD.
    val keystorePath = System.getenv("SPOT_UPLOAD_KEYSTORE")
    // Test builds ("Build Spot APK") are signed with one fixed test key, so a new test build installs over the old one.
    // This key is only for testing and is not the upload key. CI passes SPOT_TEST_KEYSTORE_FILE (path) and SPOT_TEST_KEY_PASSWORD.
    // Without them the debug build still works, but with a one-off key that cannot be installed over an older build.
    val testKeystorePath = System.getenv("SPOT_TEST_KEYSTORE_FILE")
    signingConfigs {
        if (!testKeystorePath.isNullOrBlank()) {
            create("spotTest") {
                storeFile = file(testKeystorePath)
                storePassword = System.getenv("SPOT_TEST_KEY_PASSWORD")
                keyAlias = "spottest"
                keyPassword = System.getenv("SPOT_TEST_KEY_PASSWORD")
            }
        }
        if (!keystorePath.isNullOrBlank()) {
            create("release") {
                storeFile = file(keystorePath)
                storePassword = System.getenv("SPOT_UPLOAD_STORE_PASSWORD")
                keyAlias = System.getenv("SPOT_UPLOAD_KEY_ALIAS")
                keyPassword = System.getenv("SPOT_UPLOAD_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        getByName("debug") {
            if (!testKeystorePath.isNullOrBlank()) signingConfig = signingConfigs.getByName("spotTest")
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            isDebuggable = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            if (!keystorePath.isNullOrBlank()) signingConfig = signingConfigs.getByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
        freeCompilerArgs += listOf(
            "-opt-in=androidx.compose.material3.ExperimentalMaterial3Api",
            "-opt-in=androidx.compose.foundation.layout.ExperimentalLayoutApi"
        )
    }
    buildFeatures { compose = true }
    composeOptions { kotlinCompilerExtensionVersion = "1.5.14" }
    packaging { resources.excludes += "/META-INF/{AL2.0,LGPL2.1}" }
}

// Same library versions as the Tend Android app, which is known to build on GitHub.
dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.3")
    implementation("androidx.activity:activity-compose:1.9.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")

    implementation(platform("androidx.compose:compose-bom:2024.06.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui-tooling-preview")
    debugImplementation("androidx.compose.ui:ui-tooling")
}
