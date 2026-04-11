package com.lievito.app.feature_posts.domain.usecase

import com.lievito.app.feature_posts.domain.repository.PostRepository

class GetDetailedPostUseCase (
    private val repository: PostRepository
) {
    suspend operator fun invoke(
        postId: String
    ) = repository.fetchDetailedPost(postId)
}