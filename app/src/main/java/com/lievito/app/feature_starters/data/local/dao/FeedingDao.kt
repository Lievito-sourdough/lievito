package com.lievito.app.feature_starters.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.lievito.app.feature_starters.data.local.entity.FeedingEntity
import com.lievito.app.feature_starters.domain.model.Feeding
import kotlinx.coroutines.flow.Flow


@Dao
interface FeedingDao{
    @Upsert
    suspend fun upsertFeeding(feeding: FeedingEntity)

    @Query("SELECT * FROM feedings WHERE starter_id = :starterId")
    fun getFeedingsForStarter(starterId: String): Flow<List<FeedingEntity>>

}
