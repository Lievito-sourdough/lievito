package com.lievito.app.feature_posts.domain.usecase

import com.lievito.app.feature_posts.domain.model.Post
import com.lievito.app.feature_posts.domain.repository.PostRepository
import javax.inject.Inject

class GetPostsByUserUseCase(
    private val repository: PostRepository
) {
    suspend operator fun invoke(userId: String): List<Post> {
        return repository.fetchPostsByUser(userId)
    }
}
