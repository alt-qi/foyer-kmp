package dev.foyer

import dev.foyer.domain.*
import dev.foyer.network.*
import dev.foyer.db.*
import kotlinx.coroutines.flow.map
import dev.foyer.main.mainModule
import dev.foyer.detail.detailModule
import dev.foyer.favorites.favoritesModule
import org.koin.dsl.koinApplication
import org.koin.dsl.*

internal class CachedFilms(private val source: FilmSource, private val dao: FilmDao) : FilmRepository {
    override suspend fun catalog(page: Int) = source.catalog(page).also { result ->
        result.items.forEachIndexed { index, film -> dao.merge(film, page, index) }
    }
    override suspend fun detail(id: Int) = source.detail(id).also { dao.merge(it) }
    override suspend fun toggle(id: Int) = dao.toggle(id)
    override fun favorites(limit: Int) = dao.favorites(limit).map { rows -> rows.map { it.toFilm() } }
}

private fun dataModule(database: FoyerDatabase) = module {
    single { filmSource() } onClose { it?.close() }
    single<FilmRepository> { CachedFilms(get(), database.films()) }
}
private val domainModule = module {
    factory { LoadCatalog(get()) }
    factory { LoadDetail(get()) }
    factory { ToggleFavorite(get()) }
    factory { ObserveFavorites(get()) }
}

internal fun initKoin(database: FoyerDatabase) = koinApplication {
    modules(dataModule(database), domainModule, mainModule, detailModule, favoritesModule)
}
