package com.lievito.app.feature_starters.data.local.dao
import androidx.room.Dao
import androidx.room.Upsert
import androidx.room.Query
import com.lievito.app.feature_starters.data.local.entity.StarterEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StarterDao {
    @Upsert
    suspend fun upsertStarter(starter: StarterEntity)

    @Query("DELETE FROM starters WHERE `key` = :key")
    suspend fun deleteStarterByKey(key: String)

    @Query("SELECT * FROM starters")
    fun observeStarters(): Flow<List<StarterEntity>>

    @Query("SELECT * FROM starters WHERE `key` = :id")
    fun getStarterById(id: String): Flow<StarterEntity?>
}
