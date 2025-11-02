plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)

    // 🔴 Google Services Plugin එක මෙහිදී Apply කරයි
    id("com.google.gms.google-services")
}

android {
    namespace = "com.example.autocare"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.autocare"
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
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
}

dependencies {

    // Core Dependencies
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)

    // Test Dependencies
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    // 🔴 FIREBASE DEPENDENCIES START

    // Firebase BOM (Bill of Materials) - මෙය භාවිතා කිරීමෙන් versions එකම තබා ගැනීමට උපකාරී වේ
    implementation(platform("com.google.firebase:firebase-bom:33.1.0"))

    // Firebase Authentication Kotlin Extensions (Auth)
    implementation("com.google.firebase:firebase-auth-ktx")

    // Cloud Firestore Kotlin Extensions (Database)
    implementation("com.google.firebase:firebase-firestore-ktx")

    // 🔴 FIREBASE DEPENDENCIES END
}