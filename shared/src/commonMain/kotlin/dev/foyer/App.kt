package dev.foyer

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.foyer.db.FoyerDatabase
import dev.foyer.network.isDemo
import dev.foyer.main.*
import dev.foyer.detail.*
import dev.foyer.favorites.*

expect fun platformName(): String
@Composable internal expect fun databaseFactory(file: String): () -> FoyerDatabase

private class AppGraph(private val db: FoyerDatabase) : ViewModel() {
    private val app = initKoin(db)
    val koin = app.koin

    override fun onCleared() {
        app.close()
        db.close()
    }
}

@Composable
fun App() {
    val factory = databaseFactory(if (isDemo) "demo.db" else "films.db")
    val graph = viewModel { AppGraph(factory()) }.koin
    val catalog = viewModel { graph.get<CatalogModel>() }
    val detail = viewModel { graph.get<DetailModel>() }
    val favorites = viewModel { graph.get<FavoritesModel>() }
    val catalogGrid = rememberLazyGridState()
    val savedGrid = rememberLazyGridState()
    var saved by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<Int?>(null) }
    val open: (Int) -> Unit = { selected = it; detail.select(it) }
    LaunchedEffect(Unit) { catalog.start(); favorites.start() }
    MaterialTheme(colorScheme = darkColorScheme()) {
        Surface(Modifier.fillMaxSize()) {
            Column(Modifier.safeDrawingPadding().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Foyer  /  " + platformName(), style = MaterialTheme.typography.headlineMedium)
                if (isDemo) Text("Демо · для подключения задайте KINOPOISK_API_KEY")
                if (selected != null) {
                    TextButton({ selected = null }) { Text("Назад") }
                    Detail(detail.state.collectAsState().value, detail::favorite) { selected?.let(detail::select) }
                } else {
                    TextButton({ saved = !saved }) { Text(if (saved) "Каталог" else "Избранное") }
                    if (saved) Favorites(favorites.state.collectAsState().value, savedGrid, open, favorites::favorite, favorites::loadNextPage)
                    else Catalog(catalog.state.collectAsState().value, catalogGrid, open, catalog::favorite, catalog::loadNextPage, catalog::retry)
                }
            }
        }
    }
}
