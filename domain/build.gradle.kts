// Contracts between the screens and whatever provides data: repository, clock, AI.
plugins {
    id("kalaras.jvm.library")
}

dependencies {
    api(project(":engine"))
    api(libs.kotlinx.coroutines.core)
}
