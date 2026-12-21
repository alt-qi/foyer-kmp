package dev.foyer.main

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

val mainModule = module { factory { CatalogModel(get(), get(), get()) } }

data class CatalogState(
    val items: List<Film> = emptyList(),
    val page: Int = 0,
    val loading: Boolean = false,
    val end: Boolean = false,
    val error: Problem? = null,
    val cached: Problem? = null
)

class CatalogModel(
    private val load: LoadCatalog,
    private val observe: ObserveCatalog,
    private val toggle: ToggleFavorite
) : ViewModel() {
    private val current = MutableStateFlow(CatalogState())
    val state = current.asStateFlow()
    private var observing: Job? = null

    fun start() {
        if (observing != null) return
        watch(1)
        loadNextPage()
    }

    private fun watch(through: Int) {
        observing?.cancel()
        observing = viewModelScope.launch {
            observe(through).collect { rows -> current.update { it.copy(items = rows) } }
        }
    }

    fun loadNextPage() {
        val s = current.value
        if (!s.loading && !s.end && s.error == null) request(s.page + 1)
    }

    fun retry() {
        val s = current.value
        if (!s.loading) request(if (s.error != null) s.page + 1 else 1)
    }

    private fun request(number: Int) {
        current.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            try {
                val result = load(number)
                // Include the newly committed page before rearming the scroll trigger.
                val rows = observe(number).first()
                current.value = CatalogState(rows, number, end = number >= result.lastPage, cached = result.warning)
                watch(number)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val reason = (e as? LoadFailure)?.reason ?: Problem.STORAGE
                current.update { it.copy(loading = false, error = reason) }
            }
        }
    }

    fun favorite(id: Int) { viewModelScope.launch { toggle(id) } }
}

@Composable
fun Catalog(state: CatalogState, grid: LazyGridState, open: (Int) -> Unit, favorite: (Int) -> Unit,
            next: () -> Unit, retry: () -> Unit) {
    FilmGrid(state.items, grid, false, state.loading, !state.end && state.error == null,
        state.error ?: state.cached, open, favorite, next, retry)
}
