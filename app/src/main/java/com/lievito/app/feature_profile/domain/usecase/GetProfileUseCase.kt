package com.lievito.app.feature_profile.domain.usecase

import com.lievito.app.feature_profile.domain.model.Profile
import com.lievito.app.feature_profile.domain.repository.ProfileRepository

class GetProfileUseCase(
    private val repository: ProfileRepository
) {
    suspend operator fun invoke(userId: String): Profile {
        return repository.getUser(userId)
    }
}