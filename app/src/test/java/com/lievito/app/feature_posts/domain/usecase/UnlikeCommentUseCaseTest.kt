package com.lievito.app.feature_posts.domain.usecase

import com.lievito.app.feature_posts.domain.repository.PostRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.verify

class UnlikeCommentUseCaseTest {

    @Mock
    private lateinit var repository: PostRepository

    private lateinit var unlikeCommentUseCase: UnlikeCommentUseCase

    @BeforeEach
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        unlikeCommentUseCase = UnlikeCommentUseCase(repository)
    }

    @Test
    fun `should call repository unlikeComment`() = runTest {
        val commentId = "comment-1"
        unlikeCommentUseCase(commentId)
        verify(repository).unlikeComment(commentId)
    }
}
