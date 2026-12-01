/*
 * Copyright 2026 Ritense BV, the Netherlands.
 *
 * Licensed under EUPL, Version 1.2 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" basis,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

val camundaMockitoVersion: String by project
val kotlinLoggingVersion: String by project
val mockitoKotlinVersion: String by project
val mtlsSslContextVersion: String by project
val okhttpVersion: String by project

plugins {
    id("org.openapi.generator") version "7.28.0"
}

dockerCompose {
    setProjectName("piv-adapter")
    isRequiredBy(project.tasks.test)

    tasks.test {
        useComposeFiles.addAll("$rootDir/docker-resources/docker-compose-base-test.yml", "docker-compose-override.yml")
    }
}

dependencies {
    compileOnly("com.ritense.valtimo:core")
    compileOnly("com.ritense.valtimo:contract")
    compileOnly("com.ritense.valtimo:plugin-valtimo")
    compileOnly("com.ritense.valtimo:value-resolver")

    implementation("com.ritense.valtimoplugins:mTLS-SSLContext:$mtlsSslContextVersion") {
        exclude(group = "org.openapitools", module = "openapi-generator-gradle-plugin")
    }

    // Spring core web functionality
    compileOnly("org.springframework:spring-web")

    // Logging
    compileOnly("io.github.oshai:kotlin-logging-jvm:$kotlinLoggingVersion")

    // Jackson FasterXML
    compileOnly("com.fasterxml.jackson.module:jackson-module-kotlin")

    // Apache HTTP Client
    implementation("org.apache.httpcomponents.core5:httpcore5")
    implementation("org.apache.httpcomponents.client5:httpclient5")

    // Testing
    testImplementation("com.ritense.valtimo:building-block")
    testImplementation("com.ritense.valtimo:contract")
    testImplementation("com.ritense.valtimo:core")
    testImplementation("com.ritense.valtimo:plugin")
    testImplementation("com.ritense.valtimo:temporary-resource-storage")
    testImplementation("com.ritense.valtimo:test-utils-common")

    testImplementation("org.springframework.boot:spring-boot-starter-test")

    testImplementation("org.postgresql:postgresql")

    testImplementation("com.ritense.valtimo:plugin-valtimo")
    testImplementation("com.ritense.valtimo:value-resolver")
    testImplementation("com.ritense.valtimoplugins:mTLS-SSLContext:$mtlsSslContextVersion") {
        exclude(group = "org.openapitools", module = "openapi-generator-gradle-plugin")
    }

    testImplementation("org.mockito.kotlin:mockito-kotlin:$mockitoKotlinVersion")
    testImplementation("com.fasterxml.jackson.module:jackson-module-kotlin")
}

apply(from = "gradle/publishing.gradle")

openApiGenerate {
    generatorName = "kotlin"
    inputSpec.set(layout.projectDirectory.file("src/main/resources/piv-adapter-openapi.yaml"))
    outputDir.set(layout.buildDirectory.dir("generated"))
    packageName = "com.rotterdam.pivadapter"
    generateApiDocumentation = false
    generateApiTests = false
    generateModelDocumentation = false
    generateModelTests = false
    configOptions =
        mapOf(
            "library" to "jvm-spring-restclient",
            "serializationLibrary" to "jackson",
            "useSpringBoot3" to "true",
        )
}

sourceSets {
    main {
        java {
            srcDir("${getLayout().buildDirectory.get()}/generated/src/main")
        }
    }
}

tasks.named("compileKotlin") {
    dependsOn(
        "openApiGenerate",
    )
}

tasks.named("sourcesJar") {
    dependsOn(
        "openApiGenerate",
    )
}

tasks.withType<org.jlleitschuh.gradle.ktlint.tasks.BaseKtLintCheckTask>().configureEach {
    mustRunAfter("openApiGenerate")
}

configure<org.jlleitschuh.gradle.ktlint.KtlintExtension> {
    filter {
        exclude { it.file.path.contains("/build/") }
    }
}
