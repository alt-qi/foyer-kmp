package dev.foyer

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.foyer.main.Catalog
import dev.foyer.detail.Detail
import dev.foyer.favorites.Favorites

expect fun platformName(): String

@Composable
fun App() {
    MaterialTheme(colorScheme = darkColorScheme()) {
        Surface(Modifier.fillMaxSize()) {
            Column(Modifier.safeDrawingPadding().padding(24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                Text("Foyer  /  " + platformName(), style = MaterialTheme.typography.headlineLarge)
                Catalog()
                Detail()
                Favorites()
            }
        }
    }
}
