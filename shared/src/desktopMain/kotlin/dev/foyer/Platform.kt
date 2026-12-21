package dev.foyer

import androidx.compose.runtime.*
import androidx.room.Room
import dev.foyer.db.*

actual fun platformName() = "Desktop"

@Composable
internal actual fun databaseFactory(file: String): () -> FoyerDatabase {
    return {
        openDesktopDatabase(java.io.File(
            System.getProperty("user.home"), ".foyer/$file"
        ))
    }
}

internal fun openDesktopDatabase(file: java.io.File): FoyerDatabase {
    file.parentFile?.mkdirs()
    return Room.databaseBuilder<FoyerDatabase>(name = file.absolutePath).openFoyer()
}

@Composable
internal actual fun Localized(tag: String, content: @Composable () -> Unit) {
    key(tag) {
        java.util.Locale.setDefault(java.util.Locale.forLanguageTag(tag))
        content()
    }
}

@Composable
fun DesktopDemo(file: java.io.File) {
    Foyer(demo = true) { openDesktopDatabase(file) }
}
