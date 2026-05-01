package com.lievito.app.feature_profile.domain.usecase

import com.lievito.app.feature_profile.domain.repository.ProfileRepository

class UpdateProfileUseCase(
    private val repository: ProfileRepository
) {
    suspend operator fun invoke(
        displayName: String,
        bio: String,
        isPrivate: Boolean,
        profilePictureUrl: String?
    ) {
        repository.updateProfile(displayName, bio, isPrivate, profilePictureUrl)
    }
}
