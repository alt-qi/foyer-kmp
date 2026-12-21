package dev.foyer

import dev.foyer.domain.*
import androidx.lifecycle.viewModelScope
import dev.foyer.network.FilmSource
import dev.foyer.main.CatalogModel
import dev.foyer.favorites.FavoritesModel
import kotlin.test.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import kotlin.io.path.createTempFile

private class Pages : FilmSource {
    val requests = mutableListOf<Int>()
    var offline = false
    var empty = false
    var fail = true

    override suspend fun catalog(page: Int): Page {
        requests.add(page)
        delay(10)
        if (offline) throw LoadFailure(Problem.CONNECTION)
        if (empty) return Page(emptyList(), 0)
        if (page == 2 && fail) {
            fail = false
            throw LoadFailure(Problem.SERVICE)
        }
        val ids = when (page) {
            1 -> 1..6
            2 -> 6..12
            3 -> 13..17
            else -> error("Read past end")
        }
        return Page(ids.map { Film(it, "Same") }, 3)
    }

    override suspend fun detail(id: Int): Film {
        if (offline) throw LoadFailure(Problem.CONNECTION)
        return Film(id, "Same", description = "Record $id")
    }
}

class PagingTest {
    @Test fun retryOverlapDeleteAndReopenWithoutNetwork() = runBlocking {
        withTimeout(15_000) {
            val file = createTempFile().toFile()
            val db = openDesktopDatabase(file)
            val source = Pages()
            val repo = CachedFilms(source, db.films())
            val feed = CatalogModel(LoadCatalog(repo), ObserveCatalog(repo), ToggleFavorite(repo))
            val saved = FavoritesModel(ObserveFavorites(repo), ToggleFavorite(repo))
            withContext(Dispatchers.Main) {
                feed.start()
                saved.start()
                assertTrue(saved.state.first { !it.loading }.items.isEmpty())
                feed.state.first { it.page == 1 }
                repeat(5) { feed.loadNextPage() }
                val failure = feed.state.first { it.error != null }
                assertEquals(6, failure.items.size)
                feed.retry()
                feed.state.first { it.page == 2 }
                feed.loadNextPage()
                assertEquals((1..17).toList(), feed.state.first { it.end }.items.map { it.id })
                feed.loadNextPage()
                assertEquals(listOf(1, 2, 2, 3), source.requests)
                for (id in 1..17) repo.toggle(id)
                saved.state.first { it.more }
                saved.loadNextPage()
                saved.state.first { it.items.size == 12 }
                repo.toggle(6)
                saved.state.first { it.items.last().id == 13 }
                saved.loadNextPage()
                val remaining = saved.state.first { !it.more && !it.loading }.items
                assertEquals((1..17).toList() - 6, remaining.map { it.id })
                repo.detail(7)
                feed.viewModelScope.cancel()
                saved.viewModelScope.cancel()
            }
            db.close()
            source.offline = true
            val reopened = openDesktopDatabase(file)
            try {
                val cache = CachedFilms(source, reopened.films())
                assertEquals(Refresh(3, Problem.CONNECTION), cache.catalog(1))
                assertEquals(17, cache.watchCatalog(3).first().size)
                assertFailsWith<LoadFailure> { cache.detail(7) }
                assertEquals("Record 7", cache.watchFilm(7).first()?.description)
                cache.toggle(7)
                cache.toggle(6)
                source.offline = false
                cache.catalog(1)
                assertTrue(cache.watchFilm(6).first()!!.favorite)
                assertFalse(cache.watchFilm(7).first()!!.favorite)
                source.empty = true
                cache.catalog(1)
                assertTrue(cache.watchCatalog(1).first().isEmpty())
                assertEquals(16, cache.favorites(20).first().size)
            } finally {
                reopened.close()
            }
        }
    }
}
