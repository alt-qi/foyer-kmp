package dev.foyer.favorites

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.foyer.domain.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.koin.dsl.module

val favoritesModule = module { factory { FavoritesModel(get(), get()) } }

data class FavoritesState(val items: List<Film> = emptyList(), val loading: Boolean = true)

class FavoritesModel(
    private val observe: ObserveFavorites,
    private val toggle: ToggleFavorite
) : ViewModel() {
    private val current = MutableStateFlow(FavoritesState())
    val state = current.asStateFlow()
    private var watching: Job? = null

    fun start() {
        if (watching != null) return
        watching = viewModelScope.launch {
            observe(20).collect { rows -> current.value = FavoritesState(rows, false) }
        }
    }

    fun favorite(id: Int) { viewModelScope.launch { toggle(id) } }
}

@Composable
fun Favorites(state: FavoritesState, open: (Int) -> Unit, favorite: (Int) -> Unit) {
    if (state.loading) LinearProgressIndicator()
    else if (state.items.isEmpty()) Text("Нажмите на сердце рядом с названием фильма")
    LazyColumn {
        items(state.items, key = { it.id }) { film ->
            Row {
                TextButton({ open(film.id) }, Modifier.weight(1f)) { Text(film.title ?: "Без названия") }
                TextButton({ favorite(film.id) }) { Text("Убрать") }
            }
        }
    }
}
