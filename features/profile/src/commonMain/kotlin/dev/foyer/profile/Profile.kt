package dev.foyer.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.foyer.domain.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.koin.dsl.module
import dev.foyer.resources.*
import org.jetbrains.compose.resources.stringResource

val profileModule = module { factory { ProfileModel(get(), get()) } }

data class ProfileState(val language: String = "ru")

class ProfileModel(observe: ObserveLanguage, private val change: ChangeLanguage) : ViewModel() {
    val state = observe().map { ProfileState(it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, ProfileState())

    fun choose(tag: String) { viewModelScope.launch { change(tag) } }
}

@Composable
fun Profile(state: ProfileState, demo: Boolean, platform: String, choose: (String) -> Unit) {
    LazyColumn(Modifier.widthIn(max = 520.dp).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Text(stringResource(Res.string.language), style = MaterialTheme.typography.titleLarge) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("ru" to Res.string.ru, "en" to Res.string.en).forEach { (tag, label) ->
                    FilterChip(state.language == tag, { choose(tag) }, { Text(stringResource(label)) })
                }
            }
        }
        item { HorizontalDivider() }
        item { Text(stringResource(Res.string.source), style = MaterialTheme.typography.titleLarge) }
        item { Text(stringResource(if (demo) Res.string.demo_hint else Res.string.online)) }
        item { Text(stringResource(Res.string.brand) + "  /  " + platform) }
    }
}
