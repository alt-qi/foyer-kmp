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

interface FilmRepository {
    fun favorites(limit: Int): Flow<List<Film>>
    suspend fun toggle(id: Int)
    suspend fun catalog(page: Int): Page
    suspend fun detail(id: Int): Film
}

class ObserveFavorites(private val repository: FilmRepository) {
    operator fun invoke(limit: Int) = repository.favorites(limit)
}

class ToggleFavorite(private val repository: FilmRepository) {
    suspend operator fun invoke(id: Int) = repository.toggle(id)
}

class LoadCatalog(private val repository: FilmRepository) {
    suspend operator fun invoke(page: Int) = repository.catalog(page)
}

class LoadDetail(private val repository: FilmRepository) {
    suspend operator fun invoke(id: Int) = repository.detail(id)
}
