import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import com.android.build.gradle.LibraryExtension

plugins {
    id("androidx.room") version "2.8.4" apply false
    id("com.google.devtools.ksp") version "2.3.5" apply false
    kotlin("plugin.serialization") version "2.3.10" apply false
    kotlin("multiplatform") version "2.3.10" apply false
    kotlin("jvm") version "2.3.10" apply false
    kotlin("android") version "2.3.10" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.3.10" apply false
    id("org.jetbrains.compose") version "1.10.1" apply false
    id("com.android.application") version "8.13.2" apply false
    id("com.android.library") version "8.13.2" apply false
}

subprojects {
    plugins.withId("com.android.library") {
        extensions.configure<LibraryExtension> {
            namespace = "dev.foyer" + project.path.replace(':', '.')
            compileSdk { version = release(36) { minorApiLevel = 1 } }
            defaultConfig.minSdk = 24
            compileOptions {
                sourceCompatibility = JavaVersion.VERSION_17
                targetCompatibility = JavaVersion.VERSION_17
            }
        }
        extensions.configure<KotlinMultiplatformExtension> {
            androidTarget {
                compilerOptions.jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
            }
            jvm("desktop")
            iosArm64()
            iosSimulatorArm64()
        }
    }
}
