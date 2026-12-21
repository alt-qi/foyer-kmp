package dev.foyer

import dev.foyer.domain.*
import dev.foyer.main.mainModule
import dev.foyer.detail.detailModule
import dev.foyer.favorites.favoritesModule
import org.koin.dsl.koinApplication
import org.koin.dsl.module

private class LocalFilms : FilmRepository {
    val sample = Film(1, "Стеклянный берег", description = "Ночная поездка по побережью меняет маршрут двух друзей.")
    override suspend fun catalog(page: Int) = Page(listOf(sample), 1)
    override suspend fun detail(id: Int) = sample.also { require(id == it.id) }
}

private val dataModule = module { single<FilmRepository> { LocalFilms() } }
private val domainModule = module {
    factory { LoadCatalog(get()) }
    factory { LoadDetail(get()) }
}

fun initKoin() = koinApplication {
    modules(dataModule, domainModule, mainModule, detailModule, favoritesModule)
}
