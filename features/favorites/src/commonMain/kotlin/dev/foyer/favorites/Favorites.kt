package dev.foyer.favorites

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import dev.foyer.domain.*
import org.koin.dsl.module

val favoritesModule = module { factory { FavoritesModel() } }

class FavoritesModel() : ViewModel() {
    val items = emptyList<Film>()
}

@Composable
fun Favorites(count: Int) = Text("Избранное  ·  $count")
