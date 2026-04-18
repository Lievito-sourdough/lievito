package com.lievito.app.feature_posts.domain.usecase

import com.lievito.app.feature_posts.domain.repository.PostRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.verify

class DeleteCommentUseCaseTest {

    @Mock
    private lateinit var repository: PostRepository

    private lateinit var deleteCommentUseCase: DeleteCommentUseCase

    @BeforeEach
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        deleteCommentUseCase = DeleteCommentUseCase(repository)
    }

    @Test
    fun `should call repository deleteComment`() = runTest {
        val commentId = "comment-123"
        deleteCommentUseCase(commentId)
        verify(repository).deleteComment(commentId)
    }
}
