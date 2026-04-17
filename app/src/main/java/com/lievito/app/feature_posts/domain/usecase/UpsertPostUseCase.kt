package com.lievito.app.feature_posts.domain.usecase

import com.lievito.app.feature_posts.domain.model.Post
import com.lievito.app.feature_posts.domain.repository.PostRepository

class UpsertPostUseCase (
    private val repository: PostRepository
) {
    suspend operator fun invoke(post: Post) {
        repository.upsertPost(post)
    }
}