package com.lievito.app.feature_baking.domain.usecase

import com.lievito.app.feature_baking.domain.model.Baking
import com.lievito.app.feature_baking.domain.repository.BakingRepository
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow

/**
 * Use case for upserting a baking recipe.
 */
class UpsertBakingUseCase @Inject constructor(
    private val repository: BakingRepository
) {
    suspend operator fun invoke(baking: Baking): Flow<Boolean> =
        repository.upsertBaking(baking)
}