package dev.foyer.network

import dev.foyer.domain.*
import io.ktor.client.*
import io.ktor.client.engine.mock.*
import io.ktor.http.*
import kotlinx.coroutines.test.runTest
import kotlin.test.*

class ApiTest {
    @Test fun collectionAndDetailUseIdAndSkipEmptyFields() = runTest {
        val engine = MockEngine { request ->
            assertNotNull(request.headers["X-API-KEY"])
            when (request.url.encodedPath) {
                "/api/v2.2/films/collections" -> {
                    assertEquals("2", request.url.parameters["page"])
                    assertEquals("TOP_250_MOVIES", request.url.parameters["type"])
                    respond("""{"totalPages":3,"items":[{},{"kinopoiskId":5,"nameRu":" ","nameOriginal":"Rio","year":null},{"kinopoiskId":5}]}""")
                }
                "/api/v2.2/films/5" -> respond("""{"kinopoiskId":5,"genres":[{"genre":"Drama"}],"description":"Coast","extra":0}""")
                else -> error("Unexpected URL")
            }
        }
        val api = KinopoiskApi(HttpClient(engine), "")
        val page = api.catalog(2)
        assertEquals(3, page.totalPages)
        assertEquals(Film(5, "Rio"), page.items.single())
        assertEquals(Film(5, null, description = "Coast", genres = "Drama"), api.detail(5))
        api.close()
    }

    @Test fun mapsErrors() = runTest {
        for ((code, problem) in listOf(
            401 to Problem.ACCESS, 403 to Problem.ACCESS, 402 to Problem.LIMIT,
            429 to Problem.LIMIT, 503 to Problem.SERVICE, 200 to Problem.FORMAT,
            0 to Problem.CONNECTION
        )) {
            val api = KinopoiskApi(HttpClient(MockEngine {
                if (code == 0) error("Offline")
                respond("invalid", HttpStatusCode.fromValue(code))
            }), "")
            assertEquals(problem, assertFailsWith<LoadFailure> { api.detail(5) }.reason)
            api.close()
        }
    }
}
