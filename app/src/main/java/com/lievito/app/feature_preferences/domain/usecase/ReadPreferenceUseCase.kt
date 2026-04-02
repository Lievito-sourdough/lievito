package com.lievito.app.feature_preferences.domain.usecase

import com.lievito.app.feature_preferences.domain.model.Preference
import com.lievito.app.feature_preferences.domain.repository.PreferenceRepository
import kotlinx.coroutines.flow.Flow

class ReadPreferenceUseCase (
    private val repository: PreferenceRepository
) {
    suspend operator fun invoke(key: String): Flow<Preference?> = repository.readPreference(key)
}