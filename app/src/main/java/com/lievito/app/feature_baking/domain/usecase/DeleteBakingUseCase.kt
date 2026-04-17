package com.lievito.app.feature_baking.domain.usecase

import com.lievito.app.feature_baking.domain.repository.BakingRepository
import jakarta.inject.Inject

class DeleteBakingUseCase @Inject constructor(
    private val repository: BakingRepository
) {
    suspend operator fun invoke(id: String) = repository.deleteBaking(id)
}