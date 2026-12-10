plugins { id("com.android.application") version "8.13.2" }
android {
 namespace = "com.moa.neuraltest"
 compileSdk = 36
 defaultConfig { applicationId = "com.moa.neuraltest"; minSdk = 29; targetSdk = 35; versionCode = 1; versionName = "1"; testInstrumentationRunner = "com.moa.neuraltest.Probe" }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}
dependencies { implementation("com.google.mediapipe:tasks-audio:1.3.0") }
