package com.lievito.app.feature_posts.domain.usecase

import com.lievito.app.feature_posts.domain.repository.PostRepository

class UnlikeCommentUseCase (
    private val postRepository: PostRepository
) {
    suspend operator fun invoke(commentId: String) =
        postRepository.unlikeComment(commentId)
}