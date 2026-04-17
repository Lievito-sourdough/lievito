package com.lievito.app.feature_starters.domain.usecase

import com.lievito.app.feature_starters.data.local.dao.StarterDao
import com.lievito.app.feature_starters.data.local.entity.toDomain
import com.lievito.app.feature_starters.domain.model.Starter
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GetStarterByIdUseCase @Inject constructor(
    private val starterDao: StarterDao
){
    operator fun invoke(id: String): Flow<Starter?> {
        return starterDao.getStarterById(id)
            .map {it?.toDomain()}
    }
}