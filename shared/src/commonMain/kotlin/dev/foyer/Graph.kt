package dev.foyer

import dev.foyer.domain.*
import dev.foyer.network.*
import dev.foyer.db.*
import kotlinx.coroutines.flow.map
import dev.foyer.main.mainModule
import dev.foyer.profile.profileModule
import dev.foyer.detail.detailModule
import dev.foyer.favorites.favoritesModule
import org.koin.dsl.koinApplication
import org.koin.dsl.*

internal class CachedFilms(private val source: FilmSource, private val dao: FilmDao) : FilmRepository {
    override fun watchCatalog(through: Int) = dao.catalog(through).map { rows -> rows.map { it.toFilm() } }
    override fun watchFilm(id: Int) = dao.watch(id).map { it?.toFilm() }

    override suspend fun catalog(page: Int): Refresh {
        val result = try {
            source.catalog(page)
        } catch (failure: LoadFailure) {
            val cached = dao.cachedPages()
            if (page > cached) throw failure
            return Refresh(cached, failure.reason)
        }
        dao.replacePage(page, result.totalPages, result.items)
        return Refresh(result.totalPages)
    }

    override suspend fun detail(id: Int) = dao.merge(source.detail(id))
    override suspend fun toggle(id: Int) = dao.toggle(id)
    override fun favorites(limit: Int) = dao.favorites(limit).map { rows -> rows.map { it.toFilm() } }
}

private fun dataModule(database: FoyerDatabase) = module {
    single<SettingsRepository> {
        object : SettingsRepository {
            private val dao = database.films()
            override fun language() = dao.preference("language").map { it ?: "ru" }
            override suspend fun saveLanguage(tag: String) = dao.savePreference(Preference("language", tag))
        }
    }
    single { filmSource() } onClose { it?.close() }
    single<FilmRepository> { CachedFilms(get(), database.films()) }
}
private val domainModule = module {
    factory { ObserveLanguage(get()) }
    factory { ChangeLanguage(get()) }
    factory { LoadCatalog(get()) }
    factory { ObserveCatalog(get()) }
    factory { ObserveFilm(get()) }
    factory { LoadDetail(get()) }
    factory { ToggleFavorite(get()) }
    factory { ObserveFavorites(get()) }
}

internal fun initKoin(database: FoyerDatabase) = koinApplication {
    modules(dataModule(database), domainModule, mainModule, detailModule, favoritesModule, profileModule)
}
