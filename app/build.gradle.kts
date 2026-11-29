plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.aurora.tradinganalyzer"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.aurora.tradinganalyzer"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0-beta"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}
