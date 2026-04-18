package com.lievito.app.feature_posts.domain.usecase

import com.lievito.app.feature_posts.domain.repository.PostRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.verify

class LikeCommentUseCaseTest {

    @Mock
    private lateinit var repository: PostRepository

    private lateinit var likeCommentUseCase: LikeCommentUseCase

    @BeforeEach
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        likeCommentUseCase = LikeCommentUseCase(repository)
    }

    @Test
    fun `should call repository likeComment`() = runTest {
        val commentId = "comment-1"
        likeCommentUseCase(commentId)
        verify(repository).likeComment(commentId)
    }
}
