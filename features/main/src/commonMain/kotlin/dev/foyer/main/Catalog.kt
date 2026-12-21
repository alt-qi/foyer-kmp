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

val mainModule = module { factory { CatalogModel(get(), get(), get()) } }

data class CatalogState(
    val items: List<Film> = emptyList(),
    val loading: Boolean = true,
    val error: Problem? = null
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
        observing = viewModelScope.launch {
            observe(1).collect { rows -> current.update { it.copy(items = rows) } }
        }
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            current.update { it.copy(loading = true, error = null) }
            val error = try { load(1).warning } catch (e: LoadFailure) { e.reason }
            current.update { it.copy(loading = false, error = error) }
        }
    }

    fun favorite(id: Int) { viewModelScope.launch { toggle(id) } }
}

@Composable
fun Catalog(state: CatalogState, open: (Int) -> Unit, favorite: (Int) -> Unit, retry: () -> Unit) {
    if (state.loading) LinearProgressIndicator()
    if (state.error != null) TextButton(onClick = retry) { Text("Повторить · " + state.error) }
    LazyColumn {
        items(state.items, key = { it.id }) { film ->
            Row {
                TextButton({ open(film.id) }, Modifier.weight(1f)) { Text(film.title ?: "Без названия") }
                TextButton({ favorite(film.id) }) { Text(if (film.favorite) "♥" else "♡") }
            }
        }
    }
}
