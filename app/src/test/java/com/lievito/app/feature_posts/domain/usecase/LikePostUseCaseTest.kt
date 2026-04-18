package com.lievito.app.feature_posts.domain.usecase

import com.lievito.app.feature_posts.domain.repository.PostRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.verify

class LikePostUseCaseTest {

    @Mock
    private lateinit var repository: PostRepository

    private lateinit var likePostUseCase: LikePostUseCase

    @BeforeEach
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        likePostUseCase = LikePostUseCase(repository)
    }

    @Test
    fun `should call repository likePost`() = runTest {
        val postId = "post-1"
        likePostUseCase(postId)
        verify(repository).likePost(postId)
    }
}
