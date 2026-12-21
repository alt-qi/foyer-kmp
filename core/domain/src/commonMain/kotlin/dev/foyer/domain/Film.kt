package dev.foyer.domain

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
    suspend fun catalog(page: Int): Page
    suspend fun detail(id: Int): Film
}

class LoadCatalog(private val repository: FilmRepository) {
    suspend operator fun invoke(page: Int) = repository.catalog(page)
}

class LoadDetail(private val repository: FilmRepository) {
    suspend operator fun invoke(id: Int) = repository.detail(id)
}
