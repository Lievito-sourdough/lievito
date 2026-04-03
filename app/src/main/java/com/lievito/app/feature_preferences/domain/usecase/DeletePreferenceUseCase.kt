package com.lievito.app.feature_preferences.domain.usecase

import com.lievito.app.feature_preferences.domain.repository.PreferenceRepository
import kotlinx.coroutines.flow.Flow

/**
 * Delete preference using preference key
 * @param repository repository for preferences
 */
class DeletePreferenceUseCase (
    private val repository: PreferenceRepository
) {
    /**
     * use case
     * @param key string for key
     */
    suspend operator fun invoke(key: String): Flow<Boolean> = repository.deletePreference(key)
}