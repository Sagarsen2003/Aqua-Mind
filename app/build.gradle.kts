plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.aquamind"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.aquamind"
        minSdk = 24
        targetSdk = 36
        versionCode = 3
        versionName = "2.0.1"
    }
    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    testOptions.unitTests {
        isIncludeAndroidResources = true
        all {
            it.maxHeapSize = "1g"
            it.systemProperty("robolectric.dependency.repo.url", "https://repo.maven.apache.org/maven2")
        }
    }
}

dependencies {
    coreLibraryDesugaring(libs.desugar)
    implementation(libs.activity)
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
}
