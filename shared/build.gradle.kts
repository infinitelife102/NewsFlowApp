import java.util.Properties

plugins {
    kotlin("multiplatform")
    id("com.android.library")
    id("kotlinx-serialization")
    id("kotlin-parcelize")
    id("com.squareup.sqldelight")
}

// API key from local.properties (NEWS_API_KEY=...) or environment variable NEWS_API_KEY
val newsApiKey: String = run {
    val localProps = rootProject.file("local.properties").takeIf { it.exists() }
    val props = Properties().apply {
        localProps?.inputStream()?.use { load(it) }
    }
    props.getProperty("NEWS_API_KEY")?.takeIf { it.isNotBlank() }
        ?: System.getenv("NEWS_API_KEY")?.takeIf { it.isNotBlank() }
        ?: error(
            "NEWS_API_KEY is missing. Add to local.properties: NEWS_API_KEY=your_key\n" +
            "Or set environment variable: NEWS_API_KEY"
        )
}

val generatedSecretsDir = layout.buildDirectory.dir("generated/secrets/commonMain/kotlin").get().asFile

tasks.register("generateSecrets") {
    group = "build"
    description = "Generates Secrets.kt from local.properties or NEWS_API_KEY env"
    outputs.dir(generatedSecretsDir)
    doLast {
        val secretsFile = File(generatedSecretsDir, "dev/vaibhav/newsapp/utils/Secrets.kt")
        secretsFile.parentFile.mkdirs()
        secretsFile.writeText("""
            |// Generated from local.properties (NEWS_API_KEY) or env NEWS_API_KEY. Do not edit.
            |package dev.vaibhav.newsapp.utils
            |
            |object Secrets {
            |    const val API_KEY = "$newsApiKey"
            |}
        """.trimMargin())
    }
}

kotlin {
    android()
    
    listOf(
        iosX64(),
        iosArm64(),
        iosSimulatorArm64()
    ).forEach {
        it.binaries.framework {
            baseName = "shared"
        }
    }

    sourceSets {

        val coroutinesVersion = "1.6.4"
        val ktorVersion = "2.1.3"
        val kotlinXSerialization = rootProject.extra["kotlinXSerialization"]
        val sqlDelightVersion = rootProject.extra["sqlDelightVersion"]

        val commonMain by getting {
            kotlin.srcDir(generatedSecretsDir)
            dependencies{
                implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:$kotlinXSerialization")
                implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.4.0")

                //ktor
                implementation("io.ktor:ktor-client-core:$ktorVersion")
                implementation("io.ktor:ktor-client-logging:$ktorVersion")
                implementation("io.ktor:ktor-client-content-negotiation:$ktorVersion")
                implementation("io.ktor:ktor-serialization-kotlinx-json:$ktorVersion")

                //sqlDelight
                implementation("com.squareup.sqldelight:runtime:$sqlDelightVersion")
                implementation("com.squareup.sqldelight:coroutines-extensions:$sqlDelightVersion")

            }
        }
        val commonTest by getting {
            dependencies {
                implementation(kotlin("test"))
                implementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:$coroutinesVersion")
                implementation("com.google.truth:truth:1.1.3")
                implementation("junit:junit:4.12")
            }
        }
        val androidMain by getting {
            dependencies{
                implementation("io.ktor:ktor-client-okhttp:$ktorVersion")

                //sqlDelight
                implementation("com.squareup.sqldelight:android-driver:$sqlDelightVersion")
            }
        }
        val androidTest by getting

        val iosX64Main by getting
        val iosArm64Main by getting
        val iosSimulatorArm64Main by getting
        val iosMain by creating {
            dependsOn(commonMain)
            iosX64Main.dependsOn(this)
            iosArm64Main.dependsOn(this)
            iosSimulatorArm64Main.dependsOn(this)

            dependencies {
                implementation("io.ktor:ktor-client-darwin:$ktorVersion")

                //sqlDelight
                implementation("com.squareup.sqldelight:native-driver:$sqlDelightVersion")
            }
        }
        val iosX64Test by getting
        val iosArm64Test by getting
        val iosSimulatorArm64Test by getting
        val iosTest by creating {
            dependsOn(commonTest)
            iosX64Test.dependsOn(this)
            iosArm64Test.dependsOn(this)
            iosSimulatorArm64Test.dependsOn(this)
        }
    }
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    dependsOn(tasks.named("generateSecrets"))
}

sqldelight {
    database("NewsDatabase") {
        packageName = "dev.vaibhav.newsapp.database"
        sourceFolders = listOf("sqldelight")
    }
}

android {
    namespace = "dev.vaibhav.newsapp"
    compileSdk = 32
    defaultConfig {
        minSdk = 26
        targetSdk = 32
    }
}
dependencies {
    testImplementation("org.junit.jupiter:junit-jupiter")
}
