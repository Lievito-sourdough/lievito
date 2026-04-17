package com.lievito.app.feature_posts.domain.usecase

import com.lievito.app.feature_posts.domain.repository.PostRepository
import javax.inject.Inject

class DeletePostUseCase @Inject constructor(
    private val repository: PostRepository
) {
    suspend operator fun invoke(postId: String) {
        repository.deletePost(postId)
    }
}
