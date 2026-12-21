package dev.foyer.detail

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import dev.foyer.domain.*
import org.koin.dsl.module

val detailModule = module { factory { DetailModel(get()) } }

class DetailModel(private val load: LoadDetail) : ViewModel() {
    suspend fun film(id: Int) = load(id)
}

@Composable
fun Detail(film: Film) = Text(film.description.orEmpty())
