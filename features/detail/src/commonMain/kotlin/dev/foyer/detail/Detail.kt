package dev.foyer.detail

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.foyer.domain.*
import dev.foyer.resources.*
import org.jetbrains.compose.resources.stringResource
import androidx.compose.foundation.lazy.LazyColumn
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.foyer.ui.*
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
    key(state.id) {
        LazyColumn(Modifier.fillMaxSize().testTag("details-${state.id}"),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            if (state.error != null) item { Warning(state.error, state.film != null, retry) }
            if (state.loading) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            state.film?.let { film ->
                item {
                    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                        .background(FoyerColors.surfaceVariant), contentAlignment = Alignment.Center) {
                        val size = if (film.poster == null) Modifier.fillMaxWidth().height(246.dp)
                            else Modifier.height(320.dp).aspectRatio(.69f)
                        Poster(film, size)
                        film.rating?.let { rating ->
                            Box(Modifier.align(Alignment.BottomStart).padding(14.dp)) { Rating(rating) }
                        }
                    }
                }
                item {
                    Text(film.title ?: stringResource(Res.string.untitled), style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold)
                    val min = stringResource(Res.string.minutes)
                    Text(listOfNotNull(film.year?.toString(), film.countries, film.minutes?.let { "$it $min" })
                        .joinToString("  ·  "), Modifier.padding(top = 6.dp), color = FoyerColors.onSurfaceVariant)
                    film.genres?.let { Text(it, Modifier.padding(top = 4.dp), color = FoyerColors.primary) }
                }
                item { FavoriteButton(film, favorite, expanded = true) }
                item { Text(film.description ?: stringResource(Res.string.no_description), lineHeight = 24.sp) }
            }
        }
    }
}
