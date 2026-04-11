package com.lievito.app.feature_posts.domain.usecase

import com.lievito.app.feature_posts.domain.repository.PostRepository

class GetPostsUseCase (
    private val repository: PostRepository
) {
    suspend operator fun invoke() = repository.fetchPosts()
}