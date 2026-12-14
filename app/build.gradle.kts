plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.mordy.q6music"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.mordy.q6music"
        minSdk = 23
        targetSdk = 32
        versionCode = 1
        versionName = "1.0"
    }
}
