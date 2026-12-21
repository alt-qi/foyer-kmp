package dev.foyer.main

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import dev.foyer.domain.*
import org.koin.dsl.module

val mainModule = module { factory { CatalogModel(get()) } }

class CatalogModel(private val load: LoadCatalog) : ViewModel() {
    suspend fun films() = load(1).items
}

@Composable
fun Catalog(films: List<Film>) = Text("Каталог  ·  " + films.joinToString { it.title.orEmpty() })
