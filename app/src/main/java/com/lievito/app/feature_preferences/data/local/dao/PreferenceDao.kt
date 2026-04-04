package com.lievito.app.feature_preferences.data.local.dao

import androidx.room.Dao
import androidx.room.Upsert
import androidx.room.Query
import com.lievito.app.feature_preferences.data.local.entity.PreferenceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PreferenceDao {
    @Upsert
    suspend fun upsertPreference(preference: PreferenceEntity)

    @Query("DELETE FROM preferences WHERE `key` = :key")
    suspend fun deletePreferenceByKey(key: String)

    @Query("SELECT * FROM preferences WHERE `key` = :key")
    fun observePreferenceByKey(key: String): Flow<PreferenceEntity?>
}
