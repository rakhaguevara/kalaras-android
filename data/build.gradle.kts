// Implementations of :domain. Only :app (and feature tests) may depend on this.
plugins {
    id("kalaras.jvm.library")
    alias(libs.plugins.kotlin.serialization)
}

dependencies {
    api(project(":domain"))
    implementation(libs.kotlinx.serialization.json)
    api(platform(libs.koin.bom))
    api(libs.koin.core)
}
