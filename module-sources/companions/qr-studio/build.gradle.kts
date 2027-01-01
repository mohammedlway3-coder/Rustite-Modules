plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
 namespace = "dev.rustite.companion.qrstudio"
 compileSdk = 35
 defaultConfig { applicationId = "dev.rustite.companion.qrstudio"; minSdk = 26; targetSdk = 35; versionCode = 1; versionName = "1.0.0" }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}
dependencies { implementation("com.journeyapps:zxing-android-embedded:4.3.0") }
