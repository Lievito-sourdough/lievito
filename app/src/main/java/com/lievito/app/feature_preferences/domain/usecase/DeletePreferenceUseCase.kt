package com.lievito.app.feature_preferences.domain.usecase

import com.lievito.app.feature_preferences.domain.repository.PreferenceRepository
import kotlinx.coroutines.flow.Flow

class DeletePreferenceUseCase (
    private val repository: PreferenceRepository
) {
    suspend operator fun invoke(key: String): Flow<Boolean> = repository.deletePreference(key)
}