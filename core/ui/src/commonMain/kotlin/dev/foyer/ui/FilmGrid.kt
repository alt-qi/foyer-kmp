package dev.foyer.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.foyer.domain.*

@Composable
fun FilmGrid(
    films: List<Film>, grid: LazyGridState, saved: Boolean, loading: Boolean, more: Boolean,
    problem: Problem?, open: (Int) -> Unit, favorite: (Int) -> Unit, next: () -> Unit, retry: () -> Unit
) {
    val approachingEnd by remember(grid, films.size) {
        derivedStateOf {
            val last = grid.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            films.isEmpty() || (last >= 0 && last >= films.size - 3)
        }
    }
    LaunchedEffect(approachingEnd, films.size, loading, more) {
        if (approachingEnd && !loading && more) next()
    }
    Column {
        if (problem != null) TextButton(retry) { Text("Повторить · $problem") }
        if (!loading && films.isEmpty()) Text(if (saved) "Добавьте фильм в избранное" else "Нет фильмов")
        LazyVerticalGrid(GridCells.Adaptive(240.dp), state = grid) {
            items(films, key = { it.id }) { film ->
                Card(onClick = { open(film.id) }, modifier = Modifier.padding(6.dp).height(165.dp)) {
                    Text(film.title ?: "Без названия", Modifier.padding(16.dp).weight(1f))
                    TextButton({ favorite(film.id) }) { Text(if (film.favorite) "♥" else "♡") }
                }
            }
            if (loading) item(span = { GridItemSpan(maxLineSpan) }) { LinearProgressIndicator() }
        }
    }
}
