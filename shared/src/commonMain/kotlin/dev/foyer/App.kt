package dev.foyer

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.foyer.domain.*
import dev.foyer.main.*
import dev.foyer.detail.*
import dev.foyer.favorites.*

expect fun platformName(): String

@Composable
fun App() {
    val graph = remember { initKoin() }
    DisposableEffect(Unit) { onDispose { graph.close() } }
    val catalog = remember { graph.koin.get<CatalogModel>() }
    val detail = remember { graph.koin.get<DetailModel>() }
    val favorites = remember { graph.koin.get<FavoritesModel>() }
    var films by remember { mutableStateOf(emptyList<Film>()) }
    var selected by remember { mutableStateOf<Film?>(null) }
    LaunchedEffect(Unit) {
        films = catalog.films()
        films.firstOrNull()?.let { selected = detail.film(it.id) }
    }
    MaterialTheme(colorScheme = darkColorScheme()) {
        Surface(Modifier.fillMaxSize()) {
            Column(Modifier.safeDrawingPadding().padding(24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                Text("Foyer  /  " + platformName(), style = MaterialTheme.typography.headlineLarge)
                Catalog(films)
                selected?.let { Detail(it) }
                Favorites(favorites.items.size)
            }
        }
    }
}
