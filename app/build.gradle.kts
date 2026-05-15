plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.gramavaxi"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.gramavaxi"
        minSdk = 24
        targetSdk = 34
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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    implementation("androidx.activity:activity-ktx:1.13.0") // Updated
    implementation("androidx.appcompat:appcompat:1.7.1") // Updated
    implementation("androidx.core:core-ktx:1.18.0") // Updated
    implementation("com.google.android.material:material:1.12.0") // Current stable

    // Navigation and Background Tasks
    implementation("androidx.navigation:navigation-fragment-ktx:2.8.0") // Updated for 2026
    implementation("androidx.navigation:navigation-ui-ktx:2.8.0")
    implementation("androidx.work:work-runtime-ktx:2.10.0") // Updated

    // AI and Lifecycle
    implementation("com.google.ai.client.generativeai:generativeai:0.9.0") // Recommended for Gemini 3.1
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.10.0") // Updated
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.10.0") // Updated
}