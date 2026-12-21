plugins {
    kotlin("multiplatform")
    id("com.android.library")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:ui"))
            implementation("org.jetbrains.compose.material3:material3:1.9.0")
            implementation(project(":core:domain"))
            implementation("io.insert-koin:koin-core:4.1.1")
            implementation("org.jetbrains.androidx.lifecycle:lifecycle-viewmodel-compose:2.10.0")
        }
        commonTest.dependencies { implementation(kotlin("test")) }
    }
}
