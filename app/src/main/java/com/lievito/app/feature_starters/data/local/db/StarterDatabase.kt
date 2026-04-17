package com.lievito.app.feature_starters.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.lievito.app.feature_starters.data.local.dao.StarterDao
import com.lievito.app.feature_starters.data.local.entity.StarterEntity


@Database(
    entities = [StarterEntity::class],
    version = 1,
    exportSchema = false
)
abstract class StarterDatabase : RoomDatabase() {
    abstract fun starterDao(): StarterDao
}