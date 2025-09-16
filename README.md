# Example project of publishing Gradle Version Catalog

This is an example project of publishing Gradle Version Catalog including BOM dependencies.

## How to publish

```shell
./gradlew publish
```

For local testing, run the following command.

```shell
./gradlew publishToMavenLocal
```

Also, you can generate version catalog TOML file by running the following command.
This TOML file is just for debugging purpose. The actual published version catalog doesn't depend on this file.

```shell
./gradlew generateCatalogAsToml
````

## How to use the published version catalog

Add `versionCatalogs` to `settings.gradle.kts`

```kotlin
dependencyResolutionManagement {
    versionCatalogs {
        create("mylibs") {
            from("com.example.hktechno.catalog:catalog:<version>")
        }
    }
    repositories {
        mavenCentral()
        repository {
            url = uri("https://<your_maven_repository>")
        }
    }
}
```

From `build.gradle.kts`, you can refer to dependencies in the published version catalog.

```kotlin
dependencies {
    implementation(mylibs.spring.springBootStarter)
}
```
