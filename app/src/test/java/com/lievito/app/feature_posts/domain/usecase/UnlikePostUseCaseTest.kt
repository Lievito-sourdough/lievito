package com.lievito.app.feature_posts.domain.usecase

import com.lievito.app.feature_posts.domain.repository.PostRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.verify

class UnlikePostUseCaseTest {

    @Mock
    private lateinit var repository: PostRepository

    private lateinit var unlikePostUseCase: UnlikePostUseCase

    @BeforeEach
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        unlikePostUseCase = UnlikePostUseCase(repository)
    }

    @Test
    fun `should call repository unlikePost`() = runTest {
        val postId = "post-1"
        unlikePostUseCase(postId)
        verify(repository).unlikePost(postId)
    }
}
