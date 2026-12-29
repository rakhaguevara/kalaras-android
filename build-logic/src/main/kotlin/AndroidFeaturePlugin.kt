import org.gradle.api.Plugin
import org.gradle.api.Project

/**
 * One screen or group of screens. A feature sees the domain, the engine and the core modules,
 * never :data (outside tests, via :core:testing) or another feature.
 */
class AndroidFeaturePlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("kalaras.android.library")

        listOf(":domain", ":engine", ":core:ui", ":core:mvvm").forEach {
            dependencies.add("implementation", dependencies.project(mapOf("path" to it)))
        }
        dependencies.add("implementation", dependencies.platform(pustaka("koin-bom")))
        listOf(
            "koin-androidx-compose",
            "androidx-lifecycle-runtime-compose",
            "kotlinx-coroutines-android",
        ).forEach { dependencies.add("implementation", pustaka(it)) }

        // ViewModel tests run on the JVM against the demo data.
        dependencies.add("testImplementation", dependencies.project(mapOf("path" to ":core:testing")))
        Unit
    }
}
