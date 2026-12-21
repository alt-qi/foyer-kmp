package dev.foyer

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.foyer.domain.*
import dev.foyer.network.isDemo
import dev.foyer.main.*
import kotlinx.coroutines.launch
import dev.foyer.detail.*
import dev.foyer.favorites.*

expect fun platformName(): String
@Composable internal expect fun databaseFactory(file: String): () -> dev.foyer.db.FoyerDatabase

@Composable
fun App() {
    val factory = databaseFactory(if (isDemo) "demo.db" else "films.db")
    val db = remember { factory() }
    val graph = remember { initKoin(db) }
    DisposableEffect(Unit) { onDispose { graph.close(); db.close() } }
    val scope = rememberCoroutineScope()
    val catalog = remember { graph.koin.get<CatalogModel>() }
    val detail = remember { graph.koin.get<DetailModel>() }
    val favorites = remember { graph.koin.get<FavoritesModel>() }
    var films by remember { mutableStateOf(emptyList<Film>()) }
    var selected by remember { mutableStateOf<Film?>(null) }
    var id by remember { mutableStateOf<Int?>(null) }
    var error by remember { mutableStateOf<Problem?>(null) }
    LaunchedEffect(id) {
        try {
            error = null
            selected = null
            val current = id
            if (current == null) films = catalog.films() else selected = detail.film(current)
        } catch (e: LoadFailure) {
            error = e.reason
        }
    }
    MaterialTheme(colorScheme = darkColorScheme()) {
        Surface(Modifier.fillMaxSize()) {
            Column(Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                Text("Foyer  /  " + platformName(), style = MaterialTheme.typography.headlineLarge)
                if (isDemo) Text("Демо · для подключения задайте KINOPOISK_API_KEY")
                error?.let { Text("Ошибка · $it") }
                if (id == null) films.forEach { film ->
                    TextButton(onClick = { id = film.id }) { Catalog(listOf(film)) }
                } else Button(onClick = { id = null }) { Text("Назад") }
                selected?.let { Detail(it) }
                val saved by favorites.items.collectAsState(emptyList())
                selected?.let { film ->
                    Button(onClick = { scope.launch { favorites.toggle(film.id) } }) {
                        Text(if (saved.any { it.id == film.id }) "Убрать" else "В избранное")
                    }
                }
                Favorites(saved.size)
            }
        }
    }
}
