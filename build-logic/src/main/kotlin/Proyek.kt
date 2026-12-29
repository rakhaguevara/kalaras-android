import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension

/** SDK levels shared by every Android module, including :app. */
object Sdk {
    const val COMPILE = 37
    const val MIN = 26
}

internal val Project.libs: VersionCatalog
    get() = extensions.getByType(VersionCatalogsExtension::class.java).named("libs")

internal fun Project.pustaka(alias: String) = libs.findLibrary(alias).get()
