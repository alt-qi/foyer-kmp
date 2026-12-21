package dev.foyer

import androidx.compose.runtime.*
import androidx.room.Room
import dev.foyer.db.*
import platform.Foundation.*

actual fun platformName() = "iOS"

@Composable
internal actual fun databaseFactory(file: String): () -> FoyerDatabase {
    val documents = NSSearchPathForDirectoriesInDomains(NSDocumentDirectory, NSUserDomainMask, true).first() as String
    return {
        Room.databaseBuilder<FoyerDatabase>(name = "$documents/$file").openFoyer()
    }
}

fun MainViewController() = androidx.compose.ui.window.ComposeUIViewController { App() }

@Composable
internal actual fun Localized(tag: String, content: @Composable () -> Unit) {
    key(tag) {
        NSUserDefaults.standardUserDefaults.setObject(listOf(tag), forKey = "AppleLanguages")
        content()
    }
}
