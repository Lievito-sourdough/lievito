package com.lievito.app.feature_baking.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.lievito.app.feature_baking.data.local.dao.BakingDao
import com.lievito.app.feature_baking.data.local.entity.BakingEntity

@Database(
    entities = [BakingEntity::class],
    version = 2,
    exportSchema = false
)
abstract class BakingDatabase : RoomDatabase() {
    abstract fun bakingDao(): BakingDao
}