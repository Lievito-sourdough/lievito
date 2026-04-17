package com.lievito.app.feature_baking.domain.usecase

import com.lievito.app.feature_baking.domain.model.Baking
import com.lievito.app.feature_baking.domain.repository.BakingRepository
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow

class ReadBakingUseCase @Inject constructor(
    private val repository: BakingRepository
) {
    suspend operator fun invoke(id: String): Flow<Baking?> = repository.readPreference(id)
}

class ReadAllBakingsUseCase @Inject constructor(
    private val repository: BakingRepository
) {
    operator fun invoke(): Flow<List<Baking>> = repository.readAllBakings()
}
