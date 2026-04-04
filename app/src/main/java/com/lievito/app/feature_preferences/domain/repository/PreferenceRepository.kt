package com.lievito.app.feature_preferences.domain.repository

import com.lievito.app.feature_preferences.domain.model.Preference
import kotlinx.coroutines.flow.Flow

interface PreferenceRepository {
    suspend fun deletePreference(key: String): Flow<Boolean>
    suspend fun upsertPreference(preference: Preference): Flow<Boolean>
    suspend fun readPreference(key: String): Flow<Preference?>
}