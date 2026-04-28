package com.lievito.app.feature_profile.domain.usecase

import com.lievito.app.feature_profile.domain.model.Profile
import com.lievito.app.feature_profile.domain.repository.ProfileRepository

class SearchProfilesUseCase(
    private val repository: ProfileRepository
) {
    suspend operator fun invoke(query: String): List<Profile> {
        return repository.searchUsers(query)
    }
}
