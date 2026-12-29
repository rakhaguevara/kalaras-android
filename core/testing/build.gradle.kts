// Shared setup for ViewModel tests. Only used with testImplementation.
plugins {
    id("kalaras.jvm.library")
}

dependencies {
    api(project(":data"))
    api(libs.junit)
    api(libs.kotlinx.coroutines.test)
}
