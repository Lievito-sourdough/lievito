package com.lievito.app.feature_posts.domain.usecase

import com.lievito.app.feature_posts.domain.repository.PostRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.verify

class DeletePostUseCaseTest {

    @Mock
    private lateinit var repository: PostRepository

    private lateinit var deletePostUseCase: DeletePostUseCase

    @BeforeEach
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        deletePostUseCase = DeletePostUseCase(repository)
    }

    @Test
    fun `should call repository deletePost`() = runTest {
        val postId = "post-123"

        deletePostUseCase(postId)

        verify(repository).deletePost(postId)
    }
}
