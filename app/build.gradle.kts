
plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.aquamind" // Or your actual namespace
    compileSdk = 36 // Or your actual compile SDK

    defaultConfig {
        applicationId = "com.example.aquamind"
        minSdk = 24 // Or your actual min SDK
        targetSdk = 36 // Or your actual target SDK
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
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8 // Or your desired Java version
        targetCompatibility = JavaVersion.VERSION_1_8 // Or your desired Java version
    }
    // If using Kotlin:
    // kotlinOptions {
    //     jvmTarget = "1.8"
    // }
}

dependencies {
    // Default dependencies usually present
    implementation(libs.appcompat) // Or the direct string "androidx.appcompat:appcompat:X.Y.Z"
    implementation(libs.material)  // Or "com.google.android.material:material:X.Y.Z"
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")

    // << --- ADD YOUR DEPENDENCY HERE --- >>
    implementation("androidx.preference:preference:1.2.1")

    // Test dependencies
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit) // This might be libs.androidx.test.ext.junit depending on your toml file
    androidTestImplementation(libs.espresso.core)
}
