package com.lievito.app.feature_posts.domain.usecase

import com.lievito.app.feature_posts.domain.repository.PostRepository

class UpsertCommentUseCase (
    private val repository: PostRepository
) {
    suspend operator fun invoke(
        postId: String,
        content: String
    ) = repository.upsertComment(postId, content)
}
