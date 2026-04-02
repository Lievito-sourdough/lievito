package com.lievito.app.feature_preferences.data.repository

import com.lievito.app.feature_preferences.data.local.dao.PreferenceDao
import com.lievito.app.feature_preferences.domain.model.Preference
import com.lievito.app.feature_preferences.domain.repository.PreferenceRepository
import kotlinx.coroutines.flow.Flow

class PreferenceRepositoryImpl (
    private val dao: PreferenceDao
) : PreferenceRepository {
    override suspend fun deletePreference(key: String): Flow<Boolean> {
        return dao.deletePreferenceByKey(key)
    }

    override suspend fun upsertPreference(preference: Preference): Flow<Boolean> {
        return dao.upsertPreference(preference)
    }

    override suspend fun readPreference(key: String): Flow<Preference?> {
        return dao.observePreferenceByKey(key)
    }
}