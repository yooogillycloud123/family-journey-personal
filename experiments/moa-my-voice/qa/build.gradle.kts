plugins {
    id("com.android.application") version "9.2.1"
    id("org.jetbrains.kotlin.android") version "2.4.0"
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
    sourceSets.getByName("main").java.srcDirs("../android", "build/generated/whisper-java")
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}
dependencies {
    implementation("com.google.mlkit:genai-speech-recognition:1.0.0-alpha2")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
}

kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }
