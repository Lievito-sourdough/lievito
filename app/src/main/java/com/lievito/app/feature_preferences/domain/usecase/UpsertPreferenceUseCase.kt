package com.lievito.app.feature_preferences.domain.usecase

import com.lievito.app.feature_preferences.domain.model.Preference
import com.lievito.app.feature_preferences.domain.repository.PreferenceRepository
import kotlinx.coroutines.flow.Flow

class UpsertPreferenceUseCase (
    private val repository: PreferenceRepository
) {
    suspend operator fun invoke(preference: Preference): Flow<Boolean> =
        repository.upsertPreference(preference)
}