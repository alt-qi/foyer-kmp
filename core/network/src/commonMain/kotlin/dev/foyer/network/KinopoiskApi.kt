package dev.foyer.network

import dev.foyer.domain.*
import io.ktor.client.*
import io.ktor.client.plugins.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

interface FilmSource {
    suspend fun catalog(page: Int): Page
    suspend fun detail(id: Int): Film
    fun close() {}
}

val isDemo get() = apiKey.isBlank()

fun filmSource(): FilmSource = if (isDemo) DemoFilms() else KinopoiskApi(
    HttpClient {
        followRedirects = false
        install(HttpTimeout) { requestTimeoutMillis = 15_000 }
    }, apiKey
)

internal class KinopoiskApi(private val http: HttpClient, private val key: String) : FilmSource {
    private val json = Json { ignoreUnknownKeys = true; coerceInputValues = true }

    private suspend inline fun <reified T> request(path: String): T {
        try {
            val response = http.get("https://kinopoiskapiunofficial.tech/api/v2.2/films/$path") {
                header("X-API-KEY", key)
            }
            when (response.status.value) {
                in 200..299 -> return json.decodeFromString<T>(response.bodyAsText())
                401, 403 -> throw LoadFailure(Problem.ACCESS)
                402, 429 -> throw LoadFailure(Problem.LIMIT)
                else -> throw LoadFailure(Problem.SERVICE)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: LoadFailure) {
            throw e
        } catch (_: SerializationException) {
            throw LoadFailure(Problem.FORMAT)
        } catch (_: Exception) {
            throw LoadFailure(Problem.CONNECTION)
        }
    }

    override suspend fun catalog(page: Int): Page {
        require(page > 0)
        val dto = request<CollectionDto>("collections?type=TOP_250_MOVIES&page=$page")
        return Page(dto.items.mapNotNull { it.toFilm() }.distinctBy { it.id }, dto.totalPages)
    }

    override suspend fun detail(id: Int) = request<FilmDto>("$id").toFilm()
        ?.takeIf { it.id == id } ?: throw LoadFailure(Problem.FORMAT)

    override fun close() = http.close()
}

@Serializable private data class CollectionDto(val totalPages: Int, val items: List<FilmDto>)
@Serializable private data class GenreDto(val genre: String? = null)
@Serializable private data class CountryDto(val country: String? = null)

@Serializable
private data class FilmDto(
    val kinopoiskId: Int? = null,
    val nameRu: String? = null,
    val nameOriginal: String? = null,
    val nameEn: String? = null,
    val year: Int? = null,
    val ratingKinopoisk: Double? = null,
    val posterUrl: String? = null,
    val posterUrlPreview: String? = null,
    val description: String? = null,
    val shortDescription: String? = null,
    val genres: List<GenreDto> = emptyList(),
    val countries: List<CountryDto> = emptyList(),
    val filmLength: Int? = null
) {
    fun toFilm(): Film? {
        val id = kinopoiskId?.takeIf { it > 0 } ?: return null
        return Film(
            id, firstText(nameRu, nameOriginal, nameEn), year, ratingKinopoisk,
            firstText(posterUrl, posterUrlPreview), firstText(description, shortDescription),
            genres.mapNotNull { firstText(it.genre) }.joinToString().ifBlank { null },
            countries.mapNotNull { firstText(it.country) }.joinToString().ifBlank { null },
            filmLength?.takeIf { it > 0 }
        )
    }

    private fun firstText(vararg options: String?) = options.firstNotNullOfOrNull {
        it?.trim()?.takeUnless { text -> text.isEmpty() || text.equals("null", true) }
    }
}
