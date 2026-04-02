package com.lievito.app.feature_preferences.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.lievito.app.feature_preferences.data.local.dao.PreferenceDao
import com.lievito.app.feature_preferences.data.local.entity.PreferenceEntity

@Database(
    entities = [PreferenceEntity::class],
    version = 1,
    exportSchema = false
)
abstract class PreferenceDatabase : RoomDatabase() {
    abstract fun preferenceDao(): PreferenceDao
}