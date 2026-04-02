package com.lievito.app.feature_preferences.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Upsert
import androidx.room.Query
import com.lievito.app.feature_preferences.domain.model.Preference
import kotlinx.coroutines.flow.Flow

@Dao
interface PreferenceDao {
    @Upsert
    suspend fun upsertPreference(vararg preference: Preference): Flow<Boolean>

    @Delete
    suspend fun deletePreference(vararg preference: Preference)

    @Delete
    suspend fun deletePreferenceByKey(key: String): Flow<Boolean>

    @Query("select * from preferences where `key` = :key")
    suspend fun getPreferenceByKey(key: String): Preference?

    @Query("SELECT * FROM preferences WHERE `key` = :key")
    fun observePreferenceByKey(key: String): Flow<Preference?>
}