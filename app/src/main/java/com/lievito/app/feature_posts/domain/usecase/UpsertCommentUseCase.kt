package com.lievito.app.feature_posts.domain.usecase

import com.lievito.app.feature_posts.domain.model.Comment
import com.lievito.app.feature_posts.domain.repository.PostRepository

class UpsertCommentUseCase (
    private val repository: PostRepository
) {
    suspend operator fun invoke(
        comment: Comment
    ) = repository.upsertComment(comment)
}
