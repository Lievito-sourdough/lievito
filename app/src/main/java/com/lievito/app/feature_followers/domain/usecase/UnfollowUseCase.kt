package com.lievito.app.feature_followers.domain.usecase

import com.lievito.app.feature_followers.domain.repository.FollowRepository
import com.lievito.app.feature_posts.domain.model.User

class UnfollowUseCase(
    private val repository: FollowRepository
) {
    suspend operator fun invoke(user: User)
            = repository.unfollow(user)
}