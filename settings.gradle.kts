import dev.aga.gradle.versioncatalogs.Generator.generate
import net.pearx.kasechange.toCamelCase

pluginManagement {
    repositories {
        gradlePluginPortal()
    }
}

plugins {
    id("dev.aga.gradle.version-catalog-generator") version "3.2.2"
}

dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }
    versionCatalogs {
        create("mylibs") {
            from(files("gradle/libs.versions.toml"))
        }
        generate("mylibs") {
            fromToml(
                "spring-boot-dependencies",
                "spring-grpc-dependencies",
                "kotest-bom",
                "springdoc-openapi-bom",
                "jooq-bom",
            ) {
                generateBomEntry = true
                generateBomEntryForNestedBoms = false
            }
            fromToml(
                "aws-sdk-kotlin-bom",
            ) {
                // e.g. group: aws.sdk.kotlin => awsSdkKotlin-
                aliasPrefixGenerator = { group, _ -> group.toCamelCase() }
                generateBomEntry = false
                generateBomEntryForNestedBoms = false
            }
        }
    }
}

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")
enableFeaturePreview("STABLE_CONFIGURATION_CACHE")
