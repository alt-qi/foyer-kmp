package dev.foyer

import dev.foyer.domain.*
import dev.foyer.network.*
import dev.foyer.main.mainModule
import dev.foyer.detail.detailModule
import dev.foyer.favorites.favoritesModule
import org.koin.dsl.koinApplication
import org.koin.dsl.*

private class RemoteFilms(private val source: FilmSource) : FilmRepository {
    override suspend fun catalog(page: Int) = source.catalog(page)
    override suspend fun detail(id: Int) = source.detail(id)
}

private val dataModule = module {
    single { filmSource() } onClose { it?.close() }
    single<FilmRepository> { RemoteFilms(get()) }
}
private val domainModule = module {
    factory { LoadCatalog(get()) }
    factory { LoadDetail(get()) }
}

fun initKoin() = koinApplication {
    modules(dataModule, domainModule, mainModule, detailModule, favoritesModule)
}
