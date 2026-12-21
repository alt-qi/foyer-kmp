import java.util.Properties

plugins {
    kotlin("multiplatform")
    id("com.android.library")
    kotlin("plugin.serialization")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(project(":core:domain"))
            implementation("io.ktor:ktor-client-core:3.3.3")
            implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")
        }
        androidMain.dependencies { implementation("io.ktor:ktor-client-okhttp:3.3.3") }
        named("desktopMain") { dependencies { implementation("io.ktor:ktor-client-cio:3.3.3") } }
        iosMain.dependencies { implementation("io.ktor:ktor-client-darwin:3.3.3") }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation("io.ktor:ktor-client-mock:3.3.3")
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.2")
        }
    }
}

val keyFile = rootProject.file("local.properties")
val apiKey = providers.environmentVariable("KINOPOISK_API_KEY").orElse(providers.provider {
    val properties = Properties()
    if (keyFile.exists()) keyFile.inputStream().use { properties.load(it) }
    properties.getProperty("KINOPOISK_API_KEY", "")
})

val sourceDir = layout.buildDirectory.dir("generated/foyer")
val generateApiConfig by tasks.registering {
    inputs.property("key", apiKey)
    outputs.dir(sourceDir)
    doLast {
        val file = sourceDir.get().file("ApiConfig.kt").asFile
        file.parentFile.mkdirs()
        val bytes = apiKey.get().trim().encodeToByteArray().joinToString()
        file.writeText("package dev.foyer.network\ninternal val apiKey = byteArrayOf($bytes).decodeToString()\n")
    }
}
kotlin.sourceSets.commonMain { kotlin.srcDir(generateApiConfig) }
