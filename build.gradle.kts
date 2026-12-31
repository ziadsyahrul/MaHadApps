plugins {
    alias(libs.plugins.android.application) apply false
    // Tidak dipasang di modul app (AGP 9 sudah mendukung Kotlin), hanya menentukan versi Kotlin.
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
}
