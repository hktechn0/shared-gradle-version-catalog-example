import org.gradle.api.internal.catalog.AbstractExternalDependencyFactory
import org.gradle.api.internal.catalog.DefaultVersionCatalog
import kotlin.reflect.KClass
import kotlin.reflect.full.memberProperties
import kotlin.reflect.jvm.isAccessible

plugins {
    `version-catalog`
    `maven-publish`
}

group = "com.example.hktechno.catalog"
version = "0.0.1"

catalog {
    versionCatalog {
        // Copy the version catalog from the `mylibs`.
        // But we need to use reflection to access the protected `config` property.
        @Suppress("UNCHECKED_CAST")
        val config = (mylibs::class as KClass<AbstractExternalDependencyFactory>)
            .memberProperties.first { it.name == "config" }
            .let {
                it.isAccessible = true
                it.get(mylibs) as DefaultVersionCatalog
            }

        config.versionAliases.forEach {
            version(it, config.getVersion(it).version.displayName)
        }

        config.libraryAliases.forEach {
            val dependency = config.getDependencyData(it)
            library(it, dependency.group, dependency.name).also { library ->
                if (dependency.versionRef != null) {
                    library.versionRef(dependency.versionRef!!)
                } else {
                    library.version(dependency.version.displayName)
                }
            }
        }

        config.pluginAliases.forEach {
            val dependency = config.getPlugin(it)
            plugin(it, dependency.id).also { plugin ->
                if (dependency.versionRef != null) {
                    plugin.versionRef(dependency.versionRef!!)
                } else {
                    plugin.version(dependency.version.displayName)
                }
            }
        }

        config.bundleAliases.forEach {
            bundle(it, config.getBundle(it).components)
        }
    }
}

tasks.generateCatalogAsToml {
    outputFile.set(file("${project.projectDir}/mylibs.versions.toml"))
}

publishing {
    repositories {
        maven {
            // name = "github-packages"
            // url = uri("https://maven.pkg.github.com/hktechn0/mvn")
        }
    }
    publications {
        create<MavenPublication>("mavenVersionCatalog") {
            from(components["versionCatalog"])
        }
    }
}
