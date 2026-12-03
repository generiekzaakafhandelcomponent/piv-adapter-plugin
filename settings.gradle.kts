rootProject.name = "piv-adapter-plugin"
include(
    "backend",
    "backend:app",
    "backend:plugin",
    "frontend",
)

// Background info https://github.com/gradle/gradle/issues/1697
pluginManagement {
    // cn.lalaki.central has been delisted from the Gradle Plugin Portal's index (its
    // plugin page 404s for every version), even though the plugin-marker POM and
    // implementation artifact are still published and resolvable on Maven Central.
    // Falling back to mavenCentral() lets Gradle resolve it from there instead.
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }

    val ideaExt: String by settings
    val springBootVersion: String by settings
    val springDependencyManagementVersion: String by settings
    val kotlinVersion: String by settings
    val dockerComposePluginVersion: String by settings
    val lalakiCentralVersion: String by settings
    val ktlintVersion: String by settings
    val openApiGeneratorPluginVersion: String by settings

    plugins {
        // Idea
        idea
        id("org.jetbrains.gradle.plugin.idea-ext") version ideaExt

        // Spring
        id("org.springframework.boot") version springBootVersion
        id("io.spring.dependency-management") version springDependencyManagementVersion

        // Kotlin
        kotlin("jvm") version kotlinVersion
        kotlin("plugin.spring") version kotlinVersion
        kotlin("plugin.jpa") version kotlinVersion
        kotlin("plugin.allopen") version kotlinVersion

        // Other
        id("com.avast.gradle.docker-compose") version dockerComposePluginVersion
        id("cn.lalaki.central") version lalakiCentralVersion
        id("org.openapi.generator") version openApiGeneratorPluginVersion

        // Checkstyle
        id("org.jlleitschuh.gradle.ktlint") version ktlintVersion
    }
}
