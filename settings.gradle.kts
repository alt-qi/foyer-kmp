pluginManagement {
    repositories {
        google { content { includeGroupByRegex("com\\.android.*|androidx.*|com\\.google.*") } }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositories {
        google { content { includeGroupByRegex("com\\.android.*|androidx.*|com\\.google.*") } }
        mavenCentral()
    }
}
rootProject.name = "Foyer"
include(":features:profile", ":core:ui", ":core:db", ":core:network", ":core:domain", ":androidApp", ":desktopApp", ":shared", ":features:main", ":features:detail", ":features:favorites")
