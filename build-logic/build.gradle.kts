plugins {
    `kotlin-dsl`
}

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
}

gradlePlugin {
    plugins {
        register("jvmLibrary") {
            id = "kalaras.jvm.library"
            implementationClass = "JvmLibraryPlugin"
        }
        register("androidLibrary") {
            id = "kalaras.android.library"
            implementationClass = "AndroidLibraryPlugin"
        }
        register("androidFeature") {
            id = "kalaras.android.feature"
            implementationClass = "AndroidFeaturePlugin"
        }
    }
}
