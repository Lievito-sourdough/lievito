package com.lievito.app.feature_preferences.data.repository

import com.lievito.app.feature_preferences.data.local.dao.PreferenceDao
import com.lievito.app.feature_preferences.data.local.entity.PreferenceEntity
import com.lievito.app.feature_preferences.domain.model.Preference
import com.lievito.app.feature_preferences.domain.repository.PreferenceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

class PreferenceRepositoryImpl (
    private val dao: PreferenceDao
) : PreferenceRepository {
    override suspend fun deletePreference(key: String): Flow<Boolean> = flow {
        dao.deletePreferenceByKey(key)
        emit(true)
    }

    override suspend fun upsertPreference(preference: Preference): Flow<Boolean> = flow {
        dao.upsertPreference(PreferenceEntity(preference.key, preference.value))
        emit(true)
    }

    override suspend fun readPreference(key: String): Flow<Preference?> {
        return dao.observePreferenceByKey(key).map { entity ->
            entity?.let { Preference(it.key, it.value) }
        }
    }
}
