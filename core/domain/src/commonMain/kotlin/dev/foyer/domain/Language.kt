package dev.foyer.domain

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun language(): Flow<String>
    suspend fun saveLanguage(tag: String)
}

class ObserveLanguage(private val settings: SettingsRepository) {
    operator fun invoke() = settings.language()
}

class ChangeLanguage(private val settings: SettingsRepository) {
    suspend operator fun invoke(tag: String) {
        require(tag in listOf("ru", "en"))
        settings.saveLanguage(tag)
    }
}
