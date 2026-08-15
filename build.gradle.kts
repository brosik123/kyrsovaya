plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.kyrsovayawork"
    compileSdk = 36 // Исправлено на версию 36 для совместимости

    defaultConfig {
        applicationId = "com.example.kyrsovayawork"
        minSdk = 24
        targetSdk = 36 // Исправлено на версию 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures {

        viewBinding = true

    }


    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)

    // БИБЛИОТЕКИ ДЛЯ ЛОКАЛЬНОЙ БАЗЫ ДАННЫХ ROOM
    implementation("androidx.room:room-runtime:2.6.1")
    annotationProcessor("androidx.room:room-compiler:2.6.1")
}
