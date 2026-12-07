plugins {
    id("com.android.application") version "8.9.2"
    id("org.jetbrains.kotlin.android") version "2.1.20"
}
android {
    namespace = "com.juhyeon.myvoice.qa"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.juhyeon.myvoice.qa"
        minSdk = 29
        targetSdk = 35
        versionCode = 1
        versionName = "QA-only"
    }
    sourceSets.getByName("main").java.srcDirs("../android")
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    implementation("com.google.mlkit:genai-speech-recognition:1.0.0-alpha2")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
}
