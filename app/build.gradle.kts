plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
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
    implementation("com.google.android.gms:play-services-location:21.0.1")

    // --- Core Android dependencies ---
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)

    // Maps Dependency (දැනටමත් තිබේ)
    implementation(libs.play.services.maps)

    // 🔴 1. MISSING: Location Services (GPS භාවිතය සඳහා අත්‍යවශ්‍යයි)
    implementation("com.google.android.gms:play-services-location:21.0.1")
    implementation("com.google.firebase:firebase-firestore-ktx")

    // --- Firebase dependencies (using BoM for version control) ---
    implementation(platform("com.google.firebase:firebase-bom:33.4.0"))

    // Firebase services
    implementation("com.google.firebase:firebase-auth-ktx")
    implementation("com.google.firebase:firebase-database-ktx")
    // Firestore KTX (දැනටමත් තිබේ)
    implementation("com.google.firebase:firebase-firestore-ktx")

    // --- Supabase dependencies ---
    implementation("io.github.jan-tennert.supabase:storage-kt:2.0.0")
    implementation("io.github.jan-tennert.supabase:realtime-kt:2.0.0")

    // --- Ktor (used by Supabase) ---
    implementation("io.ktor:ktor-client-android:2.3.7")
    implementation("io.ktor:ktor-client-core:2.3.7")
    implementation("io.ktor:ktor-utils:2.3.7")

    // --- Coil (Image loading) ---
    implementation("io.coil-kt:coil:2.4.0")

    // --- AndroidX Credentials (for Google Sign-In or similar auth) ---
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services.auth)
    implementation(libs.googleid)

    // ⚠️ Note: libs.firebase.firestore is redundant as firebase-firestore-ktx is present with BOM
    implementation(libs.firebase.firestore)

    // --- Testing dependencies ---
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}