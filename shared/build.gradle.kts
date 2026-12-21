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
            implementation(compose.material3)
            implementation(project(":features:main"))
            implementation(project(":features:favorites"))
            implementation(project(":features:detail"))
        }
        commonTest.dependencies { implementation(kotlin("test")) }
    }
}
