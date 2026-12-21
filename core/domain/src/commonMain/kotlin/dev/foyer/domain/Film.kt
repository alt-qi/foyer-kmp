package dev.foyer.domain

import kotlinx.coroutines.flow.Flow

data class Film(
    val id: Int,
    val title: String?,
    val year: Int? = null,
    val rating: Double? = null,
    val poster: String? = null,
    val description: String? = null,
    val genres: String? = null,
    val countries: String? = null,
    val minutes: Int? = null,
    val favorite: Boolean = false
)

data class Page(val items: List<Film>, val totalPages: Int)

enum class Problem { CONNECTION, ACCESS, LIMIT, SERVICE, FORMAT, STORAGE }
class LoadFailure(val reason: Problem) : Exception(reason.name)

data class Refresh(val lastPage: Int, val warning: Problem? = null)

interface FilmRepository {
    fun watchCatalog(through: Int): Flow<List<Film>>
    fun watchFilm(id: Int): Flow<Film?>
    fun favorites(limit: Int): Flow<List<Film>>
    suspend fun toggle(id: Int)
    suspend fun catalog(page: Int): Refresh
    suspend fun detail(id: Int)
}

class ObserveFavorites(private val repository: FilmRepository) {
    operator fun invoke(limit: Int) = repository.favorites(limit)
}

class ToggleFavorite(private val repository: FilmRepository) {
    suspend operator fun invoke(id: Int) = repository.toggle(id)
}

class ObserveCatalog(private val repository: FilmRepository) {
    operator fun invoke(through: Int) = repository.watchCatalog(through)
}

class ObserveFilm(private val repository: FilmRepository) {
    operator fun invoke(id: Int) = repository.watchFilm(id)
}

class LoadCatalog(private val repository: FilmRepository) {
    suspend operator fun invoke(page: Int) = repository.catalog(page)
}

class LoadDetail(private val repository: FilmRepository) {
    suspend operator fun invoke(id: Int) = repository.detail(id)
}
