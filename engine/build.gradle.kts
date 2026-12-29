import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Pure Kotlin rule engine. Must not depend on Android or supabase-kt (PTD-Mobile section 4.1),
// so its JUnit tests run on the JVM without an emulator.
plugins {
    alias(libs.plugins.kotlin.jvm)
}

java {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_11
    }
}

dependencies {
    testImplementation(libs.junit)
}
