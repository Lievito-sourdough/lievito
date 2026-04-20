package com.lievito.app.feature_baking.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.lievito.app.feature_baking.data.local.dao.BakingDao
import com.lievito.app.feature_baking.data.local.entity.BakingEntity

/**
 * Room database for the baking feature.
 */
@Database(
    entities = [BakingEntity::class],
    version = 3,
    exportSchema = false
)
abstract class BakingDatabase : RoomDatabase() {
    abstract fun bakingDao(): BakingDao
}