plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "uz.yunka.aoilauncher"
    compileSdk = 34

    defaultConfig {
        applicationId = "uz.yunka.aoilauncher"
        minSdk = 26
        targetSdk = 34
        versionCode = 27
        versionName = "0.17.0"
    }

    signingConfigs {
        create("aoi") {
            storeFile = file("aoi.jks")
            storePassword = "aoilauncher"
            keyAlias = "aoi"
            keyPassword = "aoilauncher"
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("aoi")
        }
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("aoi")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
    }

    ndkVersion = "25.2.9519653"

    externalNativeBuild {
        ndkBuild {
            path = file("src/main/jni/Android.mk")
        }
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.09.00")
    implementation(composeBom)
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("com.google.code.gson:gson:2.11.0")
    implementation("org.apache.commons:commons-compress:1.27.1")
    implementation("org.tukaani:xz:1.10")
}
