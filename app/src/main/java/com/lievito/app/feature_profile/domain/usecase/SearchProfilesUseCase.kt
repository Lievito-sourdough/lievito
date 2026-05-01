package com.lievito.app.feature_profile.domain.usecase

import com.lievito.app.feature_followers.domain.usecase.GetFollowedIdsUseCase
import com.lievito.app.feature_profile.domain.model.Profile
import com.lievito.app.feature_profile.domain.repository.ProfileRepository

class SearchProfilesUseCase(
    private val repository: ProfileRepository,
    private val getFollowedIdsUseCase: GetFollowedIdsUseCase
) {
    suspend operator fun invoke(query: String, limit: Long = 20, offset: Long = 0): List<Profile> {
        val profiles = repository.searchUsers(query, limit, offset)
        if (profiles.isEmpty()) return emptyList()

        val followedIds = getFollowedIdsUseCase(profiles.map { it.id })
        
        return profiles.map { profile ->
            profile.copy(isFollowing = followedIds.contains(profile.id))
        }
    }
}
