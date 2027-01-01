plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
    sourceSets.getByName("main").java.srcDir("../sdk/src/main/java")
 namespace = "dev.rustite.companion.voicenotes"
 compileSdk = 35
 defaultConfig { applicationId = "dev.rustite.companion.voicenotes"; minSdk = 26; targetSdk = 35; versionCode = providers.gradleProperty("moduleVersionCode").orNull?.toInt() ?: 1; versionName = providers.gradleProperty("moduleVersion").orNull ?: "1.0.0" }
 signingConfigs { create("release") { storeFile = file(System.getenv("RUSTITE_ANDROID_KEYSTORE_PATH") ?: "missing-rustite-keystore"); storePassword = System.getenv("RUSTITE_ANDROID_KEYSTORE_PASSWORD"); keyAlias = System.getenv("RUSTITE_ANDROID_KEY_ALIAS"); keyPassword = System.getenv("RUSTITE_ANDROID_KEY_PASSWORD") } }
 buildTypes { getByName("release") { signingConfig = signingConfigs.getByName("release"); isMinifyEnabled = false } }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}
dependencies { implementation("androidx.core:core:1.15.0") }
