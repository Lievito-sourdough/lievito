package com.lievito.app.feature_baking.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.lievito.app.feature_baking.data.local.entity.BakingEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for the baking table.
 */
@Dao
interface BakingDao {
    @Upsert
    suspend fun upsertBaking(baking: BakingEntity)

    @Query("DELETE FROM baking WHERE `id` = :id")
    suspend fun deleteBakingById(id: String)

    @Query("SELECT * FROM baking WHERE `id` = :id")
    fun getBakingById(id: String): Flow<BakingEntity?>

    @Query("SELECT * FROM baking ORDER BY isCompleted ASC, id DESC")
    fun getAllBakings(): Flow<List<BakingEntity>>
}