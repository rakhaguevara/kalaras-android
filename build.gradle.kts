// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    // Declaring kotlin-jvm here also lifts AGP's built-in Kotlin (2.2.10) to the catalog version,
    // which supabase-kt needs (it is compiled against Kotlin 2.4).
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.google.services) apply false
}
