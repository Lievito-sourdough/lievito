package com.lievito.app.feature_baking.domain.usecase

import com.lievito.app.feature_baking.domain.model.Baking
import com.lievito.app.feature_baking.domain.repository.BakingRepository
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow

/**
 * Use case for reading a baking recipe.
 */
class ReadBakingUseCase @Inject constructor(
    private val repository: BakingRepository
) {
    suspend operator fun invoke(id: String): Flow<Baking?> = repository.readPreference(id)
}

/**
 * Use case for reading all baking recipes.
 */
class ReadAllBakingsUseCase @Inject constructor(
    private val repository: BakingRepository
) {
    operator fun invoke(): Flow<List<Baking>> = repository.readAllBakings()
}
