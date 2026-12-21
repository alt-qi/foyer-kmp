package dev.foyer

import androidx.compose.runtime.*
import androidx.room.Room
import dev.foyer.db.*

actual fun platformName() = "Android"

@Composable
internal actual fun databaseFactory(file: String): () -> FoyerDatabase {
    val context = androidx.compose.ui.platform.LocalContext.current.applicationContext
    return {
        Room.databaseBuilder<FoyerDatabase>(context, file).openFoyer()
    }
}

@Composable
internal actual fun Localized(tag: String, content: @Composable () -> Unit) {
    key(tag) {
        val locale = java.util.Locale.forLanguageTag(tag)
        val config = android.content.res.Configuration(androidx.compose.ui.platform.LocalConfiguration.current)
        config.setLocale(locale)
        android.os.LocaleList.setDefault(android.os.LocaleList(locale))
        CompositionLocalProvider(androidx.compose.ui.platform.LocalConfiguration provides config, content = content)
    }
}

/** Standalone preview for Android tooling and instrumentation, isolated from the app's files. */
@Composable
fun DemoPreview() {
    val context = androidx.compose.ui.platform.LocalContext.current.applicationContext
    Foyer(demo = true) { Room.inMemoryDatabaseBuilder<FoyerDatabase>(context).openFoyer() }
}
