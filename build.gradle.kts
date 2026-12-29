// Plugin versions are declared once here; shared module setup lives in build-logic.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    // Also lifts AGP's built-in Kotlin to the catalog version.
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
}

/** `./gradlew test` runs every module; this also gives the debug APK. */
tasks.register("periksa") {
    group = "verification"
    description = "All unit tests and the debug APK."
    dependsOn(":engine:test", ":domain:test", ":data:test", ":app:assembleDebug")
    listOf("kalender", "beban", "tambah", "tugas", "profil").forEach { dependsOn(":feature:$it:testDebugUnitTest") }
}
