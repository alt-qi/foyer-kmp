package dev.foyer.detail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.foyer.domain.*
import dev.foyer.ui.message
import dev.foyer.resources.*
import org.jetbrains.compose.resources.stringResource
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.koin.dsl.module

val detailModule = module { factory { DetailModel(get(), get(), get()) } }

data class DetailState(
    val id: Int? = null,
    val film: Film? = null,
    val loading: Boolean = true,
    val error: Problem? = null
)

class DetailModel(
    private val load: LoadDetail,
    private val observe: ObserveFilm,
    private val toggle: ToggleFavorite
) : ViewModel() {
    private val current = MutableStateFlow(DetailState())
    val state = current.asStateFlow()
    private var job: Job? = null

    fun select(id: Int) {
        job?.cancel()
        current.value = DetailState(id, current.value.film?.takeIf { it.id == id })
        job = viewModelScope.launch {
            launch {
                observe(id).collect { film ->
                    current.update { if (it.id == id) it.copy(film = film) else it }
                }
            }
            val problem = try {
                load(id)
                null
            } catch (e: LoadFailure) {
                e.reason
            }
            ensureActive()
            current.update { if (it.id == id) it.copy(loading = false, error = problem) else it }
        }
    }

    fun favorite(id: Int) { viewModelScope.launch { toggle(id) } }
}

@Composable
fun Detail(state: DetailState, favorite: (Int) -> Unit, retry: () -> Unit) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (state.loading) item { LinearProgressIndicator() }
        if (state.error != null) item { TextButton(retry) { Text(state.error.message() + " · " + stringResource(Res.string.retry)) } }
        state.film?.let { film ->
            item { Text(film.title ?: stringResource(Res.string.untitled), style = MaterialTheme.typography.headlineMedium) }
            item { Text(film.description.orEmpty()) }
            item {
                Button({ favorite(film.id) }) {
                    Text(stringResource(if (film.favorite) Res.string.remove else Res.string.add))
                }
            }
        }
    }
}
