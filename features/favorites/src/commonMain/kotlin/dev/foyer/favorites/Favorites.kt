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
import dev.foyer.ui.FilmGrid
import androidx.compose.foundation.lazy.grid.LazyGridState

val favoritesModule = module { factory { FavoritesModel(get(), get()) } }

data class FavoritesState(
    val items: List<Film> = emptyList(),
    val loading: Boolean = true,
    val more: Boolean = false
)

class FavoritesModel(
    private val observe: ObserveFavorites,
    private val toggle: ToggleFavorite
) : ViewModel() {
    private val current = MutableStateFlow(FavoritesState())
    val state = current.asStateFlow()
    private var watching: Job? = null
    private var limit = 0

    fun start() {
        if (watching == null) expand()
    }

    fun loadNextPage() {
        if (current.value.more && !current.value.loading) expand()
    }

    private fun expand() {
        watching?.cancel()
        limit += 6
        current.update { it.copy(loading = true) }
        watching = viewModelScope.launch {
            // A live prefix plus one sentinel row keeps the boundary correct after a deletion.
            observe(limit + 1).collect { rows ->
                current.value = FavoritesState(rows.take(limit), false, rows.size > limit)
            }
        }
    }

    fun favorite(id: Int) { viewModelScope.launch { toggle(id) } }
}

@Composable
fun Favorites(state: FavoritesState, grid: LazyGridState, open: (Int) -> Unit,
              favorite: (Int) -> Unit, next: () -> Unit) {
    FilmGrid(state.items, grid, true, state.loading, state.more, null, open, favorite, next) {}
}
