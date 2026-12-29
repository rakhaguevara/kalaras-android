plugins {
    alias(libs.plugins.google.services) apply false
    alias(libs.plugins.android.application) apply false
    // Also lifts AGP's built-in Kotlin to the catalog version.
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
}

tasks.register("periksa") {
    group = "verification"
    description = "All unit tests and the debug APK."
    dependsOn(":engine:test", ":app:testDebugUnitTest", ":app:assembleDebug")
}
