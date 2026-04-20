package com.lievito.app.feature_baking.data.repository

import com.lievito.app.feature_baking.data.local.dao.BakingDao
import com.lievito.app.feature_baking.data.mapper.toDomain
import com.lievito.app.feature_baking.data.mapper.toEntity
import com.lievito.app.feature_baking.domain.model.Baking
import com.lievito.app.feature_baking.domain.repository.BakingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlin.let

/**
 * Repository implementation for the baking feature.
 */
class BakingRepositoryImpl(
    private val dao: BakingDao
) : BakingRepository {
    override suspend fun deleteBaking(id: String): Flow<Boolean> = flow {
        dao.deleteBakingById(id)
        emit(true)
    }

    override suspend fun upsertBaking(baking: Baking): Flow<Boolean> = flow {
        dao.upsertBaking(baking.toEntity())
        emit(true)
    }

    override suspend fun readPreference(id: String): Flow<Baking?> {
        return dao.getBakingById(id).map { entity ->
            entity?.let { entity.toDomain() }
        }
    }

    override fun readAllBakings(): Flow<List<Baking>> {
        return dao.getAllBakings().map { entities ->
            entities.map { it.toDomain() }
        }
    }
}
