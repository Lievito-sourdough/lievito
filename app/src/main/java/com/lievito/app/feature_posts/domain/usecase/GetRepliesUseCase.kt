package com.lievito.app.feature_posts.domain.usecase

import com.lievito.app.feature_posts.domain.repository.PostRepository

class GetRepliesUseCase (
    private val repository: PostRepository
) {
    suspend operator fun invoke(
        commentId: String
    ) = repository.fetchReplies(commentId)
}