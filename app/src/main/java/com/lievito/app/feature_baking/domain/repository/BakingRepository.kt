package com.lievito.app.feature_baking.domain.repository

import com.lievito.app.feature_baking.domain.model.Baking
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for the baking feature.
 */
interface BakingRepository {
    suspend fun deleteBaking(id: String): Flow<Boolean>

    suspend fun upsertBaking(baking: Baking): Flow<Boolean>
    suspend fun readPreference(id: String): Flow<Baking?>

    fun readAllBakings(): Flow<List<Baking>>
}