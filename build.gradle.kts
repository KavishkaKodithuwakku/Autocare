plugins {
    // Firebase සඳහා Google Services plugin එක අර්ථ දැක්වීම.
    // මෙය Module එකේ apply කිරීමට අවසර දීමට apply false තිබිය යුතුය.
    id("com.google.gms.google-services") version "4.4.4" apply false

    // Android Application plugin එක අර්ථ දැක්වීම
    alias(libs.plugins.android.application) apply false

    // Kotlin plugin එක අර්ථ දැක්වීම
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.google.gms.google.services) apply false
}