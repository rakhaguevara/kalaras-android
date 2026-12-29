import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project

/** Android library with Compose. The namespace follows the Gradle path, e.g. :core:ui -> ...core.ui. */
class AndroidLibraryPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("com.android.library")
        pluginManager.apply("org.jetbrains.kotlin.plugin.compose")
        extensions.configure(LibraryExtension::class.java) {
            namespace = "com.example.smartcalendar" + path.replace(':', '.')
            compileSdk { version = release(Sdk.COMPILE) }
            defaultConfig.minSdk = Sdk.MIN
            compileOptions.sourceCompatibility = JavaVersion.VERSION_11
            compileOptions.targetCompatibility = JavaVersion.VERSION_11
            buildFeatures.compose = true
        }
        val bom = dependencies.platform(pustaka("androidx-compose-bom"))
        dependencies.add("implementation", bom)
        dependencies.add("implementation", pustaka("androidx-compose-ui"))
        dependencies.add("implementation", pustaka("androidx-compose-material3"))
        Unit
    }
}
