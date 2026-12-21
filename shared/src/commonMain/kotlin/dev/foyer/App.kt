package dev.foyer

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.ui.NavDisplay
import dev.foyer.db.FoyerDatabase
import dev.foyer.network.isDemo
import dev.foyer.main.*
import dev.foyer.profile.*
import dev.foyer.resources.*
import org.jetbrains.compose.resources.stringResource
import dev.foyer.detail.*
import dev.foyer.favorites.*

expect fun platformName(): String
@Composable internal expect fun Localized(tag: String, content: @Composable () -> Unit)
@Composable internal expect fun databaseFactory(file: String): () -> FoyerDatabase

internal sealed interface Route : NavKey {
    data object Catalog : Route
    data object Favorites : Route
    data object Profile : Route
    data class Details(val id: Int) : Route
}

internal class Navigator {
    val stack = mutableStateListOf<Route>(Route.Catalog)
    fun back() {
        if (stack.size > 1) stack.removeAt(stack.lastIndex)
    }
    fun open(route: Route) {
        if (stack.last() == route) return
        if (stack.last() is Route.Details) back()
        if (stack.last() != route) stack.add(route)
    }
}

private class AppGraph(private val db: FoyerDatabase) : ViewModel() {
    private val app = initKoin(db)
    val koin = app.koin
    val navigator = Navigator()

    override fun onCleared() {
        app.close()
        db.close()
    }
}

@Composable
fun App() {
    val factory = databaseFactory(if (isDemo) "demo.db" else "films.db")
    Foyer(factory)
}

@Composable
internal fun Foyer(factory: () -> FoyerDatabase) {
    val holder = viewModel { AppGraph(factory()) }
    val graph = holder.koin
    val nav = holder.navigator
    val catalog = viewModel { graph.get<CatalogModel>() }
    val detail = viewModel { graph.get<DetailModel>() }
    val favorites = viewModel { graph.get<FavoritesModel>() }
    val catalogGrid = rememberLazyGridState()
    val savedGrid = rememberLazyGridState()
    val open: (Int) -> Unit = { nav.open(Route.Details(it)) }
    LaunchedEffect(Unit) { catalog.start(); favorites.start() }
    val profile = viewModel { graph.get<ProfileModel>() }
    val settings by profile.state.collectAsState()
    Localized(settings.language) {
    MaterialTheme(colorScheme = darkColorScheme()) {
        Surface(Modifier.fillMaxSize()) {
            Column(Modifier.safeDrawingPadding().padding(20.dp)) {
                Text(stringResource(Res.string.brand) + "  /  " + platformName(), style = MaterialTheme.typography.headlineMedium)
                if (isDemo) Text(stringResource(Res.string.demo))
                NavDisplay(backStack = nav.stack, onBack = nav::back, entryProvider = { route ->
                    NavEntry(route) {
                        Column {
                            when (route) {
                                Route.Catalog -> {
                                    Row {
                                        TextButton({ nav.open(Route.Favorites) }) { Text(stringResource(Res.string.favorites)) }
                                        TextButton({ nav.open(Route.Profile) }) { Text(stringResource(Res.string.profile)) }
                                    }
                                    Catalog(catalog.state.collectAsState().value, catalogGrid, open,
                                        catalog::favorite, catalog::loadNextPage, catalog::retry)
                                }
                                Route.Profile -> {
                                    TextButton(nav::back) { Text(stringResource(Res.string.back)) }
                                    Profile(settings, isDemo, platformName(), profile::choose)
                                }
                                Route.Favorites -> {
                                    TextButton(nav::back) { Text(stringResource(Res.string.back)) }
                                    Favorites(favorites.state.collectAsState().value, savedGrid, open,
                                        favorites::favorite, favorites::loadNextPage)
                                }
                                is Route.Details -> {
                                    LaunchedEffect(route.id) { detail.select(route.id) }
                                    TextButton(nav::back) { Text(stringResource(Res.string.back)) }
                                    val state by detail.state.collectAsState()
                                    if (state.id == route.id) Detail(state, detail::favorite) { detail.select(route.id) }
                                }
                            }
                        }
                    }
                })
            }
        }
    }
    }
}
