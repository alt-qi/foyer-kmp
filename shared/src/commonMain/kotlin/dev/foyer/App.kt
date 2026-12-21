package dev.foyer

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import dev.foyer.ui.FoyerColors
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
    data class Details(val id: Int, val saved: Boolean = false) : Route
}

internal class Navigator {
    val stack = mutableStateListOf<Route>(Route.Catalog)
    fun back() {
        if (stack.size > 1) stack.removeAt(stack.lastIndex)
    }
    fun open(route: Route) {
        if (stack.last() == route) return
        if (stack.last() is Route.Details) back()
        if (route is Route.Details) {
            stack.add(route.copy(saved = stack.last() == Route.Favorites))
        } else {
            while (stack.size > 1) back()
            if (route != Route.Catalog) stack.add(route)
        }
    }
}

private class AppGraph(private val db: FoyerDatabase, demo: Boolean) : ViewModel() {
    private val app = initKoin(db, demo)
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
    Foyer(isDemo, factory)
}

@Composable
internal fun Foyer(demo: Boolean, factory: () -> FoyerDatabase) {
    val holder = viewModel { AppGraph(factory(), demo) }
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
    val active = nav.stack.last()
    LaunchedEffect(active) {
        if (active is Route.Details) detail.select(active.id)
    }
    Localized(settings.language) {
        MaterialTheme(colorScheme = FoyerColors) {
            Surface(Modifier.fillMaxSize()) {
                BoxWithConstraints(Modifier.safeDrawingPadding()) {
                    val wide by rememberUpdatedState(maxWidth >= 820.dp)
                    val margin = if (wide) 32.dp else 18.dp
                    val origin = when (active) {
                        is Route.Details -> if (active.saved) Route.Favorites else Route.Catalog
                        else -> active
                    }
                    val feed by catalog.state.collectAsState()
                    val library by favorites.state.collectAsState()
                    val selection by detail.state.collectAsState()

                    @Composable fun ListPane(saved: Boolean) {
                        Column(Modifier.fillMaxSize()) {
                            if (saved && active !is Route.Details) BackLink(nav::back, stringResource(Res.string.favorites))
                            else Text(stringResource(if (saved) Res.string.favorites else Res.string.catalog),
                                Modifier.padding(bottom = 10.dp), style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold)
                            if (saved) Favorites(library, savedGrid, open, favorites::favorite, favorites::loadNextPage)
                            else Catalog(feed, catalogGrid, open, catalog::favorite, catalog::loadNextPage, catalog::retry)
                        }
                    }

                    Column {
                        Row(Modifier.fillMaxWidth().padding(horizontal = margin).height(70.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.PlayArrow, null, Modifier.size(34.dp).background(FoyerColors.primary,
                                CircleShape).padding(4.dp), tint = FoyerColors.onPrimary)
                            Text(stringResource(Res.string.brand), Modifier.padding(start = 9.dp), fontSize = 25.sp,
                                letterSpacing = (-1).sp, fontWeight = FontWeight.ExtraBold)
                            Spacer(Modifier.weight(1f))
                            if (wide) {
                                Destinations(origin, nav::open, false)
                                Spacer(Modifier.width(20.dp))
                            }
                            if (demo) {
                                TextButton({ nav.open(Route.Profile) }) {
                                    Text(stringResource(Res.string.demo), color = FoyerColors.primary)
                                }
                            }
                        }

                        NavDisplay(
                            backStack = nav.stack, onBack = nav::back,
                            modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = margin),
                            transitionSpec = { EnterTransition.None togetherWith ExitTransition.None },
                            popTransitionSpec = { EnterTransition.None togetherWith ExitTransition.None },
                            entryProvider = { route ->
                                NavEntry(route) {
                                    when (route) {
                                        Route.Catalog -> ListPane(false)
                                        Route.Favorites -> ListPane(true)
                                        Route.Profile -> Column {
                                            BackLink(nav::back, stringResource(Res.string.profile))
                                            Profile(settings, demo, platformName(), profile::choose)
                                        }
                                        is Route.Details -> Row {
                                            if (wide) {
                                                Box(Modifier.weight(1.16f)) { ListPane(route.saved) }
                                                VerticalDivider(Modifier.padding(horizontal = 24.dp))
                                            }
                                            Column(Modifier.weight(1f)) {
                                                BackLink(nav::back, stringResource(Res.string.details))
                                                if (selection.id == route.id) {
                                                    Detail(selection, detail::favorite) { detail.select(route.id) }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        )
                        if (!wide && active !is Route.Details) {
                            HorizontalDivider()
                            Row(Modifier.fillMaxWidth().heightIn(min = 70.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically) {
                                Destinations(origin, nav::open, true)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BackLink(back: () -> Unit, title: String) {
    Row(Modifier.padding(bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(back) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(Res.string.back)) }
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun RowScope.Destinations(active: Route, open: (Route) -> Unit, compact: Boolean) {
    @Composable fun Tab(route: Route, title: String, icon: ImageVector) {
        val color = if (route == active) FoyerColors.primary else FoyerColors.onSurfaceVariant
        if (compact) {
            Column(Modifier.weight(1f).clickable { open(route) }.padding(vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(icon, null, tint = color)
                Text(title, fontSize = 12.sp, color = color, fontWeight = FontWeight.Medium)
            }
        } else {
            TextButton({ open(route) }) {
                Icon(icon, null, Modifier.size(18.dp), tint = color)
                Text(title, Modifier.padding(start = 7.dp), color = color)
            }
        }
    }
    Tab(Route.Catalog, stringResource(Res.string.catalog), Icons.Default.Home)
    Tab(Route.Favorites, stringResource(Res.string.favorites), Icons.Default.FavoriteBorder)
    Tab(Route.Profile, stringResource(Res.string.profile), Icons.Default.Person)
}
