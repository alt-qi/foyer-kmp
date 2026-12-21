package dev.foyer.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import dev.foyer.domain.*
import dev.foyer.resources.*
import org.jetbrains.compose.resources.stringResource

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
    Column(Modifier.fillMaxSize()) {
        if (problem != null) Warning(problem, films.isNotEmpty(), retry)
        if (!loading && films.isEmpty() && problem == null) {
            Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center) {
                Text(stringResource(if (saved) Res.string.empty else Res.string.no_films),
                    style = MaterialTheme.typography.headlineSmall)
                if (saved) Text(stringResource(Res.string.empty_hint), Modifier.widthIn(max = 360.dp).padding(top = 12.dp),
                    textAlign = TextAlign.Center, color = FoyerColors.onSurfaceVariant)
            }
        }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(144.dp), state = grid,
            modifier = Modifier.fillMaxSize().testTag(if (saved) "saved-grid" else "catalog-grid"),
            verticalArrangement = Arrangement.spacedBy(22.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp)
        ) {
            items(films, key = { it.id }) { film -> FilmCard(film, open, favorite) }
            if (loading) item(span = { GridItemSpan(maxLineSpan) }) {
                Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(Modifier.size(28.dp))
                }
            }
        }
    }
}
