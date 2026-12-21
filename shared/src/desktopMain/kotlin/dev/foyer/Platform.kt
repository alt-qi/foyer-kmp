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
