plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

val signingStoreFile = System.getenv("AURORA_KEYSTORE_FILE")
val signingStorePassword = System.getenv("AURORA_KEYSTORE_PASSWORD")
val signingKeyAlias = System.getenv("AURORA_KEY_ALIAS")
val signingKeyPassword = System.getenv("AURORA_KEY_PASSWORD")

android {
    namespace = "com.aurora.tradinganalyzer"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.aurora.tradinganalyzer"
        minSdk = 24
        targetSdk = 35
        versionCode = 3
        versionName = "1.2.0"
    }

    signingConfigs {
        create("release") {
            if (!signingStoreFile.isNullOrBlank()) storeFile = file(signingStoreFile)
            if (!signingStorePassword.isNullOrBlank()) storePassword = signingStorePassword
            if (!signingKeyAlias.isNullOrBlank()) keyAlias = signingKeyAlias
            if (!signingKeyPassword.isNullOrBlank()) keyPassword = signingKeyPassword
        }
    }

    buildTypes {
        debug { }
        release {
            isMinifyEnabled = false
            if (!signingStoreFile.isNullOrBlank()) signingConfig = signingConfigs.getByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
