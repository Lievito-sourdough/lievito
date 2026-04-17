package com.lievito.app.feature_posts.domain.usecase

import com.lievito.app.feature_posts.domain.repository.PostRepository

class UnlikePostUseCase (
    private val postRepository: PostRepository
) {
    suspend operator fun invoke(postId: String) =
        postRepository.unlikePost(postId)
}