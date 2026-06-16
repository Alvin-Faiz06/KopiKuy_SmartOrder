plugins {
    alias(libs.plugins.android.application) apply false
    // Ganti baris yang error dengan ini:
    id("org.jetbrains.kotlin.android") version "2.0.0" apply false
    alias(libs.plugins.kotlin.compose) apply false

    id("com.google.gms.google-services") version "4.4.2" apply false
}

