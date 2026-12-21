plugins {
    kotlin("multiplatform")
    id("com.android.library")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
}

kotlin {
    targets.withType<org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget>().configureEach {
        binaries.framework {
            baseName = "FoyerKit"
            isStatic = true
        }
    }
    sourceSets {
        commonMain.dependencies {
            implementation(project(":features:profile"))
            implementation("org.jetbrains.androidx.navigation3:navigation3-ui:1.0.0-alpha06")
            implementation(project(":core:ui"))
            implementation(project(":core:db"))
            implementation(project(":core:network"))
            implementation("org.jetbrains.compose.material3:material3:1.9.0")
            implementation(project(":core:domain"))
            implementation("io.insert-koin:koin-core:4.1.1")
            implementation("org.jetbrains.androidx.lifecycle:lifecycle-viewmodel-compose:2.10.0")
            implementation(project(":features:main"))
            implementation(project(":features:favorites"))
            implementation(project(":features:detail"))
        }
        commonTest.dependencies { implementation(kotlin("test")) }
        named("desktopTest") {
            dependencies {
                implementation("org.jetbrains.kotlinx:kotlinx-coroutines-swing:1.10.2")
                implementation(compose.desktop.currentOs)
                implementation(compose.desktop.uiTestJUnit4)
            }
        }
    }
}
