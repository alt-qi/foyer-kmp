plugins {
    kotlin("multiplatform")
    id("com.android.library")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api("org.jetbrains.compose.material3:material3:1.9.0")
            api(project(":core:domain"))
            api(compose.components.resources)
        }
        commonTest.dependencies { implementation(kotlin("test")) }
    }
}

compose.resources {
    publicResClass = true
    packageOfResClass = "dev.foyer.resources"
}
