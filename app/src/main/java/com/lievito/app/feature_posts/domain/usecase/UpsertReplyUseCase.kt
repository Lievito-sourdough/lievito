package com.lievito.app.feature_posts.domain.usecase

import com.lievito.app.feature_posts.domain.repository.PostRepository

class UpsertReplyUseCase (
    private val repository: PostRepository
) {
    suspend operator fun invoke(
        commentId: String,
        postId: String,
        content: String
    ) = repository.upsertReply(commentId, postId, content)
}
