plugins {
    // This plugin is standard for Android applications
    id("com.android.application")

    // Kotlin-specific plugins might be needed if you use Kotlin code alongside Java
    // If you plan to use Kotlin, uncomment the following line:
    // id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.maxillocare"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.maxillocare"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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

    // Setting Java compatibility
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }

    // Enabling View Binding for easier XML view access
    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    // Core Android UI & Compatibility
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.cardview:cardview:1.0.0")
    implementation("androidx.recyclerview:recyclerview:1.3.2")

    // Networking (Retrofit) and Logging
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.11.0")

    // Gson for JSON parsing
    implementation("com.google.code.gson:gson:2.10.1")

    // Image loading (Glide)
    implementation("com.github.bumptech.glide:glide:4.16.0")
    implementation(libs.androidx.activity)
    // Note: In Kotlin DSL, annotationProcessor is replaced by kapt (if Kotlin is used),
    // but we use 'annotationProcessor' here since your app code is Java.
    // If you use Kotlin, you must apply the 'kotlin-kapt' plugin at the top and change this to 'kapt(...)'
    annotationProcessor("com.github.bumptech.glide:compiler:4.16.0")

    // Android Architecture Components (AAC) - Lifecycle
    implementation("androidx.lifecycle:lifecycle-viewmodel:2.7.0")
    implementation("androidx.lifecycle:lifecycle-livedata:2.7.0")

    // Testing
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
}
