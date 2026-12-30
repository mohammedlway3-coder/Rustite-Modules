plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "dev.rustite.modules.calculator"
    compileSdk = 35

    defaultConfig {
        applicationId = "dev.rustite.modules.calculator"
        minSdk = 26
        targetSdk = 35
        versionCode = providers.gradleProperty("moduleVersionCode").orNull?.toIntOrNull() ?: 1
        versionName = providers.gradleProperty("moduleVersion").orNull ?: "1.0.0"
    }

    signingConfigs {
        create("release") {
            storeFile = file(System.getenv("RUSTITE_ANDROID_KEYSTORE_PATH") ?: "missing.jks")
            storePassword = System.getenv("RUSTITE_ANDROID_KEYSTORE_PASSWORD")
            keyAlias = System.getenv("RUSTITE_ANDROID_KEY_ALIAS")
            keyPassword = System.getenv("RUSTITE_ANDROID_KEY_PASSWORD")
        }
    }

    buildTypes {
        getByName("release") {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}


dependencies {
    testImplementation("junit:junit:4.13.2")
}
