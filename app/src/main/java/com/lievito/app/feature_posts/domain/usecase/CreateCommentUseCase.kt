package com.lievito.app.feature_posts.domain.usecase

import com.lievito.app.feature_posts.domain.repository.PostRepository

class CreateCommentUseCase (
    private val repository: PostRepository
) {
    suspend operator fun invoke(
        postId: String,
        content: String
    ) = repository.createComment(postId, content)
}
