package dev.foyer

import dev.foyer.main.CatalogModel
import dev.foyer.detail.DetailModel
import dev.foyer.favorites.FavoritesModel
import kotlin.test.*

class GraphTest {
    @Test fun resolvesAllFeatures() {
        val app = initKoin()
        try {
            assertNotNull(app.koin.get<CatalogModel>())
            assertNotNull(app.koin.get<DetailModel>())
            assertNotNull(app.koin.get<FavoritesModel>())
        } finally {
            app.close()
        }
    }
}
